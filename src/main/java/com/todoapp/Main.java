package com.todoapp;

import com.todoapp.gui.TodoAppGUI;
import com.todoapp.util.SimpleDatabaseConnection;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main class to start the Todo Application
 */
public class Main {
    public static void main(String[] args) {
        // Test database connection
        try (Connection conn = SimpleDatabaseConnection.getConnection()) {
            System.out.println("Database connection successful!");
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Please make sure MySQL is running and the database is set up correctly.");
            System.exit(1);
        }

        // Set look and feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ClassNotFoundException | InstantiationException | 
                 IllegalAccessException | UnsupportedLookAndFeelException e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }

        // Create and show the GUI on the Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            try {
                new TodoAppGUI().setVisible(true);
            } catch (Exception e) {
                System.err.println("Error starting application: " + e.getMessage());
                e.printStackTrace();
            }
        });

        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Application shutdown complete.");
        }));
    }
}
