# Kế Hoạch Kiểm Thử - Task Manager Java Desktop

## 1. Tổng Quan
Tài liệu này mô tả kế hoạch kiểm thử cho ứng dụng Task Manager Java Desktop, bao gồm unit test, integration test, và E2E test scenarios.

---

## 2. Unit Test - Mỗi Module

### 2.1 Task Model (Task.java)

```java
// Test: Tạo task với giá trị mặc định
@Test
void testDefaultPriority() {
    Task task = new Task();
    assertEquals("Medium", task.getPriority());
    assertFalse(task.isCompleted());
}

// Test: isUrgent() khi deadline trong 24h
@Test
void testIsUrgentWithin24Hours() {
    Task task = new Task();
    task.setDueDate(LocalDateTime.now().plusHours(12));
    assertTrue(task.isUrgent());
}

// Test: isUrgent() khi đã quá hạn
@Test
void testIsUrgentOverdue() {
    Task task = new Task();
    task.setDueDate(LocalDateTime.now().minusHours(1));
    assertTrue(task.isUrgent());
}

// Test: isUrgent() trả false khi completed
@Test
void testIsUrgentWhenCompleted() {
    Task task = new Task();
    task.setDueDate(LocalDateTime.now().plusHours(1));
    task.setCompletedAt(LocalDateTime.now());
    assertFalse(task.isUrgent());
}

// Test: isCompleted() logic
@Test
void testIsCompleted() {
    Task task = new Task();
    assertFalse(task.isCompleted());
    task.setCompletedAt(LocalDateTime.now());
    assertTrue(task.isCompleted());
}
```

### 2.2 DatabaseManager (DatabaseManager.java)

```java
// Test: Singleton trả cùng instance
@Test
void testSingletonInstance() {
    DatabaseManager db1 = DatabaseManager.getInstance();
    DatabaseManager db2 = DatabaseManager.getInstance();
    assertSame(db1, db2);
}

// Test: Connection không null
@Test
void testConnectionNotNull() {
    assertNotNull(DatabaseManager.getInstance().getConnection());
}

// Test: Bảng tasks được tạo tự động
@Test
void testTableCreated() throws SQLException {
    Connection conn = DatabaseManager.getInstance().getConnection();
    DatabaseMetaData meta = conn.getMetaData();
    ResultSet rs = meta.getTables(null, null, "tasks", null);
    assertTrue(rs.next());
}
```

### 2.3 TaskDAO (TaskDAO.java)

```java
// Test: Tạo task mới
@Test
void testCreateTask() {
    Task task = new Task("Test Task", "Description", "High", null);
    Task created = taskDAO.createTask(task);
    assertNotNull(created);
    assertTrue(created.getId() > 0);
    assertEquals("Test Task", created.getTitle());
}

// Test: Không tạo được task với title rỗng (validate ở UI layer)
// Test: Lấy task theo ID
@Test
void testGetTaskById() {
    Task created = taskDAO.createTask(new Task("Find Me", "", "Low", null));
    Task found = taskDAO.getTaskById(created.getId());
    assertNotNull(found);
    assertEquals("Find Me", found.getTitle());
}

// Test: Update task
@Test
void testUpdateTask() {
    Task task = taskDAO.createTask(new Task("Original", "", "Low", null));
    task.setTitle("Updated");
    task.setPriority("High");
    Task updated = taskDAO.updateTask(task);
    assertEquals("Updated", updated.getTitle());
    assertEquals("High", updated.getPriority());
}

// Test: Delete task
@Test
void testDeleteTask() {
    Task task = taskDAO.createTask(new Task("Delete Me", "", "Medium", null));
    assertTrue(taskDAO.deleteTask(task.getId()));
    assertNull(taskDAO.getTaskById(task.getId()));
}

// Test: Filter theo priority
@Test
void testFilterByPriority() {
    taskDAO.createTask(new Task("High Task", "", "High", null));
    taskDAO.createTask(new Task("Low Task", "", "Low", null));
    List<Task> highTasks = taskDAO.getAllTasks("High", null, null, null);
    assertTrue(highTasks.stream().allMatch(t -> "High".equals(t.getPriority())));
}

// Test: Filter theo status
@Test
void testFilterByStatus() {
    Task completed = taskDAO.createTask(new Task("Done", "", "Medium", null));
    completed.setCompletedAt(LocalDateTime.now());
    taskDAO.updateTask(completed);
    
    List<Task> pending = taskDAO.getAllTasks(null, "pending", null, null);
    assertTrue(pending.stream().noneMatch(Task::isCompleted));
}

// Test: Sort theo priority
@Test
void testSortByPriority() {
    List<Task> sorted = taskDAO.getAllTasks(null, null, "priority", "asc");
    // High (1) trước Medium (2) trước Low (3)
    for (int i = 0; i < sorted.size() - 1; i++) {
        int current = priorityOrder(sorted.get(i).getPriority());
        int next = priorityOrder(sorted.get(i + 1).getPriority());
        assertTrue(current <= next);
    }
}
```

---

## 3. Integration Test Scenarios

### 3.1 Database + DAO Integration
| # | Kịch bản | Kết quả mong đợi |
|---|---------|------------------|
| 1 | Khởi tạo DB → tạo task → đọc lại | Task đọc được giống task đã tạo |
| 2 | Tạo 5 tasks → filter High → đếm | Chỉ trả về tasks có priority High |
| 3 | Tạo task → update → đọc lại | Dữ liệu đã cập nhật |
| 4 | Tạo task → delete → đọc lại | Trả về null |
| 5 | Đóng DB → mở lại → đọc dữ liệu | Dữ liệu persist qua sessions |

### 3.2 UI + DAO Integration
| # | Kịch bản | Kết quả mong đợi |
|---|---------|------------------|
| 1 | Nhấn "Add New Task" → điền form → Save | Task mới xuất hiện trong danh sách |
| 2 | Chọn filter Priority=High | Chỉ hiện tasks có priotity High |
| 3 | Nhấn edit → sửa title → Update | Title cập nhật trong danh sách |
| 4 | Nhấn delete → confirm Yes | Task biến mất khỏi danh sách |
| 5 | Click toggle complete | Task hiện strikethrough & mờ đi |

---

## 4. E2E Test - User Stories

### Story 1: Tạo task mới
```
GIVEN  Ứng dụng đang chạy
WHEN   Người dùng nhấn "Add New Task"
AND    Nhập title "Buy groceries"
AND    Chọn priority "High"
AND    Nhập due date
AND    Nhấn "Save Task"
THEN   Task "Buy groceries" xuất hiện trên danh sách
AND    Có border đỏ bên trái (High priority)
AND    Hiện badge "HIGH" màu đỏ
```

### Story 2: Hoàn thành task
```
GIVEN  Có task "Buy groceries" chưa hoàn thành
WHEN   Người dùng nhấn toggle button (○)
THEN   Button chuyển thành (✓)
AND    Title bị gạch ngang
AND    Task mờ đi (opacity)
```

### Story 3: Lọc và sắp xếp
```
GIVEN  Có nhiều tasks với priority khác nhau
WHEN   Người dùng chọn "Filter by Priority" = "High"
THEN   Chỉ hiện tasks có priority High
WHEN   Người dùng nhấn "Clear Filters"
THEN   Hiện lại tất cả tasks
```

### Story 4: Cảnh báo deadline
```
GIVEN  Có task với due date trong 12 giờ tới
THEN   Date hiện màu đỏ
AND    Có hiệu ứng nhấp nháy
```

---

## 5. Cấu Hình CI/CD (Đề xuất)

```yaml
# .github/workflows/build.yml
name: Build & Test
on: [push, pull_request]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          java-version: '17'
          distribution: 'temurin'
      - name: Build
        run: mvn clean package
      - name: Upload JAR
        uses: actions/upload-artifact@v4
        with:
          name: task-manager
          path: target/task-manager.jar
```
