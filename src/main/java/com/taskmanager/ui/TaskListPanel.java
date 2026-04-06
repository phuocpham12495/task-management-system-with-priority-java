package com.taskmanager.ui;

import com.taskmanager.model.Task;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;

/**
 * Panel chứa danh sách các TaskItemPanel.
 * Tương ứng với TaskList.jsx trong phiên bản React.
 *
 * Hiển thị:
 * - Danh sách task items
 * - Message "No tasks yet" khi danh sách rỗng
 */
public class TaskListPanel extends JPanel {

    private final Consumer<Task> onToggle;
    private final Consumer<Task> onEdit;
    private final Consumer<Task> onDelete;

    private static final Color BG_COLOR = new Color(30, 30, 36);
    private static final Color TEXT_MUTED = new Color(156, 163, 175);

    public TaskListPanel(Consumer<Task> onToggle, Consumer<Task> onEdit, Consumer<Task> onDelete) {
        this.onToggle = onToggle;
        this.onEdit = onEdit;
        this.onDelete = onDelete;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(BG_COLOR);
    }

    /**
     * Cập nhật danh sách task.
     * Tương ứng với việc render tasks.map() trong TaskList.jsx.
     */
    public void setTasks(List<Task> tasks) {
        removeAll();

        if (tasks == null || tasks.isEmpty()) {
            add(Box.createRigidArea(new Dimension(0, 20)));
            add(createEmptyState());
        } else {
            for (Task task : tasks) {
                TaskItemPanel item = new TaskItemPanel(task, onToggle, onEdit, onDelete);
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                add(item);
                add(Box.createRigidArea(new Dimension(0, 10)));
            }
        }

        revalidate();
        repaint();
    }

    /**
     * Tạo panel hiển thị khi không có task.
     * Tương ứng với empty state UI trong TaskList.jsx.
     */
    private JPanel createEmptyState() {
        JPanel emptyPanel = new JPanel();
        emptyPanel.setLayout(new BoxLayout(emptyPanel, BoxLayout.Y_AXIS));
        emptyPanel.setBackground(new Color(40, 40, 50));
        emptyPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));
        emptyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        emptyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Icon
        JLabel iconLabel = new JLabel("📋", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyPanel.add(iconLabel);
        emptyPanel.add(Box.createRigidArea(new Dimension(0, 12)));

        // Title
        JLabel titleLabel = new JLabel("No tasks yet, add one!");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(TEXT_MUTED);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyPanel.add(titleLabel);

        // Subtitle
        JLabel subtitleLabel = new JLabel("Your to-do list is currently empty.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(new Color(107, 114, 128));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyPanel.add(subtitleLabel);

        return emptyPanel;
    }
}
