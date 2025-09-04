package com.pgmgmt.view;

import com.pgmgmt.dao.TenantDAO;
import com.pgmgmt.dao.RoomDAO;
import com.pgmgmt.model.Tenant;
import com.pgmgmt.model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel for managing tenants
 */
public class TenantManagementPanel extends JPanel {
    
    private TenantDAO tenantDAO;
    private RoomDAO roomDAO;
    private JTable tenantTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, checkOutButton, refreshButton;
    
    public TenantManagementPanel() {
        this.tenantDAO = new TenantDAO();
        this.roomDAO = new RoomDAO();
        initializeComponents();
        setupLayout();
        loadTenants();
    }
    
    private void initializeComponents() {
        // Search components
        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        
        // Action buttons
        addButton = new JButton("Add Tenant");
        editButton = new JButton("Edit Tenant");
        deleteButton = new JButton("Delete Tenant");
        checkOutButton = new JButton("Check Out");
        refreshButton = new JButton("Refresh");
        
        // Table setup
        String[] columnNames = {"ID", "Name", "Contact", "Age", "Gender", "Room", "Check-in", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        tenantTable = new JTable(tableModel);
        tenantTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Setup event handlers
        searchButton.addActionListener(e -> searchTenants());
        addButton.addActionListener(e -> showAddTenantDialog());
        editButton.addActionListener(e -> showEditTenantDialog());
        deleteButton.addActionListener(e -> deleteTenant());
        checkOutButton.addActionListener(e -> checkOutTenant());
        refreshButton.addActionListener(e -> loadTenants());
        
        // Enable/disable buttons based on selection
        tenantTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = tenantTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
            checkOutButton.setEnabled(hasSelection);
        });
        
        // Initially disable buttons
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
        checkOutButton.setEnabled(false);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title
        JLabel titleLabel = new JLabel("Tenant Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Tenants"));
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(new JButton("Search") {{
            addActionListener(e -> searchTenants());
        }});
        searchPanel.add(new JButton("Show All") {{
            addActionListener(e -> {
                searchField.setText("");
                loadTenants();
            });
        }});
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(checkOutButton);
        buttonPanel.add(refreshButton);
        
        // Top panel combining search and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Table panel
        JScrollPane tableScrollPane = new JScrollPane(tenantTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Tenants List"));
        
        add(topPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
    }
    
    private void loadTenants() {
        try {
            List<Tenant> tenants = tenantDAO.getAllTenants();
            updateTableData(tenants);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading tenants: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchTenants() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            loadTenants();
            return;
        }
        
        try {
            List<Tenant> tenants = tenantDAO.searchTenants(searchTerm);
            updateTableData(tenants);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error searching tenants: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTableData(List<Tenant> tenants) {
        tableModel.setRowCount(0); // Clear existing data
        
        for (Tenant tenant : tenants) {
            Room room = roomDAO.getRoomById(tenant.getRoomId());
            String roomNumber = room != null ? room.getRoomNumber() : "N/A";
            
            Object[] rowData = {
                tenant.getTenantId(),
                tenant.getName(),
                tenant.getContact(),
                tenant.getAge(),
                tenant.getGender(),
                roomNumber,
                tenant.getCheckInDate(),
                tenant.getStatus()
            };
            tableModel.addRow(rowData);
        }
    }
    
    private void showAddTenantDialog() {
    TenantDialog dialog = new TenantDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add New Tenant", null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Tenant newTenant = dialog.getTenant();
            if (tenantDAO.addTenant(newTenant)) {
                // Update room status to occupied
                roomDAO.updateRoomStatus(newTenant.getRoomId(), Room.Status.OCCUPIED);
                loadTenants();
                JOptionPane.showMessageDialog(this, "Tenant added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add tenant!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showEditTenantDialog() {
        int selectedRow = tenantTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int tenantId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Tenant tenant = tenantDAO.getTenantById(tenantId);
        
        if (tenant != null) {
                TenantDialog dialog = new TenantDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Tenant", tenant);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Tenant updatedTenant = dialog.getTenant();
                if (tenantDAO.updateTenant(updatedTenant)) {
                    loadTenants();
                    JOptionPane.showMessageDialog(this, "Tenant updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update tenant!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void deleteTenant() {
        int selectedRow = tenantTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int tenantId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String tenantName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete tenant: " + tenantName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            Tenant tenant = tenantDAO.getTenantById(tenantId);
            if (tenant != null && tenantDAO.deleteTenant(tenantId)) {
                // Update room status to vacant
                roomDAO.updateRoomStatus(tenant.getRoomId(), Room.Status.VACANT);
                loadTenants();
                JOptionPane.showMessageDialog(this, "Tenant deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete tenant!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void checkOutTenant() {
        int selectedRow = tenantTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int tenantId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String tenantName = (String) tableModel.getValueAt(selectedRow, 1);
        
        int option = JOptionPane.showConfirmDialog(this,
            "Check out tenant: " + tenantName + "?",
            "Confirm Check Out",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            Tenant tenant = tenantDAO.getTenantById(tenantId);
            if (tenant != null && tenantDAO.checkOutTenant(tenantId, LocalDate.now())) {
                // Update room status to vacant
                roomDAO.updateRoomStatus(tenant.getRoomId(), Room.Status.VACANT);
                loadTenants();
                JOptionPane.showMessageDialog(this, "Tenant checked out successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to check out tenant!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
