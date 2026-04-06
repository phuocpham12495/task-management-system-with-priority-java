# Bản Ghi Quyết Định Kiến Trúc (ADR) - Task Manager Java

## ADR-001: Chọn Java Swing + FlatLaf cho Desktop App

### Trạng thái
Đã chấp nhận

### Bối cảnh
Cần chuyển đổi ứng dụng web React (client-server) sang ứng dụng desktop Java độc lập. Ứng dụng gốc sử dụng React + Node.js Express + SQLite.

### Quyết định
Sử dụng **Java Swing** với theme **FlatLaf Dark** cho giao diện, kết hợp **SQLite JDBC** cho database.

### Lý do
- Swing là framework GUI tích hợp sẵn trong JDK, không cần cài thêm
- FlatLaf cung cấp giao diện hiện đại, hỗ trợ dark mode
- SQLite JDBC cho phép giữ nguyên schema database từ React app
- Standalone JAR dễ phân phối, không cần server riêng

### Đánh đổi được xem xét
| Phương án | Ưu điểm | Nhược điểm | Quyết định |
|----------|---------|------------|-----------|
| JavaFX | UI hiện đại, CSS support | Cần module system, nặng hơn | ❌ Không chọn |
| Swing + FlatLaf | Nhẹ, tích hợp sẵn, FlatLaf đẹp | API cũ hơn JavaFX | ✅ Chọn |
| Spring Boot Web | Giống kiến trúc gốc | Không phải desktop app | ❌ Không chọn |

---

## ADR-002: Mẫu Thiết Kế - DAO Pattern

### Trạng thái
Đã chấp nhận

### Bối cảnh
Trong React app, data flow qua REST API (api.js → Express → SQLite). Cần thay thế bằng cách truy cập DB trực tiếp trong desktop app.

### Quyết định
Sử dụng **DAO (Data Access Object) pattern** với class `TaskDAO.java`.

### Lý do
- Tách biệt logic truy cập dữ liệu khỏi UI
- Mapping 1:1 với các API endpoints của React app
- Dễ test và maintain

### Mapping API → DAO
```
GET    /api/tasks      →  TaskDAO.getAllTasks(priority, status, sortBy, sortOrder)
GET    /api/tasks/:id  →  TaskDAO.getTaskById(id)
POST   /api/tasks      →  TaskDAO.createTask(task)
PUT    /api/tasks/:id  →  TaskDAO.updateTask(task)
DELETE /api/tasks/:id  →  TaskDAO.deleteTask(id)
```

---

## ADR-003: Singleton Pattern cho Database Connection

### Trạng thái
Đã chấp nhận

### Bối cảnh
Ứng dụng desktop cần quản lý 1 kết nối database duy nhất trong suốt lifecycle.

### Quyết định
Sử dụng **Singleton pattern** cho `DatabaseManager.java`.

### Lý do
- SQLite hoạt động tốt nhất với 1 connection
- Tránh resource leak do mở nhiều connection
- Shutdown hook đảm bảo đóng connection an toàn

---

## ADR-004: Component → Panel Mapping

### Trạng thái
Đã chấp nhận

### Bối cảnh
React components cần được chuyển sang Java Swing components.

### Quyết định
Mỗi React component map sang 1 Java class:

| React Pattern | Java Pattern |
|--------------|-------------|
| Component state (useState) | Instance variables |
| Props | Constructor parameters / Callbacks |
| useEffect | Constructor initialization |
| Event handlers | ActionListener / Consumer\<Task\> |
| Conditional rendering | if/else trong build UI |
| CSS classes | setProgrammatic styling |
| Modal dialog | JDialog |

### Dependency & Version
| Thư viện | Phiên bản | Mục đích |
|---------|-----------|---------|
| sqlite-jdbc | 3.45.1.0 | SQLite driver |
| flatlaf | 3.4 | Modern Swing L&F |
| gson | 2.10.1 | JSON (dự phòng) |
| Java | 17 | LTS, text blocks, switch expressions |
| Maven | 3.x | Build & dependency management |
