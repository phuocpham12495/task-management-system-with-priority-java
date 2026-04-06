package com.taskmanager.database;

import com.taskmanager.model.Task;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object cho bảng tasks.
 * Tương ứng với các API endpoints trong server.js và api.js của phiên bản React.
 *
 * Mapping:
 *   GET /api/tasks         → getAllTasks()
 *   GET /api/tasks/:id     → getTaskById()
 *   POST /api/tasks        → createTask()
 *   PUT /api/tasks/:id     → updateTask()
 *   DELETE /api/tasks/:id  → deleteTask()
 */
public class TaskDAO {

    private final Connection connection;
    private static final DateTimeFormatter DB_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public TaskDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    /**
     * Lấy tất cả tasks, hỗ trợ filter và sort.
     * Logic tương tự GET /api/tasks trong server.js.
     *
     * @param priority   Filter theo priority (null = tất cả)
     * @param status     "completed" hoặc "pending" (null = tất cả)
     * @param sortBy     "dueDate", "priority", hoặc "createdAt"
     * @param sortOrder  "asc" hoặc "desc"
     */
    public List<Task> getAllTasks(String priority, String status, String sortBy, String sortOrder) {
        List<Task> tasks = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM tasks WHERE 1=1");
        List<Object> params = new ArrayList<>();

        // Filter by priority
        if (priority != null && !priority.isEmpty()) {
            sql.append(" AND priority = ?");
            params.add(priority);
        }

        // Filter by status
        if ("completed".equals(status)) {
            sql.append(" AND completedAt IS NOT NULL");
        } else if ("pending".equals(status)) {
            sql.append(" AND completedAt IS NULL");
        }

        // Sort — logic giống hệt server.js
        if (sortBy != null && !sortBy.isEmpty()) {
            List<String> allowedSortFields = List.of("dueDate", "priority", "createdAt");
            if (allowedSortFields.contains(sortBy)) {
                String order = "desc".equalsIgnoreCase(sortOrder) ? "DESC" : "ASC";

                if ("priority".equals(sortBy)) {
                    sql.append(" ORDER BY CASE priority WHEN 'High' THEN 1 WHEN 'Medium' THEN 2 WHEN 'Low' THEN 3 END ")
                       .append(order);
                } else if ("dueDate".equals(sortBy)) {
                    sql.append(" ORDER BY IFNULL(dueDate, '9999-12-31') ").append(order);
                } else {
                    sql.append(" ORDER BY ").append(sortBy).append(" ").append(order);
                }
            }
        } else {
            // Mặc định: sort theo createdAt DESC
            sql.append(" ORDER BY createdAt DESC");
        }

        try (PreparedStatement pstmt = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                pstmt.setObject(i + 1, params.get(i));
            }

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                tasks.add(mapResultSetToTask(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching tasks: " + e.getMessage());
        }

        return tasks;
    }

    /**
     * Lấy 1 task theo ID. Tương ứng GET /api/tasks/:id
     */
    public Task getTaskById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToTask(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching task by id: " + e.getMessage());
        }
        return null;
    }

    /**
     * Tạo mới task. Tương ứng POST /api/tasks
     */
    public Task createTask(Task task) {
        String sql = "INSERT INTO tasks (title, description, priority, dueDate, createdAt, updatedAt) VALUES (?, ?, ?, ?, ?, ?)";
        String now = LocalDateTime.now().format(DB_FORMATTER);

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getPriority());
            pstmt.setString(4, task.getDueDate() != null ? task.getDueDate().format(DB_FORMATTER) : null);
            pstmt.setString(5, now);
            pstmt.setString(6, now);

            pstmt.executeUpdate();

            ResultSet keys = pstmt.getGeneratedKeys();
            if (keys.next()) {
                int newId = keys.getInt(1);
                return getTaskById(newId);
            }
        } catch (SQLException e) {
            System.err.println("Error creating task: " + e.getMessage());
        }
        return null;
    }

    /**
     * Cập nhật task. Tương ứng PUT /api/tasks/:id
     * Chỉ cập nhật các trường được set (non-null trên đối tượng updates).
     */
    public Task updateTask(Task task) {
        String sql = "UPDATE tasks SET title = ?, description = ?, priority = ?, dueDate = ?, completedAt = ?, updatedAt = ? WHERE id = ?";
        String now = LocalDateTime.now().format(DB_FORMATTER);

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, task.getTitle());
            pstmt.setString(2, task.getDescription());
            pstmt.setString(3, task.getPriority());
            pstmt.setString(4, task.getDueDate() != null ? task.getDueDate().format(DB_FORMATTER) : null);
            pstmt.setString(5, task.getCompletedAt() != null ? task.getCompletedAt().format(DB_FORMATTER) : null);
            pstmt.setString(6, now);
            pstmt.setInt(7, task.getId());

            pstmt.executeUpdate();
            return getTaskById(task.getId());
        } catch (SQLException e) {
            System.err.println("Error updating task: " + e.getMessage());
        }
        return null;
    }

    /**
     * Xóa task theo ID. Tương ứng DELETE /api/tasks/:id
     */
    public boolean deleteTask(int id) {
        String sql = "DELETE FROM tasks WHERE id = ?";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int changes = pstmt.executeUpdate();
            return changes > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting task: " + e.getMessage());
        }
        return false;
    }

    /**
     * Map ResultSet row thành Task object.
     */
    private Task mapResultSetToTask(ResultSet rs) throws SQLException {
        Task task = new Task();
        task.setId(rs.getInt("id"));
        task.setTitle(rs.getString("title"));
        task.setDescription(rs.getString("description"));
        task.setPriority(rs.getString("priority"));

        String dueDate = rs.getString("dueDate");
        if (dueDate != null && !dueDate.isEmpty()) {
            task.setDueDate(parseDateTime(dueDate));
        }

        String completedAt = rs.getString("completedAt");
        if (completedAt != null && !completedAt.isEmpty()) {
            task.setCompletedAt(parseDateTime(completedAt));
        }

        String createdAt = rs.getString("createdAt");
        if (createdAt != null && !createdAt.isEmpty()) {
            task.setCreatedAt(parseDateTime(createdAt));
        }

        String updatedAt = rs.getString("updatedAt");
        if (updatedAt != null && !updatedAt.isEmpty()) {
            task.setUpdatedAt(parseDateTime(updatedAt));
        }

        return task;
    }

    /**
     * Parse chuỗi datetime từ DB, hỗ trợ nhiều format khác nhau.
     */
    private LocalDateTime parseDateTime(String dateStr) {
        try {
            // Thử ISO format trước (yyyy-MM-ddTHH:mm:ss)
            if (dateStr.contains("T")) {
                // Cắt bỏ timezone info nếu có (ví dụ: .000Z)
                String clean = dateStr;
                if (clean.endsWith("Z")) {
                    clean = clean.substring(0, clean.length() - 1);
                }
                // Cắt bỏ milliseconds nếu có
                int dotIndex = clean.indexOf('.');
                if (dotIndex > 0) {
                    clean = clean.substring(0, dotIndex);
                }
                return LocalDateTime.parse(clean, DB_FORMATTER);
            }
            // SQLite CURRENT_TIMESTAMP format: yyyy-MM-dd HH:mm:ss
            return LocalDateTime.parse(dateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        } catch (Exception e) {
            System.err.println("Error parsing date: " + dateStr + " - " + e.getMessage());
            return null;
        }
    }
}
