package com.percetakan.dao;

import com.percetakan.model.Admin;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class AdminDAO { //class
    private final DatabaseConnection dbConnection; //Composition
    
    public AdminDAO(DatabaseConnection dbConnection) { //Constructor
        this.dbConnection = dbConnection;
    }
    
    public Admin login(String username, String password) { //Abstract
        String sql = "SELECT * FROM admin WHERE username = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (BCrypt.checkpw(password, storedHash)) {
                    Admin admin = new Admin();
                    admin.setIdAdmin(rs.getInt("id_admin"));
                    admin.setUsername(rs.getString("username"));
                    admin.setPassword(rs.getString("password"));
                    return admin;
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean changePassword(int adminId, String newPassword) {
        String sql = "UPDATE admin SET password = ? WHERE id_admin = ?";
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String hashedPassword = BCrypt.hashpw(newPassword, BCrypt.gensalt());
            stmt.setString(1, hashedPassword);
            stmt.setInt(2, adminId);
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}