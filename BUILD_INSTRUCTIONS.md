# Build Configuration for PG Management System

## Prerequisites
1. **Java Development Kit (JDK) 11 or higher**
   - Download from Oracle or OpenJDK
   - Set JAVA_HOME environment variable

2. **MySQL Server**
   - Download and install MySQL 8.0 or higher
   - Create database using the provided SQL script

3. **MySQL Connector/J**
   - Download from: https://dev.mysql.com/downloads/connector/j/
   - Place the JAR file in the `lib/` folder

## Database Setup
1. Start MySQL server
2. Create database:
   ```sql
   mysql -u root -p < src/main/resources/database_setup.sql
   ```
3. Update database credentials in `DatabaseConfig.java` if needed

## Build Instructions

### Method 1: Using Command Line
```bash
# Navigate to project directory
cd "d:\PG MGMT System"

# Create build directory
mkdir build

# Compile Java files
javac -cp "lib/*" -d build src/main/java/com/pgmgmt/**/*.java

# Create JAR file
jar cvf PGManagementSystem.jar -C build .

# Run the application
java -cp "lib/*:PGManagementSystem.jar" com.pgmgmt.main.PGManagementApp
```

### Method 2: Using IDE (Recommended)
1. Import project into your IDE (IntelliJ IDEA, Eclipse, NetBeans)
2. Add MySQL Connector JAR to project classpath
3. Build and run the project

## Configuration
- Database settings: `src/main/java/com/pgmgmt/util/DatabaseConfig.java`
- Default admin credentials: username=`admin`, password=`admin123`

## Project Structure
```
src/main/java/com/pgmgmt/
├── main/           # Main application class
├── model/          # Entity classes
├── dao/            # Data access layer
├── service/        # Business logic (future)
├── view/           # UI components
├── controller/     # Controllers (future)
└── util/           # Utility classes
```

## Running the Application
1. Ensure MySQL server is running
2. Database is created and populated
3. MySQL Connector JAR is in classpath
4. Run main class: `com.pgmgmt.main.PGManagementApp`

## Troubleshooting
- **Database connection error**: Check MySQL server status and credentials
- **ClassNotFoundException**: Ensure MySQL Connector JAR is in classpath
- **Permission denied**: Run with appropriate user permissions
