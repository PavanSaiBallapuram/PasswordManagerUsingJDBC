package com.passwordmanager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for password operations
 */
public class PasswordDAO {
    
    /**
     * Add a new password entry
     * @param entry PasswordEntry to add
     * @return true if successful
     */
    public boolean addPassword(PasswordEntry entry) {
        String sql = "INSERT INTO passwords (website, username, encrypted_password, notes) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, entry.getWebsite());
            pstmt.setString(2, entry.getUsername());
            pstmt.setString(3, entry.getEncryptedPassword());
            pstmt.setString(4, entry.getNotes());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Get all password entries
     * @return List of PasswordEntry objects
     */
    public List<PasswordEntry> getAllPasswords() {
        List<PasswordEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM passwords ORDER BY website, username";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                PasswordEntry entry = mapResultSetToEntry(rs);
                entries.add(entry);
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving passwords: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Get password entry by ID
     * @param id Entry ID
     * @return PasswordEntry or null if not found
     */
    public PasswordEntry getPasswordById(int id) {
        String sql = "SELECT * FROM passwords WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEntry(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error retrieving password: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Search passwords by website
     * @param website Website name (partial match)
     * @return List of matching PasswordEntry objects
     */
    public List<PasswordEntry> searchByWebsite(String website) {
        List<PasswordEntry> entries = new ArrayList<>();
        String sql = "SELECT * FROM passwords WHERE website LIKE ? ORDER BY website, username";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, "%" + website + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                PasswordEntry entry = mapResultSetToEntry(rs);
                entries.add(entry);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching passwords: " + e.getMessage());
        }
        
        return entries;
    }
    
    /**
     * Update a password entry
     * @param entry PasswordEntry to update
     * @return true if successful
     */
    public boolean updatePassword(PasswordEntry entry) {
        String sql = "UPDATE passwords SET website = ?, username = ?, encrypted_password = ?, notes = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, entry.getWebsite());
            pstmt.setString(2, entry.getUsername());
            pstmt.setString(3, entry.getEncryptedPassword());
            pstmt.setString(4, entry.getNotes());
            pstmt.setInt(5, entry.getId());
            
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Delete a password entry
     * @param id Entry ID to delete
     * @return true if successful
     */
    public boolean deletePassword(int id) {
        String sql = "DELETE FROM passwords WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting password: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Map ResultSet to PasswordEntry object
     * @param rs ResultSet
     * @return PasswordEntry object
     * @throws SQLException if mapping fails
     */
    private PasswordEntry mapResultSetToEntry(ResultSet rs) throws SQLException {
        PasswordEntry entry = new PasswordEntry();
        entry.setId(rs.getInt("id"));
        entry.setWebsite(rs.getString("website"));
        entry.setUsername(rs.getString("username"));
        entry.setEncryptedPassword(rs.getString("encrypted_password"));
        entry.setNotes(rs.getString("notes"));
        
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");
        
        if (createdAt != null) {
            entry.setCreatedAt(createdAt.toLocalDateTime());
        }
        if (updatedAt != null) {
            entry.setUpdatedAt(updatedAt.toLocalDateTime());
        }
        
        return entry;
    }
}

