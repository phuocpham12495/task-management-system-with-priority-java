package com.taskmanager.ui;

import javax.swing.*;
import java.awt.*;

/**
 * Panel bộ lọc và sắp xếp tasks.
 * Tương ứng với FilterSortControls.jsx trong phiên bản React.
 *
 * Bao gồm 3 JComboBox:
 * - Filter by Priority (All / High / Medium / Low)
 * - Filter by Status (All / Incomplete / Completed)
 * - Sort By (Default / Due Date / Priority / Created)
 * - Clear Filters button
 */
public class FilterSortPanel extends JPanel {

    private JComboBox<String> priorityFilter;
    private JComboBox<String> statusFilter;
    private JComboBox<String> sortByCombo;

    private final FilterChangeListener onFilterChanged;
    private final Runnable onClear;

    private boolean isUpdating = false;

    /**
     * Functional interface for filter change callback.
     */
    @FunctionalInterface
    public interface FilterChangeListener {
        void onChanged(String priority, String status, String sortBy, String sortOrder);
    }

    // Sort options: display text -> [sortBy, sortOrder]
    private static final String[][] SORT_OPTIONS = {
        {"Default", "", ""},
        {"Due Date: Soonest First", "dueDate", "asc"},
        {"Due Date: Latest First", "dueDate", "desc"},
        {"Priority: High to Low", "priority", "asc"},
        {"Priority: Low to High", "priority", "desc"},
        {"Newest Created", "createdAt", "desc"}
    };

    public FilterSortPanel(FilterChangeListener onFilterChanged, Runnable onClear) {
        this.onFilterChanged = onFilterChanged;
        this.onClear = onClear;
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new GridBagLayout());
        setBackground(new Color(40, 40, 50));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(55, 55, 65), 1),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 4, 0, 4);
        gbc.weightx = 1.0;
        gbc.gridy = 0;

        // Priority filter
        gbc.gridx = 0;
        add(createFilterGroup("Filter by Priority", priorityFilter = createCombo(
            new String[]{"All Priorities", "High", "Medium", "Low"}
        )), gbc);

        // Status filter
        gbc.gridx = 1;
        add(createFilterGroup("Filter by Status", statusFilter = createCombo(
            new String[]{"All Statuses", "Incomplete", "Completed"}
        )), gbc);

        // Sort by
        gbc.gridx = 2;
        String[] sortDisplayNames = new String[SORT_OPTIONS.length];
        for (int i = 0; i < SORT_OPTIONS.length; i++) {
            sortDisplayNames[i] = SORT_OPTIONS[i][0];
        }
        add(createFilterGroup("Sort By", sortByCombo = createCombo(sortDisplayNames)), gbc);

        // Clear button
        gbc.gridx = 3;
        gbc.weightx = 0.6;
        JPanel clearPanel = new JPanel(new BorderLayout());
        clearPanel.setOpaque(false);
        clearPanel.add(Box.createRigidArea(new Dimension(0, 18)), BorderLayout.NORTH); // spacer for label alignment

        JButton clearBtn = new JButton("Clear Filters");
        clearBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clearBtn.setBackground(new Color(55, 55, 65));
        clearBtn.setForeground(Color.WHITE);
        clearBtn.setFocusPainted(false);
        clearBtn.setBorderPainted(false);
        clearBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        clearBtn.setPreferredSize(new Dimension(120, 34));
        clearBtn.addActionListener(e -> clearFilters());
        clearPanel.add(clearBtn, BorderLayout.CENTER);
        add(clearPanel, gbc);

        // Add listeners
        priorityFilter.addActionListener(e -> { if (!isUpdating) emitFilterChange(); });
        statusFilter.addActionListener(e -> { if (!isUpdating) emitFilterChange(); });
        sortByCombo.addActionListener(e -> { if (!isUpdating) emitFilterChange(); });
    }

    private JPanel createFilterGroup(String labelText, JComboBox<String> combo) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(156, 163, 175));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        panel.add(label);

        combo.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(combo);

        return panel;
    }

    private JComboBox<String> createCombo(String[] items) {
        JComboBox<String> combo = new JComboBox<>(items);
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return combo;
    }

    /**
     * Emit filter change event.
     * Tương ứng handleChange trong FilterSortControls.jsx.
     */
    private void emitFilterChange() {
        // Priority
        String priority = "";
        int priIdx = priorityFilter.getSelectedIndex();
        if (priIdx > 0) {
            priority = (String) priorityFilter.getSelectedItem();
        }

        // Status
        String status = "";
        int statusIdx = statusFilter.getSelectedIndex();
        if (statusIdx == 1) status = "pending";
        else if (statusIdx == 2) status = "completed";

        // Sort
        int sortIdx = sortByCombo.getSelectedIndex();
        String sortBy = SORT_OPTIONS[sortIdx][1];
        String sortOrder = SORT_OPTIONS[sortIdx][2];

        onFilterChanged.onChanged(priority, status, sortBy, sortOrder);
    }

    /**
     * Xóa toàn bộ filter, reset về mặc định.
     */
    private void clearFilters() {
        isUpdating = true;
        priorityFilter.setSelectedIndex(0);
        statusFilter.setSelectedIndex(0);
        sortByCombo.setSelectedIndex(0);
        isUpdating = false;
        onClear.run();
    }
}
