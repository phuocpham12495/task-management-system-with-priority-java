# Hướng Dẫn Code - Task Manager Java Desktop

## 1. Điểm Vào (Entry Point)

### App.java — Khởi động ứng dụng
```java
// 1. Cài đặt FlatLaf Dark theme
UIManager.setLookAndFeel(new FlatDarkLaf());

// 2. Tùy chỉnh UI (bo góc, scrollbar)
UIManager.put("Button.arc", 8);         // Bo góc button
UIManager.put("Component.arc", 8);      // Bo góc components
UIManager.put("ScrollBar.thumbArc", 999); // Scrollbar tròn

// 3. Khởi tạo database (singleton, tạo bảng nếu chưa có)
DatabaseManager.getInstance();

// 4. Chạy UI trên EDT (thread-safe cho Swing)
SwingUtilities.invokeLater(() -> {
    new MainFrame().setVisible(true);
});

// 5. Shutdown hook: đóng DB khi tắt app
Runtime.getRuntime().addShutdownHook(new Thread(() ->
    DatabaseManager.getInstance().close()
));
```

**Lý do sử dụng EDT**: Swing không thread-safe, mọi UI update phải chạy trên Event Dispatch Thread.

---

## 2. Duyệt Cây Component

```
App.java (entry point)
│
├── DatabaseManager (singleton)
│   └── Connection → SQLite database.sqlite
│       └── Tự tạo bảng "tasks" lần đầu
│
└── MainFrame (JFrame) ← container chính
    │
    ├── HeaderPanel (NORTH)
    │   └── "✦ Task Manager" + subtitle
    │
    └── ContentPanel (CENTER, BoxLayout Y)
        │
        ├── AddButton — "＋ Add New Task"
        │   └── onClick → showTaskForm(null) → TaskFormDialog
        │
        ├── FilterSortPanel
        │   ├── Priority JComboBox
        │   ├── Status JComboBox
        │   ├── SortBy JComboBox
        │   └── Clear Button
        │   └── onChange → onFilterChanged() → loadTasks()
        │
        └── JScrollPane
            └── TaskListPanel (BoxLayout Y)
                ├── TaskItemPanel #1
                ├── TaskItemPanel #2
                └── ... (hoặc EmptyState nếu rỗng)
```

---

## 3. Luồng Quản Lý State

### 3.1 State trong MainFrame (tương ứng App.jsx useState)

```java
// Trong React:
// const [tasks, setTasks] = useState([]);
// const [filters, setFilters] = useState({});
// const [editingTask, setEditingTask] = useState(null);

// Trong Java:
private String currentPriority = null;   // filter priority
private String currentStatus = null;     // filter status
private String currentSortBy = null;     // sort field
private String currentSortOrder = null;  // sort direction
// Tasks được quản lý thông qua TaskListPanel.setTasks()
```

### 3.2 Data Flow

```
User Action → Event Handler → TaskDAO → Database
                                  ↓
                            loadTasks()
                                  ↓
                       taskListPanel.setTasks()
                                  ↓
                         UI rebuild & repaint
```

**Pattern**: Mỗi thao tác CRUD đều kết thúc bằng `loadTasks()` để refresh UI.

---

## 4. Chiến Lược Fetch và Cache Dữ Liệu

### Fetch Strategy
```java
// Mỗi lần filter/sort thay đổi hoặc CRUD → gọi loadTasks()
public void loadTasks() {
    // 1. Query DB trực tiếp (không qua HTTP như React)
    List<Task> tasks = taskDAO.getAllTasks(
        currentPriority, currentStatus, 
        currentSortBy, currentSortOrder
    );
    // 2. Rebuild toàn bộ list UI
    taskListPanel.setTasks(tasks);
}
```

### So sánh với React
| Aspect | React App | Java App |
|--------|----------|----------|
| Fetch | HTTP fetch → REST API | Direct JDBC query |
| Caching | Browser cache, no-store | Không cần (DB local) |
| Latency | Network RTT (~50-200ms) | DB query (~1-5ms) |
| Error handling | try/catch + state | try/catch + log |

**Không cần cache** vì SQLite queries cực nhanh (<5ms) và data nằm local.

---

## 5. Các Mẫu Thiết Kế Chính

### 5.1 Singleton (DatabaseManager)
```java
// Đảm bảo 1 DB connection duy nhất
public static synchronized DatabaseManager getInstance() {
    if (instance == null) {
        instance = new DatabaseManager();
    }
    return instance;
}
```
**Lý do**: SQLite hoạt động tốt nhất với 1 connection. Tránh resource leak.

### 5.2 DAO Pattern (TaskDAO)
```java
// Tách biệt data access logic khỏi UI
// UI chỉ gọi: taskDAO.createTask(task)
// Không cần biết SQL bên trong
```
**Lý do**: Separation of concerns. UI không chứa SQL.

### 5.3 Observer Pattern (Callback/Consumer)
```java
// MainFrame truyền callbacks cho child panels
taskListPanel = new TaskListPanel(
    this::onToggleComplete,  // Consumer<Task>
    this::onEditTask,        // Consumer<Task>
    this::onDeleteTask       // Consumer<Task>
);
```
**Lý do**: Tương tự React props (onUpdate, onDelete, onEdit).

### 5.4 Modal Dialog (TaskFormDialog)
```java
// Blocking dialog - tương tự React conditional rendering
TaskFormDialog dialog = new TaskFormDialog(this, editingTask);
dialog.setVisible(true);  // Blocks until closed
Task result = dialog.getResult();  // null if cancelled
```
**Lý do**: Thay thế cho React pattern `isFormVisible && <TaskForm />`

### 5.5 Builder-like UI Construction
```java
// Mỗi panel tự build UI trong constructor
// Tương tự React component render method
private void initializeUI() {
    // Create header
    // Create content
    // Add event listeners
    // Set layout
}
```
**Lý do**: Giữ code UI organized, mỗi class chịu trách nhiệm render riêng.
