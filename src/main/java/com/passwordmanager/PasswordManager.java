package com.passwordmanager;

import java.util.List;
import java.util.Scanner;

/**
 * Main application class for Password Manager
 */
public class PasswordManager {
    private static Scanner scanner = new Scanner(System.in);
    private static PasswordDAO passwordDAO = new PasswordDAO();
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   Personal Password Manager");
        System.out.println("========================================");
        System.out.println();
        
        // Test database connection
        if (!DatabaseConnection.testConnection()) {
            System.err.println("Failed to connect to database. Please check your database configuration.");
            System.err.println("Make sure MySQL is running and the database is created.");
            return;
        }
        
        boolean running = true;
        
        while (running) {
            printMenu();
            int choice = getIntInput("Enter your choice: ");
            
            switch (choice) {
                case 1:
                    addPassword();
                    break;
                case 2:
                    viewAllPasswords();
                    break;
                case 3:
                    searchPasswords();
                    break;
                case 4:
                    updatePassword();
                    break;
                case 5:
                    deletePassword();
                    break;
                case 6:
                    viewPassword();
                    break;
                case 7:
                    running = false;
                    System.out.println("Thank you for using Password Manager!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            
            if (running) {
                System.out.println("\nPress Enter to continue...");
                scanner.nextLine();
            }
        }
        
        DatabaseConnection.closeConnection();
        scanner.close();
    }
    
    private static void printMenu() {
        System.out.println("\n========== MENU ==========");
        System.out.println("1. Add Password");
        System.out.println("2. View All Passwords");
        System.out.println("3. Search Passwords");
        System.out.println("4. Update Password");
        System.out.println("5. Delete Password");
        System.out.println("6. View Password Details");
        System.out.println("7. Exit");
        System.out.println("==========================");
    }
    
    private static void addPassword() {
        System.out.println("\n--- Add New Password ---");
        
        String website = getStringInput("Website: ");
        String username = getStringInput("Username/Email: ");
        String password = getStringInput("Password: ");
        String notes = getStringInput("Notes (optional): ");
        
        // Encrypt the password
        String encryptedPassword = PasswordEncryption.encrypt(password);
        
        PasswordEntry entry = new PasswordEntry(website, username, encryptedPassword, notes);
        
        if (passwordDAO.addPassword(entry)) {
            System.out.println("✓ Password added successfully!");
        } else {
            System.out.println("✗ Failed to add password.");
        }
    }
    
    private static void viewAllPasswords() {
        System.out.println("\n--- All Passwords ---");
        
        List<PasswordEntry> entries = passwordDAO.getAllPasswords();
        
        if (entries.isEmpty()) {
            System.out.println("No passwords found.");
            return;
        }
        
        System.out.printf("%-5s %-25s %-25s %-30s%n", "ID", "Website", "Username", "Notes");
        System.out.println("--------------------------------------------------------------------------------");
        
        for (PasswordEntry entry : entries) {
            String notes = entry.getNotes() != null ? 
                (entry.getNotes().length() > 30 ? entry.getNotes().substring(0, 27) + "..." : entry.getNotes()) 
                : "";
            System.out.printf("%-5d %-25s %-25s %-30s%n", 
                entry.getId(), 
                entry.getWebsite(), 
                entry.getUsername(), 
                notes);
        }
    }
    
    private static void searchPasswords() {
        System.out.println("\n--- Search Passwords ---");
        
        String searchTerm = getStringInput("Enter website name to search: ");
        List<PasswordEntry> entries = passwordDAO.searchByWebsite(searchTerm);
        
        if (entries.isEmpty()) {
            System.out.println("No passwords found matching: " + searchTerm);
            return;
        }
        
        System.out.println("\nSearch Results:");
        System.out.printf("%-5s %-25s %-25s%n", "ID", "Website", "Username");
        System.out.println("------------------------------------------------------------");
        
        for (PasswordEntry entry : entries) {
            System.out.printf("%-5d %-25s %-25s%n", 
                entry.getId(), 
                entry.getWebsite(), 
                entry.getUsername());
        }
    }
    
    private static void viewPassword() {
        System.out.println("\n--- View Password Details ---");
        
        int id = getIntInput("Enter password ID: ");
        PasswordEntry entry = passwordDAO.getPasswordById(id);
        
        if (entry == null) {
            System.out.println("Password not found with ID: " + id);
            return;
        }
        
        // Decrypt the password
        String decryptedPassword = PasswordEncryption.decrypt(entry.getEncryptedPassword());
        
        System.out.println("\n--- Password Details ---");
        System.out.println("ID: " + entry.getId());
        System.out.println("Website: " + entry.getWebsite());
        System.out.println("Username: " + entry.getUsername());
        System.out.println("Password: " + decryptedPassword);
        System.out.println("Notes: " + (entry.getNotes() != null ? entry.getNotes() : "N/A"));
        System.out.println("Created: " + entry.getCreatedAt());
        System.out.println("Updated: " + entry.getUpdatedAt());
    }
    
    private static void updatePassword() {
        System.out.println("\n--- Update Password ---");
        
        int id = getIntInput("Enter password ID to update: ");
        PasswordEntry entry = passwordDAO.getPasswordById(id);
        
        if (entry == null) {
            System.out.println("Password not found with ID: " + id);
            return;
        }
        
        System.out.println("Current details:");
        System.out.println("Website: " + entry.getWebsite());
        System.out.println("Username: " + entry.getUsername());
        System.out.println();
        
        String website = getStringInput("New website (or press Enter to keep current): ");
        String username = getStringInput("New username (or press Enter to keep current): ");
        String password = getStringInput("New password (or press Enter to keep current): ");
        String notes = getStringInput("New notes (or press Enter to keep current): ");
        
        if (!website.isEmpty()) {
            entry.setWebsite(website);
        }
        if (!username.isEmpty()) {
            entry.setUsername(username);
        }
        if (!password.isEmpty()) {
            entry.setEncryptedPassword(PasswordEncryption.encrypt(password));
        }
        if (!notes.isEmpty()) {
            entry.setNotes(notes);
        }
        
        if (passwordDAO.updatePassword(entry)) {
            System.out.println("✓ Password updated successfully!");
        } else {
            System.out.println("✗ Failed to update password.");
        }
    }
    
    private static void deletePassword() {
        System.out.println("\n--- Delete Password ---");
        
        int id = getIntInput("Enter password ID to delete: ");
        PasswordEntry entry = passwordDAO.getPasswordById(id);
        
        if (entry == null) {
            System.out.println("Password not found with ID: " + id);
            return;
        }
        
        System.out.println("You are about to delete:");
        System.out.println("Website: " + entry.getWebsite());
        System.out.println("Username: " + entry.getUsername());
        
        String confirm = getStringInput("Are you sure? (yes/no): ");
        
        if (confirm.equalsIgnoreCase("yes")) {
            if (passwordDAO.deletePassword(id)) {
                System.out.println("✓ Password deleted successfully!");
            } else {
                System.out.println("✗ Failed to delete password.");
            }
        } else {
            System.out.println("Deletion cancelled.");
        }
    }
    
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    
    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(scanner.nextLine().trim());
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}

