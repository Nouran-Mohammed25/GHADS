/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Nouran mohammed 220191336
 */


import model.Organization;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrganizationDAO {
    
    public List<Organization> getAllOrganizations() throws SQLException {
        List<Organization> orgs = new ArrayList<>();
        String sql = "SELECT * FROM Organization ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                orgs.add(extractOrganization(rs));
            }
        }
        return orgs;
    }
    
    public Organization getOrganizationById(int id) throws SQLException {
        String sql = "SELECT * FROM Organization WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractOrganization(rs);
            }
        }
        return null;
    }
    
    public void addOrganization(Organization org) throws SQLException {
        String sql = "INSERT INTO Organization (name, type, contact_info) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, org.getName());
            pstmt.setString(2, org.getType());
            pstmt.setString(3, org.getContactInfo());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                org.setId(rs.getInt(1));
            }
        }
    }
    
    public void updateOrganization(Organization org) throws SQLException {
        String sql = "UPDATE Organization SET name = ?, type = ?, contact_info = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, org.getName());
            pstmt.setString(2, org.getType());
            pstmt.setString(3, org.getContactInfo());
            pstmt.setInt(4, org.getId());
            pstmt.executeUpdate();
        }
    }
    
    public void deleteOrganization(int id) throws SQLException {
        String sql = "DELETE FROM Organization WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    public boolean isNameUnique(String name, int excludeId) throws SQLException {
        String sql = "SELECT id FROM Organization WHERE name = ? AND id != ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setInt(2, excludeId);
            ResultSet rs = pstmt.executeQuery();
            return !rs.next();
        }
    }
    
    private Organization extractOrganization(ResultSet rs) throws SQLException {
        return new Organization(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("type"),
            rs.getString("contact_info")
        );
    }
}
