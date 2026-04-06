package com.taskmanager.ui;

import com.taskmanager.model.Task;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Dialog modal cho tạo mới hoặc chỉnh sửa task.
 * Tương ứng với TaskForm.jsx trong phiên bản React.
 *
 * Fields: Title, Description, Priority, DueDate
 * Validation: title không được rỗng
 */
public class TaskFormDialog extends JDialog {

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> priorityCombo;
    private JTextField dueDateField;
    private Task result = null;
    private final Task editingTask;

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    public TaskFormDialog(JFrame parent, Task editingTask) {
        super(parent, editingTask != null ? "Edit Task" : "Add New Task", true);
        this.editingTask = editingTask;
        initializeUI();
        if (editingTask != null) {
            populateForm(editingTask);
        }
    }

    private void initializeUI() {
        setSize(500, 480);
        setLocationRelativeTo(getParent());
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        mainPanel.setBackground(new Color(40, 40, 50));

        // Dialog Title
        JLabel dialogTitle = new JLabel(editingTask != null ? "✏  Edit Task" : "＋  Add New Task");
        dialogTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        dialogTitle.setForeground(new Color(96, 165, 250));
        dialogTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(dialogTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Title field
        mainPanel.add(createLabel("Title *"));
        titleField = createTextField("What needs to be done?");
        mainPanel.add(titleField);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 14)));

        // Description field
        mainPanel.add(createLabel("Description"));
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(new Color(50, 50, 60));
        descriptionArea.setForeground(Color.WHITE);
        descriptionArea.setCaretColor(Color.WHITE);
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(75, 75, 90), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        scrollPane.setBorder(null);
        mainPanel.add(scrollPane);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 14)));

        // Priority & Due Date row
        JPanel rowPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        rowPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        rowPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        rowPanel.setOpaque(false);

        // Priority
        JPanel priorityPanel = new JPanel();
        priorityPanel.setLayout(new BoxLayout(priorityPanel, BoxLayout.Y_AXIS));
        priorityPanel.setOpaque(false);
        priorityPanel.add(createLabel("Priority"));
        priorityCombo = new JComboBox<>(new String[]{Task.PRIORITY_LOW, Task.PRIORITY_MEDIUM, Task.PRIORITY_HIGH});
        priorityCombo.setSelectedItem(Task.PRIORITY_MEDIUM);
        priorityCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        priorityCombo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        priorityCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        priorityPanel.add(priorityCombo);
        rowPanel.add(priorityPanel);

        // Due Date
        JPanel dueDatePanel = new JPanel();
        dueDatePanel.setLayout(new BoxLayout(dueDatePanel, BoxLayout.Y_AXIS));
        dueDatePanel.setOpaque(false);
        dueDatePanel.add(createLabel("Due Date (yyyy-MM-ddTHH:mm)"));
        dueDateField = createTextField("2026-01-15T09:00");
        dueDateField.setText("");
        dueDatePanel.add(dueDateField);
        rowPanel.add(dueDatePanel);

        mainPanel.add(rowPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 24)));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttonPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        buttonPanel.setOpaque(false);

        JButton cancelButton = new JButton("Cancel");
        cancelButton.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        cancelButton.setBackground(new Color(55, 55, 65));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.setFocusPainted(false);
        cancelButton.setBorderPainted(false);
        cancelButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        cancelButton.setPreferredSize(new Dimension(100, 38));
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = new JButton(editingTask != null ? "Update Task" : "Save Task");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setBackground(new Color(59, 130, 246));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setBorderPainted(false);
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.setPreferredSize(new Dimension(130, 38));

        saveButton.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                saveButton.setBackground(new Color(37, 99, 235));
            }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                saveButton.setBackground(new Color(59, 130, 246));
            }
        });

        saveButton.addActionListener(e -> onSave());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        mainPanel.add(buttonPanel);

        setContentPane(mainPanel);

        // Enter key to save
        getRootPane().setDefaultButton(saveButton);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(156, 163, 175));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return label;
    }

    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(50, 50, 60));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(75, 75, 90), 1),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Placeholder text
        field.putClientProperty("JTextField.placeholderText", placeholder);

        return field;
    }

    private void populateForm(Task task) {
        titleField.setText(task.getTitle());
        descriptionArea.setText(task.getDescription() != null ? task.getDescription() : "");
        priorityCombo.setSelectedItem(task.getPriority());
        if (task.getDueDate() != null) {
            dueDateField.setText(task.getDueDate().format(DISPLAY_FORMAT));
        }
    }

    /**
     * Xử lý khi nhấn Save.
     * Validation tương tự handleSubmit trong TaskForm.jsx.
     */
    private void onSave() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task title cannot be empty",
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            titleField.requestFocus();
            return;
        }

        result = new Task();
        result.setTitle(title);
        result.setDescription(descriptionArea.getText().trim());
        result.setPriority((String) priorityCombo.getSelectedItem());

        String dueDateStr = dueDateField.getText().trim();
        if (!dueDateStr.isEmpty()) {
            try {
                result.setDueDate(LocalDateTime.parse(dueDateStr, DISPLAY_FORMAT));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Invalid date format. Use yyyy-MM-ddTHH:mm (e.g. 2026-01-15T09:00)",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
                dueDateField.requestFocus();
                return;
            }
        }

        dispose();
    }

    public Task getResult() {
        return result;
    }
}
