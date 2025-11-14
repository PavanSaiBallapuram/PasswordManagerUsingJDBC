# Quick Start Guide

## Prerequisites Check

Make sure you have:
- ✅ Java 11 or higher (`java -version`)
- ✅ Maven installed (`mvn -version`)
- ✅ MySQL server running (`mysql --version`)

## Step-by-Step Setup

### 1. Create the Database

Run the SQL script to create the database and table:

```bash
mysql -u root -p < database/schema.sql
```

Or manually in MySQL:
```bash
mysql -u root -p
```
Then execute:
```sql
CREATE DATABASE IF NOT EXISTS password_manager;
USE password_manager;
CREATE TABLE IF NOT EXISTS passwords (
    id INT AUTO_INCREMENT PRIMARY KEY,
    website VARCHAR(255) NOT NULL,
    username VARCHAR(255) NOT NULL,
    encrypted_password TEXT NOT NULL,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_website (website),
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

### 2. Configure Database Connection

Edit `src/main/java/com/passwordmanager/DatabaseConnection.java` and update:
- `DB_USER` - Your MySQL username (default: "root")
- `DB_PASSWORD` - Your MySQL password (default: "root")
- `DB_URL` - Only change if MySQL is not on localhost:3306

### 3. Build the Project

```bash
mvn clean compile
```

This will download dependencies and compile the code.

### 4. Run the Application

**Option 1: Using Maven (Recommended)**
```bash
mvn exec:java
```

**Option 2: Build JAR and run**
```bash
mvn clean package
java -cp target/password-manager-jdbc-1.0-SNAPSHOT.jar:target/dependency/* com.passwordmanager.PasswordManager
```

## Troubleshooting

### Connection Errors
- Verify MySQL is running: `mysql -u root -p`
- Check credentials in `DatabaseConnection.java`
- Ensure database exists: `SHOW DATABASES;`

### Build Errors
- Check Java version: `java -version` (needs 11+)
- Check Maven: `mvn -version`
- Try: `mvn clean install -U`

### Missing Dependencies
- Run: `mvn dependency:resolve`

