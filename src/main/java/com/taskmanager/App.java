package com.taskmanager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.taskmanager.database.DatabaseManager;
import com.taskmanager.ui.MainFrame;

import javax.swing.*;

/**
 * Entry point cho ứng dụng Task Manager.
 * Khởi tạo FlatLaf Dark theme và launch MainFrame.
 */
public class App {

    public static void main(String[] args) {
        // Cài đặt FlatLaf Look and Feel
        try {
            UIManager.setLookAndFeel(new FlatDarkLaf());

            // Tùy chỉnh thêm cho giao diện đẹp hơn
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf: " + e.getMessage());
        }

        // Khởi tạo database
        DatabaseManager.getInstance();

        // Chạy UI trên EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });

        // Đóng database khi tắt ứng dụng
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseManager.getInstance().close();
        }));
    }
}
