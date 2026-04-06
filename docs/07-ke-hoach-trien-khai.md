# Kế Hoạch Triển Khai - Task Manager Java Desktop

## 1. Phân Tích Tính Năng

### P0 - Bắt buộc (Core)
| # | Tính năng | Trạng thái |
|---|----------|-----------|
| 1 | Tạo task mới (title, description, priority, dueDate) | ✅ Hoàn thành |
| 2 | Xem danh sách tasks | ✅ Hoàn thành |
| 3 | Chỉnh sửa task | ✅ Hoàn thành |
| 4 | Xóa task (có confirm) | ✅ Hoàn thành |
| 5 | Toggle hoàn thành/chưa hoàn thành | ✅ Hoàn thành |
| 6 | SQLite database persistence | ✅ Hoàn thành |

### P1 - Quan trọng
| # | Tính năng | Trạng thái |
|---|----------|-----------|
| 7 | Filter theo priority | ✅ Hoàn thành |
| 8 | Filter theo status (pending/completed) | ✅ Hoàn thành |
| 9 | Sort theo dueDate, priority, createdAt | ✅ Hoàn thành |
| 10 | Clear filters | ✅ Hoàn thành |

### P2 - Nên có
| # | Tính năng | Trạng thái |
|---|----------|-----------|
| 11 | Priority badge mã màu | ✅ Hoàn thành |
| 12 | Border trái mã màu theo priority | ✅ Hoàn thành |
| 13 | Cảnh báo deadline gần (nhấp nháy) | ✅ Hoàn thành |
| 14 | Strikethrough cho task hoàn thành | ✅ Hoàn thành |
| 15 | Dark theme (FlatLaf) | ✅ Hoàn thành |

### P3 - Tùy chọn (Tương lai)
| # | Tính năng | Trạng thái |
|---|----------|-----------|
| 16 | Export/Import tasks (JSON) | 📋 Dự kiến |
| 17 | Tìm kiếm task theo keyword | 📋 Dự kiến |
| 18 | Notification hệ thống | 📋 Dự kiến |
| 19 | Phím tắt (keyboard shortcuts) | 📋 Dự kiến |
| 20 | Undo xóa task | 📋 Dự kiến |

---

## 2. Phân Rã Nhiệm Vụ Theo Sprint

### Sprint 1: Core Foundation ✅
- [x] Khởi tạo Maven project
- [x] Tạo Task model
- [x] Tạo DatabaseManager (singleton)
- [x] Tạo TaskDAO (CRUD)
- [x] Tạo App entry point

### Sprint 2: UI Layer ✅
- [x] MainFrame layout
- [x] TaskFormDialog (create/edit)
- [x] TaskListPanel
- [x] TaskItemPanel (priority colors, badges)
- [x] FilterSortPanel

### Sprint 3: Polish & UX ✅
- [x] FlatLaf Dark theme
- [x] Hover effects
- [x] Blink animation cho urgent tasks
- [x] Strikethrough cho completed
- [x] Empty state UI

### Sprint 4: Documentation ✅
- [x] 10 tài liệu tiếng Việt theo CLAUDE.md

---

## 3. Đồ Thị Phụ Thuộc

```
App.java
  ├── DatabaseManager.java (singleton init)
  └── MainFrame.java
        ├── TaskDAO.java
        │     └── DatabaseManager.java (get connection)
        │           └── Task.java (model)
        ├── FilterSortPanel.java
        ├── TaskListPanel.java
        │     └── TaskItemPanel.java
        │           └── Task.java (display data)
        └── TaskFormDialog.java
              └── Task.java (create/edit)
```

**Thứ tự build:**
1. `Task.java` (không phụ thuộc)
2. `DatabaseManager.java` (không phụ thuộc)
3. `TaskDAO.java` (phụ thuộc: Task, DatabaseManager)
4. `TaskItemPanel.java` (phụ thuộc: Task)
5. `TaskListPanel.java` (phụ thuộc: TaskItemPanel, Task)
6. `FilterSortPanel.java` (không phụ thuộc)
7. `TaskFormDialog.java` (phụ thuộc: Task)
8. `MainFrame.java` (phụ thuộc: tất cả)
9. `App.java` (phụ thuộc: MainFrame, DatabaseManager)

---

## 4. Đánh Giá Rủi Ro

| Rủi ro | Mức độ | Giải pháp |
|--------|--------|-----------|
| SQLite file bị corrupt | Trung bình | Backup tự động, validate khi mở |
| FlatLaf không tương thích hệ điều hành | Thấp | Fallback về System L&F |
| Memory leak từ animation timers | Thấp | Đã xử lý: cleanup trong removeNotify() |
| Concurrent DB access | Thấp | Singleton + EDT ensures single-thread |
| Date parsing errors | Thấp | Đã xử lý: multiple format support |

---

## 5. Kế Hoạch Triển Khai JSON

```json
{
  "project": "task-management-system-with-priority-java",
  "version": "1.0.0",
  "status": "completed",
  "sprints": {
    "total": 4,
    "completed": 4
  },
  "features": {
    "p0": { "total": 6, "completed": 6 },
    "p1": { "total": 4, "completed": 4 },
    "p2": { "total": 5, "completed": 5 },
    "p3": { "total": 5, "completed": 0 }
  },
  "completion_percentage": 100,
  "next_steps": ["Export/Import JSON", "Search", "Notifications"]
}
```
