# Nhật Ký Xây Dựng - Task Manager Java Desktop

## Thông Tin Dự Án
- **Dự án**: Task Management System with Priority (Java Desktop)
- **Chuyển đổi từ**: React + Node.js + SQLite → Java Swing + SQLite JDBC
- **Ngày bắt đầu**: 2026-04-06
- **Công cụ AI**: Antigravity AI Agent

---

## Bước 1: Phân Tích Ứng Dụng React Gốc
**Thời gian**: 2026-04-06T11:14

### Cấu trúc được phân tích:
- **Frontend**: React (Vite), 5 components (App, TaskForm, TaskList, TaskItem, FilterSortControls)
- **Backend**: Node.js Express, 5 REST endpoints (GET/POST/PUT/DELETE)
- **Database**: SQLite với bảng `tasks` (8 cột)
- **Dependencies**: lucide-react (icons), date-fns (date formatting)

### Quyết định:
- Chuyển từ kiến trúc client-server sang ứng dụng desktop standalone
- Loại bỏ REST API, thay bằng DAO trực tiếp
- Giữ nguyên schema database SQLite

---

## Bước 2: Khởi Tạo Cấu Trúc Maven
**Thời gian**: 2026-04-06T11:16

### Tạo pom.xml:
- GroupId: `com.taskmanager`
- ArtifactId: `task-manager-priority`
- Java 17 + Maven Shade Plugin (fat JAR)

### Dependencies chọn:
| Dependency | Version | Lý do |
|-----------|---------|-------|
| sqlite-jdbc | 3.45.1.0 | Tương thích SQLite giống React app |
| flatlaf | 3.4 | Look & Feel hiện đại cho Swing |
| gson | 2.10.1 | Xử lý JSON (dự phòng) |

---

## Bước 3: Tạo Database Layer
**Thời gian**: 2026-04-06T11:17

### Các class được tạo:
1. **Task.java** (model) - POJO với 8 fields, hàm `isUrgent()` kiểm tra deadline 24h
2. **DatabaseManager.java** - Singleton, kết nối SQLite JDBC, tự tạo bảng
3. **TaskDAO.java** - CRUD + filter/sort, logic query giống hệt server.js

### Quyết định thiết kế:
- Dùng `LocalDateTime` thay vì `String` cho dates → type-safe
- Singleton pattern cho DatabaseManager → đảm bảo 1 connection
- PreparedStatement cho tất cả queries → chống SQL injection

---

## Bước 4: Tạo UI Layer (Java Swing + FlatLaf)
**Thời gian**: 2026-04-06T11:18

### Mapping React Components → Java Classes:
| React | Java | Vai trò |
|-------|------|---------|
| App.jsx | MainFrame.java | Container chính, state management |
| TaskForm.jsx | TaskFormDialog.java | Modal form tạo/sửa task |
| TaskList.jsx | TaskListPanel.java | Danh sách task |
| TaskItem.jsx | TaskItemPanel.java | Card từng task |
| FilterSortControls.jsx | FilterSortPanel.java | Bộ lọc & sắp xếp |

### Tính năng UI:
- FlatLaf Dark theme
- Border trái mã màu theo priority (đỏ/cam/xanh)
- Priority badge với màu nền
- Hiệu ứng nhấp nháy cho deadline gần/quá hạn
- Hover effects trên task cards
- Strikethrough cho task đã hoàn thành

---

## Bước 5: Build & Test
**Thời gian**: 2026-04-06T11:26

### Kết quả:
- ✅ `mvn clean compile` - Thành công (exit code 0)
- ✅ `mvn package` - Tạo fat JAR thành công
- ✅ `java -jar target/task-manager.jar` - Ứng dụng chạy, database kết nối OK
- ⚠️ SLF4J warning (harmless) - không ảnh hưởng chức năng

### Output khi chạy:
```
Connected to the SQLite database.
Table "tasks" is ready.
Database connection closed.
```

---

## Tổng Kết
| Chỉ số | Giá trị |
|--------|---------|
| Tổng file Java | 7 |
| Tổng packages | 3 (model, database, ui) |
| Dependencies | 3 |
| Thời gian build | < 10s |
| Kết quả | ✅ Thành công |
