# Tổng Quan Dự Án - Task Manager Java Desktop

## Thông Tin Chung

| Thuộc tính | Giá trị |
|-----------|---------|
| **Tên dự án** | Task Management System with Priority (Java Desktop) |
| **Phiên bản** | 1.0.0 |
| **Chuyển đổi từ** | task-management-system-with-priority-react |
| **Ngôn ngữ** | Java 17 |
| **Framework UI** | Java Swing + FlatLaf 3.4 |
| **Database** | SQLite (sqlite-jdbc 3.45.1.0) |
| **Build tool** | Maven |
| **Ngày hoàn thành** | 2026-04-06 |

---

## Mô Tả Dự Án

Ứng dụng desktop Java quản lý nhiệm vụ (tasks) với hệ thống ưu tiên (priority). Được chuyển đổi từ ứng dụng web React + Node.js sang ứng dụng desktop standalone, giữ nguyên toàn bộ chức năng và schema database.

### Tính năng chính:
- ✅ Tạo, xem, sửa, xóa nhiệm vụ (CRUD)
- ✅ Hệ thống ưu tiên 3 cấp: High, Medium, Low
- ✅ Deadline với cảnh báo nhấp nháy khi gần hạn
- ✅ Lọc theo priority và trạng thái
- ✅ Sắp xếp theo ngày, priority, thời gian tạo
- ✅ Giao diện dark theme hiện đại
- ✅ SQLite database lưu trữ cục bộ

---

## Kiến Trúc

### So sánh kiến trúc

```
React (Web - Client/Server):
  Browser → React SPA → HTTP REST API → Express → SQLite

Java (Desktop - Standalone):
  JVM → Swing UI → TaskDAO → SQLite JDBC → SQLite
```

### Cấu trúc packages

```
com.taskmanager/
├── App.java              # Entry point, FlatLaf init
├── model/
│   └── Task.java         # Data model
├── database/
│   ├── DatabaseManager.java  # DB connection (singleton)
│   └── TaskDAO.java          # CRUD operations
└── ui/
    ├── MainFrame.java        # Main window
    ├── TaskFormDialog.java   # Create/Edit dialog
    ├── TaskListPanel.java    # Task list container
    ├── TaskItemPanel.java    # Individual task card
    └── FilterSortPanel.java  # Filter & Sort controls
```

---

## Mapping Chuyển Đổi

### React → Java Component Mapping

| React (Web) | Java (Desktop) | Chức năng |
|-------------|---------------|-----------|
| `App.jsx` | `MainFrame.java` | Container chính, quản lý state |
| `TaskForm.jsx` | `TaskFormDialog.java` | Form tạo/sửa task |
| `TaskList.jsx` | `TaskListPanel.java` | Hiển thị danh sách |
| `TaskItem.jsx` | `TaskItemPanel.java` | Card từng task |
| `FilterSortControls.jsx` | `FilterSortPanel.java` | Bộ lọc/sắp xếp |
| `api.js` | `TaskDAO.java` | Data access (REST → JDBC) |
| `database.js` + `server.js` | `DatabaseManager.java` | Database management |

### React Patterns → Java Patterns

| React Pattern | Java Pattern |
|--------------|-------------|
| `useState()` | Instance variables |
| `useEffect()` | Constructor / initializer |
| Props | Constructor args + `Consumer<T>` |
| Conditional render | `if/else` trong build UI |
| `map()` render | `for` loop + `add()` |
| CSS classes | Programmatic styling |
| `fetch()` API | JDBC `PreparedStatement` |
| Modal visibility toggle | `JDialog.setVisible()` |

---

## Dependencies

| Thư viện | Version | Mục đích | Kích thước |
|---------|---------|---------|-----------|
| sqlite-jdbc | 3.45.1.0 | SQLite database driver | ~4.0 MB |
| flatlaf | 3.4 | Modern Swing Look & Feel | ~0.8 MB |
| gson | 2.10.1 | JSON (dự phòng) | ~0.3 MB |

---

## Cách Chạy

```bash
# Build
mvn clean package

# Chạy
java -jar target/task-manager.jar
```

---

## Tài Liệu Dự Án

| # | File | Nội dung |
|---|------|---------|
| 1 | [01-nhat-ky-xay-dung.md](01-nhat-ky-xay-dung.md) | Nhật ký xây dựng từng bước |
| 2 | [02-kien-truc-adr.md](02-kien-truc-adr.md) | Quyết định kiến trúc (ADR) |
| 3 | [03-hieu-nang.md](03-hieu-nang.md) | Đánh giá hiệu năng |
| 4 | [04-huong-dan-cai-dat.md](04-huong-dan-cai-dat.md) | Hướng dẫn cài đặt |
| 5 | [05-ke-hoach-kiem-thu.md](05-ke-hoach-kiem-thu.md) | Kế hoạch kiểm thử |
| 6 | [06-api-reference.md](06-api-reference.md) | Tham chiếu DAO API |
| 7 | [07-ke-hoach-trien-khai.md](07-ke-hoach-trien-khai.md) | Kế hoạch triển khai |
| 8 | [08-huong-dan-code.md](08-huong-dan-code.md) | Hướng dẫn code |
| 9 | [09-tien-trinh-hoc-tap.md](09-tien-trinh-hoc-tap.md) | Tiến trình học tập |
| 10 | [10-tong-quan-du-an.md](10-tong-quan-du-an.md) | Tổng quan dự án (file này) |

---

## Thống Kê

| Chỉ số | Giá trị |
|--------|---------|
| Tổng file Java | 7 |
| Tổng packages | 4 (root, model, database, ui) |
| Tổng dòng code Java | ~850 |
| Tổng file tài liệu | 10 |
| Fat JAR size | ~5.5 MB |
| Thời gian build | ~8s |
