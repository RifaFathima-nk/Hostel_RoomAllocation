package com.hostel.dao;

import com.hostel.model.Leave;
import com.hostel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LeaveDAO {

    public boolean createLeave(int studentId, String startDate, String endDate, String reason) {
        String sql = "INSERT INTO leaves (student_id, start_date, end_date, reason) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            stmt.setDate(2, Date.valueOf(startDate));
            stmt.setDate(3, Date.valueOf(endDate));
            stmt.setString(4, reason);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid date format. Use YYYY-MM-DD.");
            return false;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Leave> getLeavesByStudent(int studentId) {
        List<Leave> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leaves WHERE student_id = ? ORDER BY request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, studentId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                leaves.add(mapResultSetToLeave(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaves;
    }

    public List<Leave> getAllLeaves() {
        List<Leave> leaves = new ArrayList<>();
        String sql = "SELECT * FROM leaves ORDER BY request_date DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                leaves.add(mapResultSetToLeave(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return leaves;
    }

    public boolean updateLeaveStatus(int leaveId, String status, String adminReply) {
        String sql = "UPDATE leaves SET status = ?, admin_reply = ? WHERE leave_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setString(2, adminReply);
            stmt.setInt(3, leaveId);
            
            int rows = stmt.executeUpdate();
            return rows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private Leave mapResultSetToLeave(ResultSet rs) throws SQLException {
        Leave l = new Leave();
        l.setLeaveId(rs.getInt("leave_id"));
        l.setStudentId(rs.getInt("student_id"));
        l.setStartDate(rs.getDate("start_date"));
        l.setEndDate(rs.getDate("end_date"));
        l.setReason(rs.getString("reason"));
        l.setStatus(rs.getString("status"));
        l.setAdminReply(rs.getString("admin_reply"));
        l.setRequestDate(rs.getTimestamp("request_date"));
        return l;
    }
}
