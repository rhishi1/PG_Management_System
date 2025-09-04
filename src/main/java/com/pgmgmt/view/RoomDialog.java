package com.pgmgmt.view;

import com.pgmgmt.dao.RoomDAO;
import com.pgmgmt.model.Room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;

/**
 * Dialog for adding/editing room information
 */
public class RoomDialog extends JDialog {
    
    private JTextField roomNumberField, featuresField, rentAmountField;
    private JComboBox<Room.Type> typeCombo;
    private JComboBox<Room.Status> statusCombo;
    private JButton saveButton, cancelButton;
    
    private Room room;
    private boolean confirmed = false;
    private RoomDAO roomDAO;
    
    public RoomDialog(Window parent, String title, Room room) {
        super(parent, title, ModalityType.APPLICATION_MODAL);
        this.room = room;
        this.roomDAO = new RoomDAO();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        if (room != null) {
            populateFields();
        }
        
        setupDialog();
    }
    
    private void initializeComponents() {
        roomNumberField = new JTextField(15);
        featuresField = new JTextField(30);
        rentAmountField = new JTextField(10);
        
        // Combo boxes
        typeCombo = new JComboBox<>(Room.Type.values());
        statusCombo = new JComboBox<>(Room.Status.values());
        
        // For new rooms, default to VACANT
        if (room == null) {
            statusCombo.setSelectedItem(Room.Status.VACANT);
        }
        
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Room Number
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Room Number *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(roomNumberField, gbc);
        
        // Type
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Type *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(typeCombo, gbc);
        
        // Features
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Features:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(featuresField, gbc);
        
        // Rent Amount
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Rent Amount *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(rentAmountField, gbc);
        
        // Status
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Status *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(statusCombo, gbc);
        
        // Note
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel noteLabel = new JLabel("* Required fields | Features example: AC, Attached Bathroom, Balcony");
        noteLabel.setFont(noteLabel.getFont().deriveFont(Font.ITALIC, 11f));
        noteLabel.setForeground(Color.GRAY);
        formPanel.add(noteLabel, gbc);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (validateAndSave()) {
                    confirmed = true;
                    dispose();
                }
            }
        });
        
        cancelButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        
        // Enter key on save button
        getRootPane().setDefaultButton(saveButton);
    }
    
    private void populateFields() {
        roomNumberField.setText(room.getRoomNumber());
        typeCombo.setSelectedItem(room.getType());
        featuresField.setText(room.getFeatures());
        rentAmountField.setText(room.getRentAmount().toString());
        statusCombo.setSelectedItem(room.getStatus());
    }
    
    private boolean validateAndSave() {
        // Validate required fields
        if (roomNumberField.getText().trim().isEmpty()) {
            showError("Room number is required!");
            roomNumberField.requestFocus();
            return false;
        }
        
        if (rentAmountField.getText().trim().isEmpty()) {
            showError("Rent amount is required!");
            rentAmountField.requestFocus();
            return false;
        }
        
        // Validate room number uniqueness
        String roomNumber = roomNumberField.getText().trim();
        int excludeRoomId = room != null ? room.getRoomId() : 0;
        if (roomDAO.roomNumberExists(roomNumber, excludeRoomId)) {
            showError("Room number already exists! Please choose a different number.");
            roomNumberField.requestFocus();
            return false;
        }
        
        // Validate rent amount
        BigDecimal rentAmount;
        try {
            rentAmount = new BigDecimal(rentAmountField.getText().trim());
            if (rentAmount.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Rent amount must be greater than zero!");
                rentAmountField.requestFocus();
                return false;
            }
            if (rentAmount.compareTo(new BigDecimal("100000")) > 0) {
                showError("Rent amount seems too high! Please check.");
                rentAmountField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid rent amount!");
            rentAmountField.requestFocus();
            return false;
        }
        
        // Create or update room object
        if (room == null) {
            room = new Room();
        }
        
        room.setRoomNumber(roomNumber);
        room.setType((Room.Type) typeCombo.getSelectedItem());
        room.setFeatures(featuresField.getText().trim());
        room.setRentAmount(rentAmount);
        room.setStatus((Room.Status) statusCombo.getSelectedItem());
        
        return true;
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
    
    private void setupDialog() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }
    
    // Getters
    public boolean isConfirmed() {
        return confirmed;
    }
    
    public Room getRoom() {
        return room;
    }
}
