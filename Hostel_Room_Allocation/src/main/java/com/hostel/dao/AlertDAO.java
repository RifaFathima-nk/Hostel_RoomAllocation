package com.hostel.dao;

import com.hostel.model.Alert;
import com.hostel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AlertDAO {

    public boolean createAlert(int senderId, String targetGroup, String priority, String title, String message) {
        String sql = "INSERT INTO alerts (sender_id, target_group, priority, title, message) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, senderId);
            stmt.setString(2, targetGroup);
            stmt.setString(3, priority);
            stmt.setString(4, title);
            stmt.setString(5, message);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Alert> getAlertsForGroup(String group) {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts WHERE target_group = 'ALL' OR target_group = ? ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, group);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return alerts;
    }

    public List<Alert> getAllAlerts() {
        List<Alert> alerts = new ArrayList<>();
        String sql = "SELECT * FROM alerts ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                alerts.add(mapResultSetToAlert(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return alerts;
    }

    private Alert mapResultSetToAlert(ResultSet rs) throws SQLException {
        Alert a = new Alert();
        a.setAlertId(rs.getInt("alert_id"));
        a.setSenderId(rs.getInt("sender_id"));
        a.setTargetGroup(rs.getString("target_group"));
        a.setPriority(rs.getString("priority"));
        a.setTitle(rs.getString("title"));
        a.setMessage(rs.getString("message"));
        a.setCreatedAt(rs.getTimestamp("created_at"));
        return a;
    }
}
