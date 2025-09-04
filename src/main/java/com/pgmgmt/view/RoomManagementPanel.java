package com.pgmgmt.view;

import com.pgmgmt.dao.RoomDAO;
import com.pgmgmt.model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.util.List;

/**
 * Panel for managing rooms
 */
public class RoomManagementPanel extends JPanel {
    
    private RoomDAO roomDAO;
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    private JButton addButton, editButton, deleteButton, refreshButton;
    private JComboBox<String> statusFilter;
    
    public RoomManagementPanel() {
        this.roomDAO = new RoomDAO();
        initializeComponents();
        setupLayout();
        loadRooms();
    }
    
    private void initializeComponents() {
        // Search and filter components
        searchField = new JTextField(15);
        statusFilter = new JComboBox<>(new String[]{"All", "VACANT", "OCCUPIED"});
        
        // Action buttons
        addButton = new JButton("Add Room");
        editButton = new JButton("Edit Room");
        deleteButton = new JButton("Delete Room");
        refreshButton = new JButton("Refresh");
        
        // Table setup
        String[] columnNames = {"ID", "Room Number", "Type", "Features", "Rent Amount", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        roomTable = new JTable(tableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        // Setup event handlers
        addButton.addActionListener(e -> showAddRoomDialog());
        editButton.addActionListener(e -> showEditRoomDialog());
        deleteButton.addActionListener(e -> deleteRoom());
        refreshButton.addActionListener(e -> loadRooms());
        statusFilter.addActionListener(e -> filterRooms());
        
        // Enable/disable buttons based on selection
        roomTable.getSelectionModel().addListSelectionListener(e -> {
            boolean hasSelection = roomTable.getSelectedRow() != -1;
            editButton.setEnabled(hasSelection);
            deleteButton.setEnabled(hasSelection);
        });
        
        // Initially disable buttons
        editButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title
        JLabel titleLabel = new JLabel("Room Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        add(titleLabel, BorderLayout.NORTH);
        
        // Filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter & Search"));
        filterPanel.add(new JLabel("Status:"));
        filterPanel.add(statusFilter);
        filterPanel.add(Box.createHorizontalStrut(20));
        filterPanel.add(new JLabel("Search:"));
        filterPanel.add(searchField);
        filterPanel.add(new JButton("Search") {{
            addActionListener(e -> searchRooms());
        }});
        filterPanel.add(new JButton("Clear") {{
            addActionListener(e -> {
                searchField.setText("");
                statusFilter.setSelectedIndex(0);
                loadRooms();
            });
        }});
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);
        
        // Top panel combining filter and buttons
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        // Table panel
        JScrollPane tableScrollPane = new JScrollPane(roomTable);
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Rooms List"));
        
        // Statistics panel
        JPanel statsPanel = createStatisticsPanel();
        
        add(topPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.CENTER);
        add(statsPanel, BorderLayout.SOUTH);
    }
    
    private JPanel createStatisticsPanel() {
        JPanel panel = new JPanel(new FlowLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Room Statistics"));
        
        try {
            int[] stats = roomDAO.getRoomOccupancyStats();
            int vacant = stats[0];
            int occupied = stats[1];
            int total = vacant + occupied;
            
            panel.add(new JLabel("Total Rooms: " + total));
            panel.add(new JLabel(" | "));
            panel.add(new JLabel("Vacant: " + vacant));
            panel.add(new JLabel(" | "));
            panel.add(new JLabel("Occupied: " + occupied));
            panel.add(new JLabel(" | "));
            
            double occupancyRate = total > 0 ? (occupied * 100.0 / total) : 0;
            panel.add(new JLabel(String.format("Occupancy Rate: %.1f%%", occupancyRate)));
            
        } catch (Exception e) {
            panel.add(new JLabel("Error loading statistics"));
        }
        
        return panel;
    }
    
    private void loadRooms() {
        try {
            List<Room> rooms = roomDAO.getAllRooms();
            updateTableData(rooms);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error loading rooms: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void filterRooms() {
        String selectedStatus = (String) statusFilter.getSelectedItem();
        
        try {
            List<Room> rooms;
            if ("VACANT".equals(selectedStatus)) {
                rooms = roomDAO.getVacantRooms();
            } else if ("OCCUPIED".equals(selectedStatus)) {
                rooms = roomDAO.getOccupiedRooms();
            } else {
                rooms = roomDAO.getAllRooms();
            }
            updateTableData(rooms);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error filtering rooms: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchRooms() {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            filterRooms();
            return;
        }
        
        try {
            List<Room> allRooms = roomDAO.getAllRooms();
            List<Room> filteredRooms = allRooms.stream()
                .filter(room -> room.getRoomNumber().toLowerCase().contains(searchTerm.toLowerCase()) ||
                              room.getFeatures().toLowerCase().contains(searchTerm.toLowerCase()))
                .toList();
            
            updateTableData(filteredRooms);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error searching rooms: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateTableData(List<Room> rooms) {
        tableModel.setRowCount(0); // Clear existing data
        
        for (Room room : rooms) {
            Object[] rowData = {
                room.getRoomId(),
                room.getRoomNumber(),
                room.getType(),
                room.getFeatures(),
                "₹" + room.getRentAmount(),
                room.getStatus()
            };
            tableModel.addRow(rowData);
        }
        
        // Update statistics panel
        remove(getComponent(getComponentCount() - 1)); // Remove old stats panel
        add(createStatisticsPanel(), BorderLayout.SOUTH);
        revalidate();
        repaint();
    }
    
    private void showAddRoomDialog() {
        RoomDialog dialog = new RoomDialog(SwingUtilities.getWindowAncestor(this), "Add New Room", null);
        dialog.setVisible(true);
        
        if (dialog.isConfirmed()) {
            Room newRoom = dialog.getRoom();
            if (roomDAO.addRoom(newRoom)) {
                loadRooms();
                JOptionPane.showMessageDialog(this, "Room added successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add room!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void showEditRoomDialog() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int roomId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Room room = roomDAO.getRoomById(roomId);
        
        if (room != null) {
            RoomDialog dialog = new RoomDialog(SwingUtilities.getWindowAncestor(this), "Edit Room", room);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                Room updatedRoom = dialog.getRoom();
                if (roomDAO.updateRoom(updatedRoom)) {
                    loadRooms();
                    JOptionPane.showMessageDialog(this, "Room updated successfully!");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update room!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
    
    private void deleteRoom() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) return;
        
        int roomId = (Integer) tableModel.getValueAt(selectedRow, 0);
        String roomNumber = (String) tableModel.getValueAt(selectedRow, 1);
        String status = (String) tableModel.getValueAt(selectedRow, 5);
        
        // Check if room is occupied
        if ("OCCUPIED".equals(status)) {
            JOptionPane.showMessageDialog(this, 
                "Cannot delete occupied room! Please check out the tenant first.", 
                "Cannot Delete", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int option = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete room: " + roomNumber + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            if (roomDAO.deleteRoom(roomId)) {
                loadRooms();
                JOptionPane.showMessageDialog(this, "Room deleted successfully!");
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete room!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
