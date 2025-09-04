package com.pgmgmt.view;

import com.pgmgmt.dao.TenantDAO;
import com.pgmgmt.dao.RoomDAO;
import com.pgmgmt.dao.PaymentDAO;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Dashboard panel showing overview statistics and quick actions
 */
public class DashboardPanel extends JPanel {
    
    private TenantDAO tenantDAO;
    private RoomDAO roomDAO;
    private PaymentDAO paymentDAO;
    
    public DashboardPanel() {
        this.tenantDAO = new TenantDAO();
        this.roomDAO = new RoomDAO();
        this.paymentDAO = new PaymentDAO();
        
        initializeComponents();
    }
    
    private void initializeComponents() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Title
        JLabel titleLabel = new JLabel("Dashboard");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);
        
        // Main content
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        // Statistics panel
        JPanel statsPanel = createStatisticsPanel();
        mainPanel.add(statsPanel, BorderLayout.CENTER);
        
        // Quick actions panel
        JPanel actionsPanel = createQuickActionsPanel();
        mainPanel.add(actionsPanel, BorderLayout.SOUTH);
        
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 3, 15, 15));
        panel.setBorder(BorderFactory.createTitledBorder("Overview Statistics"));
        
        try {
            // Room statistics
            int[] roomStats = roomDAO.getRoomOccupancyStats();
            int totalRooms = roomStats[0] + roomStats[1];
            int occupiedRooms = roomStats[1];
            int vacantRooms = roomStats[0];
            
            // Tenant statistics
            int activeTenants = tenantDAO.getActiveTenants().size();
            int totalTenants = tenantDAO.getAllTenants().size();
            
            // Payment statistics (placeholder for now)
            int pendingPayments = 0; // Will be implemented when PaymentDAO is ready
            
            // Create stat cards
            panel.add(createStatCard("Total Rooms", String.valueOf(totalRooms), Color.BLUE));
            panel.add(createStatCard("Occupied Rooms", String.valueOf(occupiedRooms), Color.GREEN));
            panel.add(createStatCard("Vacant Rooms", String.valueOf(vacantRooms), Color.ORANGE));
            panel.add(createStatCard("Active Tenants", String.valueOf(activeTenants), Color.MAGENTA));
            panel.add(createStatCard("Total Tenants", String.valueOf(totalTenants), Color.CYAN));
            panel.add(createStatCard("Pending Payments", String.valueOf(pendingPayments), Color.RED));
            
        } catch (Exception e) {
            panel.add(new JLabel("Error loading statistics: " + e.getMessage()));
            e.printStackTrace();
        }
        
        return panel;
    }
    
    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(color);
        valueLabel.setHorizontalAlignment(JLabel.CENTER);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        
        return card;
    }
    
    private JPanel createQuickActionsPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        
        JButton addTenantBtn = new JButton("Add New Tenant");
        JButton addRoomBtn = new JButton("Add New Room");
        JButton viewTenantsBtn = new JButton("View All Tenants");
        JButton viewRoomsBtn = new JButton("View All Rooms");
        JButton refreshBtn = new JButton("Refresh Dashboard");
        
        // Style buttons
        Dimension buttonSize = new Dimension(150, 40);
        addTenantBtn.setPreferredSize(buttonSize);
        addRoomBtn.setPreferredSize(buttonSize);
        viewTenantsBtn.setPreferredSize(buttonSize);
        viewRoomsBtn.setPreferredSize(buttonSize);
        refreshBtn.setPreferredSize(buttonSize);
        
        // Add action listeners
        addTenantBtn.addActionListener(e -> {
            // Open add tenant dialog
            JOptionPane.showMessageDialog(this, "Add Tenant functionality will be implemented in Tenant Management");
        });
        
        addRoomBtn.addActionListener(e -> {
            // Open add room dialog
            JOptionPane.showMessageDialog(this, "Add Room functionality will be implemented in Room Management");
        });
        
        viewTenantsBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Use Tenant Management menu to view all tenants");
        });
        
        viewRoomsBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(this, "Use Room Management menu to view all rooms");
        });
        
        refreshBtn.addActionListener(e -> {
            // Refresh dashboard
            removeAll();
            initializeComponents();
            revalidate();
            repaint();
            JOptionPane.showMessageDialog(this, "Dashboard refreshed successfully!");
        });
        
        panel.add(addTenantBtn);
        panel.add(addRoomBtn);
        panel.add(viewTenantsBtn);
        panel.add(viewRoomsBtn);
        panel.add(refreshBtn);
        
        return panel;
    }
}
