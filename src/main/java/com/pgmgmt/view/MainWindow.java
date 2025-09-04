package com.pgmgmt.view;

import com.pgmgmt.model.Admin;
import com.pgmgmt.util.DatabaseConfig;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Main application window with navigation menu
 */
public class MainWindow extends JFrame {
    
    private Admin currentAdmin;
    private JPanel contentPanel;
    private CardLayout cardLayout;
    
    // Menu items
    private JMenuItem tenantManagementItem;
    private JMenuItem roomManagementItem;
    private JMenuItem paymentManagementItem;
    private JMenuItem expenseManagementItem;
    private JMenuItem noticeManagementItem;
    private JMenuItem reportsItem;
    
    public MainWindow(Admin admin) {
        this.currentAdmin = admin;
        this.cardLayout = new CardLayout();
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        setupWindow();
        showDashboard();
    }
    
    private void initializeComponents() {
        contentPanel = new JPanel(cardLayout);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        // Create menu bar
        JMenuBar menuBar = new JMenuBar();
        
        // File Menu
        JMenu fileMenu = new JMenu("File");
        JMenuItem logoutItem = new JMenuItem("Logout");
        JMenuItem exitItem = new JMenuItem("Exit");
        fileMenu.add(logoutItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);
        
        // Management Menu
        JMenu managementMenu = new JMenu("Management");
        tenantManagementItem = new JMenuItem("Tenant Management");
        roomManagementItem = new JMenuItem("Room Management");
        paymentManagementItem = new JMenuItem("Payment Management");
        expenseManagementItem = new JMenuItem("Expense Management");
        noticeManagementItem = new JMenuItem("Notice Management");
        
        managementMenu.add(tenantManagementItem);
        managementMenu.add(roomManagementItem);
        managementMenu.add(paymentManagementItem);
        managementMenu.add(expenseManagementItem);
        managementMenu.add(noticeManagementItem);
        
        // Reports Menu
        JMenu reportsMenu = new JMenu("Reports");
        reportsItem = new JMenuItem("View Reports");
        reportsMenu.add(reportsItem);
        
        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(managementMenu);
        menuBar.add(reportsMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
        
        // Add content panel
        add(contentPanel, BorderLayout.CENTER);
        
        // Status bar
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(BorderFactory.createEtchedBorder());
        statusBar.add(new JLabel("Logged in as: " + currentAdmin.getFullName()), BorderLayout.WEST);
        statusBar.add(new JLabel("PG Management System v1.0"), BorderLayout.EAST);
        add(statusBar, BorderLayout.SOUTH);
        
        // Setup event handlers for menu items
        logoutItem.addActionListener(e -> logout());
        exitItem.addActionListener(e -> exitApplication());
        aboutItem.addActionListener(e -> showAbout());
        
        tenantManagementItem.addActionListener(e -> showTenantManagement());
        roomManagementItem.addActionListener(e -> showRoomManagement());
        paymentManagementItem.addActionListener(e -> showPaymentManagement());
        expenseManagementItem.addActionListener(e -> showExpenseManagement());
        noticeManagementItem.addActionListener(e -> showNoticeManagement());
        reportsItem.addActionListener(e -> showReports());
    }
    
    private void setupEventHandlers() {
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitApplication();
            }
        });
    }
    
    private void setupWindow() {
        setTitle("PG Management System - Main Dashboard");
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }
    
    private void showDashboard() {
        DashboardPanel dashboard = new DashboardPanel();
        contentPanel.add(dashboard, "DASHBOARD");
        cardLayout.show(contentPanel, "DASHBOARD");
    }
    
    private void showTenantManagement() {
        TenantManagementPanel tenantPanel = new TenantManagementPanel();
        contentPanel.add(tenantPanel, "TENANT_MANAGEMENT");
        cardLayout.show(contentPanel, "TENANT_MANAGEMENT");
    }
    
    private void showRoomManagement() {
        RoomManagementPanel roomPanel = new RoomManagementPanel();
        contentPanel.add(roomPanel, "ROOM_MANAGEMENT");
        cardLayout.show(contentPanel, "ROOM_MANAGEMENT");
    }
    
    private void showPaymentManagement() {
        JPanel paymentPanel = new JPanel();
        paymentPanel.add(new JLabel("Payment Management - Coming Soon"));
        contentPanel.add(paymentPanel, "PAYMENT_MANAGEMENT");
        cardLayout.show(contentPanel, "PAYMENT_MANAGEMENT");
    }
    
    private void showExpenseManagement() {
        JPanel expensePanel = new JPanel();
        expensePanel.add(new JLabel("Expense Management - Coming Soon"));
        contentPanel.add(expensePanel, "EXPENSE_MANAGEMENT");
        cardLayout.show(contentPanel, "EXPENSE_MANAGEMENT");
    }
    
    private void showNoticeManagement() {
        JPanel noticePanel = new JPanel();
        noticePanel.add(new JLabel("Notice Management - Coming Soon"));
        contentPanel.add(noticePanel, "NOTICE_MANAGEMENT");
        cardLayout.show(contentPanel, "NOTICE_MANAGEMENT");
    }
    
    private void showReports() {
        JPanel reportsPanel = new JPanel();
        reportsPanel.add(new JLabel("Reports - Coming Soon"));
        contentPanel.add(reportsPanel, "REPORTS");
        cardLayout.show(contentPanel, "REPORTS");
    }
    
    private void logout() {
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to logout?",
            "Logout Confirmation",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            this.dispose();
            new LoginWindow().setVisible(true);
        }
    }
    
    private void exitApplication() {
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to exit the application?",
            "Exit Confirmation",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            DatabaseConfig.closeConnection();
            System.exit(0);
        }
    }
    
    private void showAbout() {
        JOptionPane.showMessageDialog(this,
            "PG Management System v1.0\n\n" +
            "A comprehensive solution for managing\n" +
            "Paying Guest accommodations.\n\n" +
            "Features:\n" +
            "• Tenant Management\n" +
            "• Room Management\n" +
            "• Payment Tracking\n" +
            "• Expense Management\n" +
            "• Notice Board\n" +
            "• Reports & Analytics\n\n" +
            "Built with Java Swing & MySQL",
            "About PG Management System",
            JOptionPane.INFORMATION_MESSAGE);
    }
}
