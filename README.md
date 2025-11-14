# Personal Password Manager

A secure personal password manager built with Java, JDBC, and MySQL. This application allows you to store, retrieve, update, and delete passwords with encryption.

## Features

- ✅ Add new password entries
- ✅ View all stored passwords
- ✅ Search passwords by website
- ✅ Update existing passwords
- ✅ Delete passwords
- ✅ AES encryption for password storage
- ✅ Secure database storage using MySQL

## Prerequisites

- Java 11 or higher
- Maven 3.6 or higher
- MySQL 8.0 or higher
- MySQL JDBC Driver (included in dependencies)

## Setup Instructions

### 1. Database Setup

1. Start your MySQL server:
   ```bash
   mysql -u root -p
   ```

2. Run the database schema script:
   ```bash
   mysql -u root -p < database/schema.sql
   ```

   Or manually execute the SQL in `database/schema.sql`:
   ```sql
   CREATE DATABASE IF NOT EXISTS password_manager;
   USE password_manager;
   -- ... rest of the schema
   ```

### 2. Configure Database Connection

Edit `src/main/java/com/passwordmanager/DatabaseConnection.java` and update the following constants:

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/password_manager";
private static final String DB_USER = "root";  // Change to your MySQL username
private static final String DB_PASSWORD = "root";  // Change to your MySQL password
```

### 3. Configure Encryption Key (Important!)

**⚠️ SECURITY WARNING**: The default encryption key in `PasswordEncryption.java` is for demonstration only. 

For production use, you should:
- Change the `MASTER_KEY` constant in `PasswordEncryption.java`
- Use a strong, randomly generated key
- Consider storing the key in an environment variable or secure key file
- Never commit your encryption key to version control

### 4. Build the Project

```bash
mvn clean compile
```

### 5. Run the Application

```bash
mvn exec:java
```

Or compile and run manually:
```bash
mvn clean package
java -cp target/password-manager-jdbc-1.0-SNAPSHOT.jar:target/dependency/* com.passwordmanager.PasswordManager
```

## Usage

Once the application starts, you'll see a menu with the following options:

1. **Add Password** - Store a new password entry
2. **View All Passwords** - Display all stored passwords (without showing actual passwords)
3. **Search Passwords** - Find passwords by website name
4. **Update Password** - Modify an existing password entry
5. **Delete Password** - Remove a password entry
6. **View Password Details** - View full details including decrypted password
7. **Exit** - Close the application

## Project Structure

```
PasswordManagerUsingJDBC/
├── pom.xml                                    # Maven configuration
├── README.md                                  # This file
├── database/
│   └── schema.sql                             # Database schema
└── src/main/java/com/passwordmanager/
    ├── DatabaseConnection.java                # JDBC connection utility
    ├── PasswordEntry.java                     # Password model class
    ├── PasswordDAO.java                       # Data access object
    ├── PasswordEncryption.java                # Encryption utilities
    └── PasswordManager.java                  # Main application class
```

## Security Considerations

1. **Encryption Key**: Change the default encryption key before using in production
2. **Database Security**: 
   - Use strong MySQL passwords
   - Restrict database access to localhost only
   - Consider using SSL for database connections
3. **Password Storage**: Passwords are encrypted using AES before storing in the database
4. **Access Control**: This is a personal password manager. For multi-user scenarios, implement user authentication

## Database Schema

The application uses a single table `passwords` with the following structure:

- `id` - Primary key (auto-increment)
- `website` - Website/service name
- `username` - Username or email
- `encrypted_password` - Encrypted password (AES)
- `notes` - Optional notes
- `created_at` - Timestamp of creation
- `updated_at` - Timestamp of last update

## Troubleshooting

### Connection Issues

If you encounter connection errors:
1. Verify MySQL is running: `mysql -u root -p`
2. Check database credentials in `DatabaseConnection.java`
3. Ensure the `password_manager` database exists
4. Verify MySQL user has proper permissions

### Build Issues

If Maven build fails:
1. Check Java version: `java -version` (should be 11+)
2. Check Maven version: `mvn -version`
3. Try cleaning and rebuilding: `mvn clean install`

## Future Enhancements

Potential improvements:
- User authentication system
- Password strength checker
- Password generator
- Export/import functionality
- GUI interface
- Master password protection
- Two-factor authentication
- Password expiration reminders

## License

This project is for educational and personal use.

## Author

Created as a personal password manager using JDBC and MySQL.

