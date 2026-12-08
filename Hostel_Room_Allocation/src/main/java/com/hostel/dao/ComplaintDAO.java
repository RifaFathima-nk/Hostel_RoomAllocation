package com.hostel.dao;

import com.hostel.model.Complaint;
import com.hostel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ComplaintDAO {

    public boolean createComplaint(int studentId, String description) {
        String sql = "INSERT INTO complaints (student_id, description, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, description);
            pstmt.setString(3, "PENDING");
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Complaint> getAllComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT * FROM complaints";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Complaint comp = new Complaint();
                comp.setComplaintId(rs.getInt("complaint_id"));
                comp.setStudentId(rs.getInt("student_id"));
                comp.setDescription(rs.getString("description"));
                comp.setAdminReply(rs.getString("admin_reply"));
                comp.setStatus(rs.getString("status"));
                comp.setDateSubmitted(rs.getTimestamp("date_submitted"));
                complaints.add(comp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public List<Complaint> getComplaintsByStudent(int studentId) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT * FROM complaints WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Complaint comp = new Complaint();
                comp.setComplaintId(rs.getInt("complaint_id"));
                comp.setStudentId(rs.getInt("student_id"));
                comp.setDescription(rs.getString("description"));
                comp.setAdminReply(rs.getString("admin_reply"));
                comp.setStatus(rs.getString("status"));
                comp.setDateSubmitted(rs.getTimestamp("date_submitted"));
                complaints.add(comp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return complaints;
    }

    public boolean resolveComplaint(int complaintId, String adminReply) {
        String sql = "UPDATE complaints SET status = 'RESOLVED', admin_reply = ? WHERE complaint_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, adminReply);
            pstmt.setInt(2, complaintId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
