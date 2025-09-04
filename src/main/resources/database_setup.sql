-- PG Management System Database Setup
-- Run this script in MySQL to create the database and tables

CREATE DATABASE IF NOT EXISTS pg_management_system;
USE pg_management_system;

-- Table: ROOM
CREATE TABLE room (
    room_id INT AUTO_INCREMENT PRIMARY KEY,
    room_number VARCHAR(10) NOT NULL UNIQUE,
    type ENUM('SINGLE', 'SHARED') NOT NULL,
    features VARCHAR(255), -- AC/Non-AC, Attached Bathroom, etc.
    rent_amount DECIMAL(10,2) NOT NULL,
    status ENUM('VACANT', 'OCCUPIED') DEFAULT 'VACANT',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: TENANT
CREATE TABLE tenant (
    tenant_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    contact VARCHAR(15) NOT NULL,
    age INT NOT NULL,
    gender ENUM('MALE', 'FEMALE', 'OTHER') NOT NULL,
    id_proof VARCHAR(50) NOT NULL, -- Aadhar, PAN, etc.
    id_proof_number VARCHAR(50) NOT NULL,
    emergency_contact VARCHAR(15),
    check_in_date DATE NOT NULL,
    check_out_date DATE NULL,
    room_id INT,
    status ENUM('ACTIVE', 'INACTIVE') DEFAULT 'ACTIVE',
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (room_id) REFERENCES room(room_id)
);

-- Table: PAYMENT
CREATE TABLE payment (
    payment_id INT AUTO_INCREMENT PRIMARY KEY,
    tenant_id INT NOT NULL,
    month_year VARCHAR(7) NOT NULL, -- Format: YYYY-MM
    amount DECIMAL(10,2) NOT NULL,
    payment_date DATE,
    status ENUM('PAID', 'UNPAID', 'PARTIAL') DEFAULT 'UNPAID',
    payment_method ENUM('CASH', 'CARD', 'UPI', 'BANK_TRANSFER') DEFAULT 'CASH',
    remarks TEXT,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (tenant_id) REFERENCES tenant(tenant_id),
    UNIQUE KEY unique_tenant_month (tenant_id, month_year)
);

-- Table: EXPENSE
CREATE TABLE expense (
    expense_id INT AUTO_INCREMENT PRIMARY KEY,
    type ENUM('ELECTRICITY', 'WATER', 'INTERNET', 'MAINTENANCE', 'OTHER') NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    expense_date DATE NOT NULL,
    description TEXT,
    assigned_to_tenant INT NULL, -- NULL means common expense
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (assigned_to_tenant) REFERENCES tenant(tenant_id)
);

-- Table: NOTICE
CREATE TABLE notice (
    notice_id INT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    date_posted DATE NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: ADMIN (for authentication)
CREATE TABLE admin (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL, -- Store hashed password
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insert default admin user (password: admin123 - change this!)
INSERT INTO admin (username, password, full_name, email) 
VALUES ('admin', 'admin123', 'System Administrator', 'admin@pg.com');

-- Sample data for testing
INSERT INTO room (room_number, type, features, rent_amount, status) VALUES
('101', 'SINGLE', 'AC, Attached Bathroom', 8000.00, 'VACANT'),
('102', 'SHARED', 'Non-AC, Common Bathroom', 5000.00, 'VACANT'),
('103', 'SINGLE', 'AC, Attached Bathroom, Balcony', 9000.00, 'VACANT'),
('104', 'SHARED', 'AC, Attached Bathroom', 6000.00, 'VACANT'),
('201', 'SINGLE', 'Non-AC, Attached Bathroom', 7000.00, 'VACANT');

-- Sample tenant data
INSERT INTO tenant (name, contact, age, gender, id_proof, id_proof_number, emergency_contact, check_in_date, room_id, status) VALUES
('Rahul Sharma', '9876543210', 25, 'MALE', 'AADHAR', '1234-5678-9012', '9876543211', '2024-01-15', 1, 'ACTIVE'),
('Priya Singh', '9876543220', 23, 'FEMALE', 'PAN', 'ABCDE1234F', '9876543221', '2024-02-01', 2, 'ACTIVE');

-- Update room status for occupied rooms
UPDATE room SET status = 'OCCUPIED' WHERE room_id IN (1, 2);

-- Sample payment records
INSERT INTO payment (tenant_id, month_year, amount, payment_date, status, payment_method) VALUES
(1, '2024-01', 8000.00, '2024-01-15', 'PAID', 'UPI'),
(1, '2024-02', 8000.00, '2024-02-15', 'PAID', 'CASH'),
(2, '2024-02', 5000.00, '2024-02-01', 'PAID', 'BANK_TRANSFER'),
(1, '2024-03', 8000.00, NULL, 'UNPAID', 'CASH'),
(2, '2024-03', 5000.00, NULL, 'UNPAID', 'CASH');

-- Sample expenses
INSERT INTO expense (type, amount, expense_date, description) VALUES
('ELECTRICITY', 2500.00, '2024-02-28', 'Monthly electricity bill'),
('WATER', 800.00, '2024-02-28', 'Monthly water bill'),
('INTERNET', 1200.00, '2024-02-28', 'Broadband connection'),
('MAINTENANCE', 1500.00, '2024-02-15', 'Plumbing repair in common area');

-- Sample notices
INSERT INTO notice (title, content, date_posted, is_active) VALUES
('Water Supply Timing', 'Water supply will be available from 6:00 AM to 9:00 AM and 7:00 PM to 10:00 PM daily.', '2024-03-01', TRUE),
('Rent Due Reminder', 'Monthly rent is due by 5th of every month. Late payment charges apply after 10th.', '2024-03-01', TRUE),
('Maintenance Notice', 'Building maintenance work will be conducted on Sunday between 10 AM to 2 PM.', '2024-03-15', TRUE);
