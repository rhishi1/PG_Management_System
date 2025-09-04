-- Quick Database Setup Script
-- Run this in MySQL Workbench or command line to set up the database

-- Create database if it doesn't exist
CREATE DATABASE IF NOT EXISTS pg_management_system;

-- Use the database
USE pg_management_system;

-- Check if tables exist, if not run the full setup
SHOW TABLES;

-- If no tables exist, you need to run the full database_setup.sql script
-- You can do this by running: SOURCE /path/to/database_setup.sql

-- Quick test query to check if admin table exists and has data
SELECT COUNT(*) as admin_count FROM admin;

-- If admin table is empty, insert default admin
INSERT IGNORE INTO admin (username, password, full_name, email) 
VALUES ('admin', 'admin123', 'System Administrator', 'admin@pg.com');
