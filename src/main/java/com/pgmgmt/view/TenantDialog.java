package com.pgmgmt.view;

import com.pgmgmt.dao.RoomDAO;
import com.pgmgmt.model.Tenant;
import com.pgmgmt.model.Room;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Dialog for adding/editing tenant information
 */
public class TenantDialog extends JDialog {
    
    private JTextField nameField, contactField, ageField, idProofNumberField, emergencyContactField, checkInField;
    private JComboBox<Tenant.Gender> genderCombo;
    private JComboBox<String> idProofCombo;
    private JComboBox<Room> roomCombo;
    private JButton saveButton, cancelButton;
    
    private Tenant tenant;
    private boolean confirmed = false;
    private RoomDAO roomDAO;
    
    public TenantDialog(Frame parent, String title, Tenant tenant) {
        super(parent, title, true);
        this.tenant = tenant;
        this.roomDAO = new RoomDAO();
        
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        
        if (tenant != null) {
            populateFields();
        }
        
        setupDialog();
    }
    
    private void initializeComponents() {
        nameField = new JTextField(20);
        contactField = new JTextField(15);
        ageField = new JTextField(5);
        idProofNumberField = new JTextField(20);
        emergencyContactField = new JTextField(15);
        checkInField = new JTextField(10);
        
        // Set default check-in date to today
        if (tenant == null) {
            checkInField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        }
        
        // Combo boxes
        genderCombo = new JComboBox<>(Tenant.Gender.values());
        idProofCombo = new JComboBox<>(new String[]{"AADHAR", "PAN", "PASSPORT", "DRIVING_LICENSE", "VOTER_ID"});
        
        // Room combo - only vacant rooms for new tenants
        roomCombo = new JComboBox<>();
        loadRooms();
        
        saveButton = new JButton("Save");
        cancelButton = new JButton("Cancel");
    }
    
    private void loadRooms() {
        roomCombo.removeAllItems();
        
        try {
            List<Room> rooms;
            if (tenant == null) {
                // For new tenant, show only vacant rooms
                rooms = roomDAO.getVacantRooms();
            } else {
                // For editing, show all rooms but include current room
                rooms = roomDAO.getAllRooms();
            }
            
            for (Room room : rooms) {
                roomCombo.addItem(room);
            }
            
            // Custom renderer to show room details
            roomCombo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                    super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    if (value instanceof Room) {
                        Room room = (Room) value;
                        setText(String.format("%s - %s (₹%.0f)", 
                               room.getRoomNumber(), room.getType(), room.getRentAmount()));
                    }
                    return this;
                }
            });
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading rooms: " + e.getMessage());
        }
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        int row = 0;
        
        // Name
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Name *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(nameField, gbc);
        
        // Contact
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Contact *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(contactField, gbc);
        
        // Age
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Age *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(ageField, gbc);
        
        // Gender
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Gender *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(genderCombo, gbc);
        
        // ID Proof Type
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("ID Proof Type *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(idProofCombo, gbc);
        
        // ID Proof Number
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("ID Proof Number *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(idProofNumberField, gbc);
        
        // Emergency Contact
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Emergency Contact:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(emergencyContactField, gbc);
        
        // Room
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Room *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(roomCombo, gbc);
        
        // Check-in Date
        gbc.gridx = 0; gbc.gridy = row;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(new JLabel("Check-in Date *:"), gbc);
        gbc.gridx = 1; gbc.gridy = row++;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(checkInField, gbc);
        
        // Note
        gbc.gridx = 0; gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel noteLabel = new JLabel("* Required fields | Date format: yyyy-mm-dd");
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
        nameField.setText(tenant.getName());
        contactField.setText(tenant.getContact());
        ageField.setText(String.valueOf(tenant.getAge()));
        genderCombo.setSelectedItem(tenant.getGender());
        idProofCombo.setSelectedItem(tenant.getIdProof());
        idProofNumberField.setText(tenant.getIdProofNumber());
        emergencyContactField.setText(tenant.getEmergencyContact());
        checkInField.setText(tenant.getCheckInDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        
        // Select current room
        for (int i = 0; i < roomCombo.getItemCount(); i++) {
            Room room = roomCombo.getItemAt(i);
            if (room.getRoomId() == tenant.getRoomId()) {
                roomCombo.setSelectedIndex(i);
                break;
            }
        }
    }
    
    private boolean validateAndSave() {
        // Validate required fields
        if (nameField.getText().trim().isEmpty()) {
            showError("Name is required!");
            nameField.requestFocus();
            return false;
        }
        
        if (contactField.getText().trim().isEmpty()) {
            showError("Contact is required!");
            contactField.requestFocus();
            return false;
        }
        
        if (ageField.getText().trim().isEmpty()) {
            showError("Age is required!");
            ageField.requestFocus();
            return false;
        }
        
        if (idProofNumberField.getText().trim().isEmpty()) {
            showError("ID Proof Number is required!");
            idProofNumberField.requestFocus();
            return false;
        }
        
        if (roomCombo.getSelectedItem() == null) {
            showError("Please select a room!");
            return false;
        }
        
        if (checkInField.getText().trim().isEmpty()) {
            showError("Check-in date is required!");
            checkInField.requestFocus();
            return false;
        }
        
        // Validate age
        int age;
        try {
            age = Integer.parseInt(ageField.getText().trim());
            if (age < 16 || age > 100) {
                showError("Age must be between 16 and 100!");
                ageField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid age!");
            ageField.requestFocus();
            return false;
        }
        
        // Validate date
        LocalDate checkInDate;
        try {
            checkInDate = LocalDate.parse(checkInField.getText().trim());
        } catch (DateTimeParseException e) {
            showError("Please enter a valid date in yyyy-mm-dd format!");
            checkInField.requestFocus();
            return false;
        }
        
        // Create or update tenant object
        if (tenant == null) {
            tenant = new Tenant();
        }
        
        tenant.setName(nameField.getText().trim());
        tenant.setContact(contactField.getText().trim());
        tenant.setAge(age);
        tenant.setGender((Tenant.Gender) genderCombo.getSelectedItem());
        tenant.setIdProof((String) idProofCombo.getSelectedItem());
        tenant.setIdProofNumber(idProofNumberField.getText().trim());
        tenant.setEmergencyContact(emergencyContactField.getText().trim());
        tenant.setCheckInDate(checkInDate);
        tenant.setRoomId(((Room) roomCombo.getSelectedItem()).getRoomId());
        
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
    
    public Tenant getTenant() {
        return tenant;
    }
}
