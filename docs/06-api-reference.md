# API Reference - Task Manager Java Desktop

## Tổng Quan
Ứng dụng Java Desktop không sử dụng REST API. Thay vào đó, tất cả thao tác dữ liệu được thực hiện thông qua **TaskDAO** class, kết nối trực tiếp với SQLite database.

Tài liệu này mô tả các phương thức public của TaskDAO và cấu trúc dữ liệu.

---

## 1. Task Model

### Cấu trúc Task

```java
public class Task {
    private int id;                    // Auto-increment primary key
    private String title;              // NOT NULL
    private String description;        // Nullable
    private String priority;           // "Low" | "Medium" | "High", mặc định "Medium"
    private LocalDateTime dueDate;     // Nullable
    private LocalDateTime completedAt; // Nullable (null = chưa hoàn thành)
    private LocalDateTime createdAt;   // Auto-set khi tạo
    private LocalDateTime updatedAt;   // Auto-set khi tạo/cập nhật
}
```

### Hằng số Priority
```java
Task.PRIORITY_LOW    = "Low"
Task.PRIORITY_MEDIUM = "Medium"
Task.PRIORITY_HIGH   = "High"
```

### Phương thức hữu ích
| Method | Return | Mô tả |
|--------|--------|--------|
| `isCompleted()` | boolean | `completedAt != null` |
| `isUrgent()` | boolean | `dueDate` trong 24h hoặc quá hạn (và chưa complete) |

---

## 2. TaskDAO Methods

### 2.1 getAllTasks

```java
List<Task> getAllTasks(String priority, String status, String sortBy, String sortOrder)
```

**Tương ứng**: `GET /api/tasks` trong React app

**Parameters:**

| Param | Type | Giá trị hợp lệ | Mặc định |
|-------|------|-----------------|----------|
| priority | String | `null`, `"High"`, `"Medium"`, `"Low"` | `null` (tất cả) |
| status | String | `null`, `"completed"`, `"pending"` | `null` (tất cả) |
| sortBy | String | `null`, `"dueDate"`, `"priority"`, `"createdAt"` | `null` (createdAt DESC) |
| sortOrder | String | `null`, `"asc"`, `"desc"` | `"asc"` |

**Return**: `List<Task>` - danh sách tasks đã filter/sort

**SQL Logic:**
```sql
-- Filter priority
WHERE priority = ?

-- Filter status
WHERE completedAt IS NOT NULL  -- completed
WHERE completedAt IS NULL      -- pending

-- Sort by priority (custom order)
ORDER BY CASE priority
    WHEN 'High' THEN 1
    WHEN 'Medium' THEN 2
    WHEN 'Low' THEN 3
END ASC|DESC

-- Sort by dueDate (null-safe)
ORDER BY IFNULL(dueDate, '9999-12-31') ASC|DESC

-- Default sort
ORDER BY createdAt DESC
```

---

### 2.2 getTaskById

```java
Task getTaskById(int id)
```

**Tương ứng**: `GET /api/tasks/:id`

**Parameters:**
| Param | Type | Mô tả |
|-------|------|-------|
| id | int | ID của task |

**Return**: `Task` hoặc `null` nếu không tìm thấy

---

### 2.3 createTask

```java
Task createTask(Task task)
```

**Tương ứng**: `POST /api/tasks`

**Parameters:**
| Field | Bắt buộc | Mô tả |
|-------|----------|-------|
| task.title | ✅ | Tiêu đề task |
| task.description | ❌ | Mô tả chi tiết |
| task.priority | ❌ | Mặc định "Medium" |
| task.dueDate | ❌ | Deadline |

**Return**: `Task` đã tạo (bao gồm id, createdAt, updatedAt) hoặc `null` nếu lỗi

**Lưu ý**: `createdAt` và `updatedAt` được set tự động bằng `LocalDateTime.now()`

---

### 2.4 updateTask

```java
Task updateTask(Task task)
```

**Tương ứng**: `PUT /api/tasks/:id`

**Parameters:**
| Field | Mô tả |
|-------|-------|
| task.id | ID task cần update (bắt buộc) |
| task.title | Title mới |
| task.description | Description mới |
| task.priority | Priority mới |
| task.dueDate | Due date mới (null để xóa) |
| task.completedAt | Set để đánh dấu complete, null để bỏ |

**Return**: `Task` đã cập nhật hoặc `null` nếu lỗi

**Lưu ý**: `updatedAt` được set tự động

---

### 2.5 deleteTask

```java
boolean deleteTask(int id)
```

**Tương ứng**: `DELETE /api/tasks/:id`

**Parameters:**
| Param | Type | Mô tả |
|-------|------|-------|
| id | int | ID task cần xóa |

**Return**: `true` nếu xóa thành công, `false` nếu không tìm thấy hoặc lỗi

---

## 3. Database Schema

```sql
CREATE TABLE IF NOT EXISTS tasks (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    priority TEXT NOT NULL DEFAULT 'Medium'
        CHECK(priority IN ('Low', 'Medium', 'High')),
    dueDate TEXT,
    completedAt TEXT,
    createdAt TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedAt TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
```

---

## 4. Xử Lý Lỗi

| Tình huống | Hành vi |
|-----------|---------|
| DB connection fail | Log lỗi, app có thể crash |
| Query fail | Log lỗi, trả về empty list/null |
| Invalid date format | Log lỗi, trả về null cho field đó |
| Task not found (delete) | Trả về `false` |
| Task not found (getById) | Trả về `null` |
