/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author Nouran mohammed 220191336
 */


import model.AidDistribution;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AidDistributionDAO {
    
    public List<AidDistribution> getAllDistributions() throws SQLException {
        List<AidDistribution> list = new ArrayList<>();
        String sql = "SELECT ad.*, f.name as family_name, o.name as organization_name, u.full_name as user_name " +
                     "FROM AidDistribution ad " +
                     "JOIN Family f ON ad.family_id = f.id " +
                     "JOIN Organization o ON ad.organization_id = o.id " +
                     "JOIN User u ON ad.user_id = u.id " +
                     "ORDER BY ad.distribution_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(extractAidDistribution(rs));
            }
        }
        return list;
    }
    
    public List<AidDistribution> getDistributionsByOrganization(int organizationId) throws SQLException {
        List<AidDistribution> list = new ArrayList<>();
        String sql = "SELECT ad.*, f.name as family_name, o.name as organization_name, u.full_name as user_name " +
                     "FROM AidDistribution ad " +
                     "JOIN Family f ON ad.family_id = f.id " +
                     "JOIN Organization o ON ad.organization_id = o.id " +
                     "JOIN User u ON ad.user_id = u.id " +
                     "WHERE ad.organization_id = ? " +
                     "ORDER BY ad.distribution_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, organizationId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(extractAidDistribution(rs));
            }
        }
        return list;
    }
    
    public List<AidDistribution> getDistributionsByFamily(int familyId) throws SQLException {
        List<AidDistribution> list = new ArrayList<>();
        String sql = "SELECT ad.*, f.name as family_name, o.name as organization_name, u.full_name as user_name " +
                     "FROM AidDistribution ad " +
                     "JOIN Family f ON ad.family_id = f.id " +
                     "JOIN Organization o ON ad.organization_id = o.id " +
                     "JOIN User u ON ad.user_id = u.id " +
                     "WHERE ad.family_id = ? " +
                     "ORDER BY ad.distribution_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, familyId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(extractAidDistribution(rs));
            }
        }
        return list;
    }
    
    public AidDistribution getLastDistributionByFamilyAndType(int familyId, String aidType, int days) throws SQLException {
        String sql = "SELECT ad.*, f.name as family_name, o.name as organization_name, u.full_name as user_name " +
                     "FROM AidDistribution ad " +
                     "JOIN Family f ON ad.family_id = f.id " +
                     "JOIN Organization o ON ad.organization_id = o.id " +
                     "JOIN User u ON ad.user_id = u.id " +
                     "WHERE ad.family_id = ? AND ad.aid_type = ? AND ad.distribution_date >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                     "ORDER BY ad.distribution_date DESC LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, familyId);
            pstmt.setString(2, aidType);
            pstmt.setInt(3, days);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return extractAidDistribution(rs);
            }
        }
        return null;
    }
    
    public void addAidDistribution(AidDistribution ad) throws SQLException {
        String sql = "INSERT INTO AidDistribution (family_id, organization_id, user_id, aid_type, distribution_date, notes) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setInt(1, ad.getFamilyId());
            pstmt.setInt(2, ad.getOrganizationId());
            pstmt.setInt(3, ad.getUserId());
            pstmt.setString(4, ad.getAidType());
            pstmt.setDate(5, Date.valueOf(ad.getDistributionDate()));
            pstmt.setString(6, ad.getNotes());
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                ad.setId(rs.getInt(1));
            }
        }
    }
    
    public void deleteAidDistribution(int id) throws SQLException {
        String sql = "DELETE FROM AidDistribution WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
    
    public int getTotalDistributionsByOrganization(int organizationId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM AidDistribution WHERE organization_id = ?";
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
    
    private AidDistribution extractAidDistribution(ResultSet rs) throws SQLException {
        AidDistribution ad = new AidDistribution();
        ad.setId(rs.getInt("id"));
        ad.setFamilyId(rs.getInt("family_id"));
        ad.setOrganizationId(rs.getInt("organization_id"));
        ad.setUserId(rs.getInt("user_id"));
        ad.setAidType(rs.getString("aid_type"));
        Date date = rs.getDate("distribution_date");
        ad.setDistributionDate(date != null ? date.toLocalDate() : null);
        ad.setNotes(rs.getString("notes"));
        ad.setFamilyName(rs.getString("family_name"));
        ad.setOrganizationName(rs.getString("organization_name"));
        ad.setUserName(rs.getString("user_name"));
        return ad;
    }
}
