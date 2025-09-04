package com.pgmgmt.main;

import com.pgmgmt.util.DatabaseConfig;
import com.pgmgmt.view.LoginWindow;

import javax.swing.*;

/**
 * Main class - Entry point for the PG Management System
 */
public class PGManagementApp {
    
    public static void main(String[] args) {
        // Set look and feel for better UI
        try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Could not set look and feel: " + e.getMessage());
        }
        
        // Test database connection
        if (!DatabaseConfig.testConnection()) {
            JOptionPane.showMessageDialog(null, 
                "Failed to connect to database!\n" +
                "Please ensure MySQL is running and the database is set up correctly.\n" +
                "Check the database configuration in DatabaseConfig.java",
                "Database Connection Error", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        // Start the application
        SwingUtilities.invokeLater(() -> {
            try {
                new LoginWindow().setVisible(true);
            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null, 
                    "Error starting application: " + e.getMessage(),
                    "Application Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
