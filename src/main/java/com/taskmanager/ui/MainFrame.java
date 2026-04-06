package com.taskmanager.ui;

import com.taskmanager.database.TaskDAO;
import com.taskmanager.model.Task;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Frame chính của ứng dụng Task Manager.
 * Tương ứng với App.jsx trong phiên bản React.
 *
 * Quản lý state và điều phối giữa các panel con:
 * - FilterSortPanel (bộ lọc/sắp xếp)
 * - TaskListPanel (danh sách task)
 * - TaskFormDialog (form tạo/sửa)
 */
public class MainFrame extends JFrame {

    private final TaskDAO taskDAO;
    private TaskListPanel taskListPanel;
    private FilterSortPanel filterSortPanel;

    // Current filter/sort state
    private String currentPriority = null;
    private String currentStatus = null;
    private String currentSortBy = null;
    private String currentSortOrder = null;

    public MainFrame() {
        this.taskDAO = new TaskDAO();
        initializeUI();
        loadTasks();
    }

    private void initializeUI() {
        setTitle("Task Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(850, 650));
        setPreferredSize(new Dimension(900, 750));

        // Main content panel với padding
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        mainPanel.setBackground(new Color(30, 30, 36));

        // === HEADER ===
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // === CENTER CONTENT ===
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(30, 30, 36));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 24, 24));

        // Add Task button
        JButton addButton = createAddButton();
        JPanel addBtnWrapper = new JPanel(new BorderLayout());
        addBtnWrapper.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        addBtnWrapper.setBackground(new Color(30, 30, 36));
        addBtnWrapper.add(addButton, BorderLayout.CENTER);
        contentPanel.add(addBtnWrapper);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // Filter/Sort controls
        filterSortPanel = new FilterSortPanel(this::onFilterChanged, this::onClearFilters);
        filterSortPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        contentPanel.add(filterSortPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // Task list (trong scroll pane)
        taskListPanel = new TaskListPanel(
            this::onToggleComplete,
            this::onEditTask,
            this::onDeleteTask
        );

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBackground(new Color(30, 30, 36));
        scrollPane.getViewport().setBackground(new Color(30, 30, 36));

        contentPanel.add(scrollPane);

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(37, 37, 46));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(55, 55, 65)),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));

        JLabel titleLabel = new JLabel("✦ Task Manager");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(new Color(96, 165, 250)); // --primary: #3b82f6 lighter for dark
        headerPanel.add(titleLabel, BorderLayout.WEST);

        // Task counter badge
        JLabel subtitleLabel = new JLabel("Manage your tasks with priority");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(156, 163, 175)); // text-muted
        headerPanel.add(subtitleLabel, BorderLayout.EAST);

        return headerPanel;
    }

    private JButton createAddButton() {
        JButton addButton = new JButton("＋  Add New Task");
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addButton.setBackground(new Color(59, 130, 246)); // --primary
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        addButton.setBorderPainted(false);
        addButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        addButton.setPreferredSize(new Dimension(0, 44));

        addButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                addButton.setBackground(new Color(37, 99, 235)); // --primary-hover
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                addButton.setBackground(new Color(59, 130, 246));
            }
        });

        addButton.addActionListener(e -> showTaskForm(null));
        return addButton;
    }

    // === EVENT HANDLERS (tương ứng với handlers trong App.jsx) ===

    /**
     * Load tasks từ DB với filter/sort hiện tại.
     * Tương ứng loadTasks() trong App.jsx.
     */
    public void loadTasks() {
        List<Task> tasks = taskDAO.getAllTasks(currentPriority, currentStatus, currentSortBy, currentSortOrder);
        taskListPanel.setTasks(tasks);
    }

    /**
     * Hiện form tạo/sửa task.
     * Tương ứng với TaskForm component hiện lên.
     */
    private void showTaskForm(Task editingTask) {
        TaskFormDialog dialog = new TaskFormDialog(this, editingTask);
        dialog.setVisible(true);

        // Sau khi dialog đóng, kiểm tra kết quả
        Task result = dialog.getResult();
        if (result != null) {
            if (editingTask != null) {
                // Update existing
                result.setId(editingTask.getId());
                result.setCompletedAt(editingTask.getCompletedAt());
                taskDAO.updateTask(result);
            } else {
                // Create new
                taskDAO.createTask(result);
            }
            loadTasks();
        }
    }

    /**
     * Toggle trạng thái hoàn thành.
     * Tương ứng handleToggleComplete trong TaskItem.jsx.
     */
    private void onToggleComplete(Task task) {
        if (task.isCompleted()) {
            task.setCompletedAt(null);
        } else {
            task.setCompletedAt(java.time.LocalDateTime.now());
        }
        taskDAO.updateTask(task);
        loadTasks();
    }

    /**
     * Mở form chỉnh sửa task.
     * Tương ứng handleEditClick trong App.jsx.
     */
    private void onEditTask(Task task) {
        showTaskForm(task);
    }

    /**
     * Xóa task với xác nhận.
     * Tương ứng handleDeleteTask trong App.jsx.
     */
    private void onDeleteTask(Task task) {
        int result = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this task?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (result == JOptionPane.YES_OPTION) {
            taskDAO.deleteTask(task.getId());
            loadTasks();
        }
    }

    /**
     * Khi filter/sort thay đổi.
     * Tương ứng handleFilterChange trong App.jsx.
     */
    private void onFilterChanged(String priority, String status, String sortBy, String sortOrder) {
        this.currentPriority = (priority != null && !priority.isEmpty()) ? priority : null;
        this.currentStatus = (status != null && !status.isEmpty()) ? status : null;
        this.currentSortBy = (sortBy != null && !sortBy.isEmpty()) ? sortBy : null;
        this.currentSortOrder = (sortOrder != null && !sortOrder.isEmpty()) ? sortOrder : null;
        loadTasks();
    }

    /**
     * Xóa toàn bộ filter.
     * Tương ứng handleClearFilters trong App.jsx.
     */
    private void onClearFilters() {
        this.currentPriority = null;
        this.currentStatus = null;
        this.currentSortBy = null;
        this.currentSortOrder = null;
        loadTasks();
    }
}
