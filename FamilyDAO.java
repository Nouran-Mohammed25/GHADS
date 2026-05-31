/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Nouran mohammed 220191336
 */


import model.Family;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FamilyDAO {
    
    public List<Family> getAllFamilies() throws SQLException {
        List<Family> families = new ArrayList<>();
        String sql = "SELECT * FROM Family ORDER BY id DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                families.add(extractFamily(rs));
            }
        }
        return families;
    }
    
    public List<Family> getFamiliesNotServed() throws SQLException {
        List<Family> families = new ArrayList<>();
        String sql = "SELECT f.* FROM Family f WHERE f.id NOT IN (SELECT DISTINCT family_id FROM AidDistribution)";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                families.add(extractFamily(rs));
            }
        }
        return families;
    }
    
    public List<Family> getMostVulnerableFirst() throws SQLException {
        List<Family> families = new ArrayList<>();
        String sql = "SELECT * FROM Family ORDER BY FIELD(vulnerability_level, 'HIGH', 'MEDIUM', 'LOW')";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                families.add(extractFamily(rs));
            }
        }
        return families;
    }
    
    public Family getFamilyById(int id) throws SQLException {
        String sql = "SELECT * FROM Family WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractFamily(rs);
            }
        }
        return null;
    }
    
    public Family getFamilyByNationalId(String nationalId) throws SQLException {
        String sql = "SELECT * FROM Family WHERE national_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nationalId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractFamily(rs);
            }
        }
        return null;
    }
    
    public boolean existsByNationalId(String nationalId) throws SQLException {
        String sql = "SELECT id FROM Family WHERE national_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nationalId);
            ResultSet rs = pstmt.executeQuery();
            return rs.next();
        }
    }
    
    public void addFamily(Family family) throws SQLException {
        String sql = "INSERT INTO Family (national_id, name, head_name, phone, address, vulnerability_level) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, family.getNationalId());
            pstmt.setString(2, family.getName());
            pstmt.setString(3, family.getHeadName());
            pstmt.setString(4, family.getPhone());
            pstmt.setString(5, family.getAddress());
            pstmt.setString(6, family.getVulnerabilityLevel());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                family.setId(rs.getInt(1));
            }
        }
    }
    
    public void updateFamily(Family family) throws SQLException {
        String sql = "UPDATE Family SET national_id = ?, name = ?, head_name = ?, phone = ?, address = ?, vulnerability_level = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, family.getNationalId());
            pstmt.setString(2, family.getName());
            pstmt.setString(3, family.getHeadName());
            pstmt.setString(4, family.getPhone());
            pstmt.setString(5, family.getAddress());
            pstmt.setString(6, family.getVulnerabilityLevel());
            pstmt.setInt(7, family.getId());
            pstmt.executeUpdate();
        }
    }
    
    public void deleteFamily(int id) throws SQLException {
        String sql = "DELETE FROM Family WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    public int getTotalFamilies() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Family";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    public int getFamiliesServedCount() throws SQLException {
        String sql = "SELECT COUNT(DISTINCT family_id) FROM AidDistribution";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    public int getFamiliesServedByOrganization(int organizationId) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT family_id) FROM AidDistribution WHERE organization_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizationId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    private Family extractFamily(ResultSet rs) throws SQLException {
        Family family = new Family();
        family.setId(rs.getInt("id"));
        family.setNationalId(rs.getString("national_id"));
        family.setName(rs.getString("name"));
        family.setHeadName(rs.getString("head_name"));
        family.setPhone(rs.getString("phone"));
        family.setAddress(rs.getString("address"));
        family.setVulnerabilityLevel(rs.getString("vulnerability_level"));
        Date date = rs.getDate("created_at");
        family.setCreatedAt(date != null ? date.toLocalDate() : null);
        return family;
    }
}
