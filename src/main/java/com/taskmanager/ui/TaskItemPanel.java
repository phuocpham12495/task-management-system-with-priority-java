package com.taskmanager.ui;

import com.taskmanager.model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Panel hiển thị thông tin của từng task.
 * Tương ứng với TaskItem.jsx trong phiên bản React.
 *
 * Bao gồm:
 * - Checkbox hoàn thành (toggle complete)
 * - Title, Description
 * - Priority badge (mã màu)
 * - Due date với cảnh báo urgent
 * - Nút Edit, Delete
 * - Border trái mã màu theo priority
 */
public class TaskItemPanel extends JPanel {

    // Priority colors giống CSS variables
    private static final Color PRIORITY_HIGH_COLOR = new Color(239, 68, 68);    // #ef4444
    private static final Color PRIORITY_MEDIUM_COLOR = new Color(245, 158, 11); // #f59e0b
    private static final Color PRIORITY_LOW_COLOR = new Color(16, 185, 129);    // #10b981

    private static final Color BADGE_HIGH_BG = new Color(254, 226, 226);       // #fee2e2
    private static final Color BADGE_HIGH_FG = new Color(239, 68, 68);
    private static final Color BADGE_MEDIUM_BG = new Color(254, 243, 199);     // #fef3c7
    private static final Color BADGE_MEDIUM_FG = new Color(217, 119, 6);       // #d97706
    private static final Color BADGE_LOW_BG = new Color(209, 250, 229);        // #d1fae5
    private static final Color BADGE_LOW_FG = new Color(5, 150, 105);          // #059669

    private static final Color CARD_BG = new Color(40, 40, 50);
    private static final Color TEXT_MUTED = new Color(156, 163, 175);           // #9ca3af

    private static final DateTimeFormatter DISPLAY_DATE = DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a");

    private final Task task;
    private Timer blinkTimer;

    public TaskItemPanel(Task task, Consumer<Task> onToggle, Consumer<Task> onEdit, Consumer<Task> onDelete) {
        this.task = task;
        initializeUI(onToggle, onEdit, onDelete);
    }

    private void initializeUI(Consumer<Task> onToggle, Consumer<Task> onEdit, Consumer<Task> onDelete) {
        setLayout(new BorderLayout(12, 0));
        setBackground(CARD_BG);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, getPriorityColor(task.getPriority())),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        setCursor(new Cursor(Cursor.DEFAULT_CURSOR));

        // === LEFT: Complete toggle button ===
        JButton toggleBtn = new JButton(task.isCompleted() ? "✓" : "○");
        toggleBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        toggleBtn.setForeground(task.isCompleted() ? new Color(59, 130, 246) : TEXT_MUTED);
        toggleBtn.setBackground(CARD_BG);
        toggleBtn.setBorderPainted(false);
        toggleBtn.setFocusPainted(false);
        toggleBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleBtn.setPreferredSize(new Dimension(40, 40));
        toggleBtn.addActionListener(e -> onToggle.accept(task));
        add(toggleBtn, BorderLayout.WEST);

        // === CENTER: Task content ===
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // Title
        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        if (task.isCompleted()) {
            titleLabel.setForeground(TEXT_MUTED);
            titleLabel.setText("<html><s>" + task.getTitle() + "</s></html>");
        } else {
            titleLabel.setForeground(Color.WHITE);
        }
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(titleLabel);

        // Description
        if (task.getDescription() != null && !task.getDescription().isEmpty()) {
            contentPanel.add(Box.createRigidArea(new Dimension(0, 4)));
            JLabel descLabel = new JLabel(task.getDescription());
            descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            descLabel.setForeground(TEXT_MUTED);
            descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(descLabel);
        }

        // Meta row: priority badge + due date
        contentPanel.add(Box.createRigidArea(new Dimension(0, 8)));
        JPanel metaPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        metaPanel.setOpaque(false);
        metaPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Priority badge
        JLabel badge = createPriorityBadge(task.getPriority());
        metaPanel.add(badge);

        // Due date
        if (task.getDueDate() != null) {
            JLabel dateLabel = new JLabel("⏰ " + task.getDueDate().format(DISPLAY_DATE));
            dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            if (task.isUrgent()) {
                dateLabel.setForeground(PRIORITY_HIGH_COLOR);
                dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                // Hiệu ứng nhấp nháy cho deadline gần - giống CSS animation pulse
                startBlinkAnimation(dateLabel);
            } else {
                dateLabel.setForeground(TEXT_MUTED);
            }
            metaPanel.add(dateLabel);
        }

        contentPanel.add(metaPanel);
        add(contentPanel, BorderLayout.CENTER);

        // === RIGHT: Action buttons ===
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setOpaque(false);

        JButton editBtn = createActionButton("✎", new Color(55, 55, 65), Color.WHITE);
        editBtn.addActionListener(e -> onEdit.accept(task));
        actionsPanel.add(editBtn);
        actionsPanel.add(Box.createRigidArea(new Dimension(0, 6)));

        JButton deleteBtn = createActionButton("✕", new Color(254, 226, 226), PRIORITY_HIGH_COLOR);
        deleteBtn.addActionListener(e -> onDelete.accept(task));
        actionsPanel.add(deleteBtn);

        add(actionsPanel, BorderLayout.EAST);

        // Hover effect - giống CSS task-item:hover
        addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                setBackground(new Color(48, 48, 58));
                toggleBtn.setBackground(new Color(48, 48, 58));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                setBackground(CARD_BG);
                toggleBtn.setBackground(CARD_BG);
            }
        });

        // Opacity cho completed task
        if (task.isCompleted()) {
            setAlphaComposite(0.7f);
        }
    }

    private void setAlphaComposite(float alpha) {
        // FlatLaf handles opacity nicely through component properties
        putClientProperty("FlatLaf.style", "background: fade(" + colorToHex(CARD_BG) + ", " + (int)(alpha * 100) + ")");
    }

    private String colorToHex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }

    private Color getPriorityColor(String priority) {
        return switch (priority) {
            case Task.PRIORITY_HIGH -> PRIORITY_HIGH_COLOR;
            case Task.PRIORITY_MEDIUM -> PRIORITY_MEDIUM_COLOR;
            case Task.PRIORITY_LOW -> PRIORITY_LOW_COLOR;
            default -> new Color(75, 75, 90);
        };
    }

    private JLabel createPriorityBadge(String priority) {
        JLabel badge = new JLabel(" " + priority.toUpperCase() + " ");
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setOpaque(true);

        switch (priority) {
            case Task.PRIORITY_HIGH -> {
                badge.setBackground(BADGE_HIGH_BG);
                badge.setForeground(BADGE_HIGH_FG);
            }
            case Task.PRIORITY_MEDIUM -> {
                badge.setBackground(BADGE_MEDIUM_BG);
                badge.setForeground(BADGE_MEDIUM_FG);
            }
            case Task.PRIORITY_LOW -> {
                badge.setBackground(BADGE_LOW_BG);
                badge.setForeground(BADGE_LOW_FG);
            }
        }

        badge.setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        return badge;
    }

    private JButton createActionButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(36, 36));
        btn.setMaximumSize(new Dimension(36, 36));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        return btn;
    }

    /**
     * Hiệu ứng nhấp nháy cho deadline gần/quá hạn.
     * Tương ứng với CSS animation: pulse 2s infinite trong React.
     */
    private void startBlinkAnimation(JLabel label) {
        blinkTimer = new Timer(1000, null);
        final boolean[] visible = {true};
        blinkTimer.addActionListener(e -> {
            visible[0] = !visible[0];
            label.setForeground(visible[0] ? PRIORITY_HIGH_COLOR : new Color(239, 68, 68, 120));
        });
        blinkTimer.start();
    }

    /**
     * Cleanup khi panel bị gỡ.
     */
    @Override
    public void removeNotify() {
        super.removeNotify();
        if (blinkTimer != null) {
            blinkTimer.stop();
        }
    }
}
