# PG Management System

A desktop application built with Java Swing and MySQL to manage Paying Guest (PG) accommodations.

## Features
- Tenant Management (Add, Edit, Delete, View)
- Room Management (Room allocation, vacancy tracking)
- Rent & Payment Tracking
- Expense/Bill Management
- Notice Board
- Search and Reporting
- Admin Authentication

## Tech Stack
- **Frontend**: Java Swing
- **Backend**: Core Java (MVC Architecture)
- **Database**: MySQL
- **Connectivity**: JDBC

## Project Structure
```
src/
├── main/
│   ├── java/
│   │   ├── com/pgmgmt/
│   │   │   ├── main/           # Main application entry point
│   │   │   ├── model/          # Data models/entities
│   │   │   ├── dao/            # Data Access Objects
│   │   │   ├── service/        # Business logic layer
│   │   │   ├── view/           # UI components (Swing)
│   │   │   ├── controller/     # Controllers
│   │   │   └── util/           # Utility classes
│   └── resources/              # Configuration files, SQL scripts
└── lib/                        # External JAR files (MySQL connector)
```

## Setup Instructions
1. Install MySQL and create the database using the provided SQL script
2. Download MySQL Connector/J and add to lib/ folder
3. Update database configuration in DatabaseConfig.java
4. Compile and run the application

## Database Setup
Run the SQL script located in `src/main/resources/database_setup.sql` to create the required tables.
