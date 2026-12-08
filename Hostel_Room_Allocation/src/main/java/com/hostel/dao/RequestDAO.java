package com.hostel.dao;

import com.hostel.model.Request;
import com.hostel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RequestDAO {

    public boolean createRequest(int studentId, String preferredType) {
        String sql = "INSERT INTO requests (student_id, preferred_type, status) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, preferredType);
            pstmt.setString(3, "PENDING");
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Request> getAllRequests() {
        List<Request> requests = new ArrayList<>();
        String sql = "SELECT * FROM requests";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Request req = new Request();
                req.setRequestId(rs.getInt("request_id"));
                req.setStudentId(rs.getInt("student_id"));
                req.setPreferredType(rs.getString("preferred_type"));
                req.setAdminMessage(rs.getString("admin_message"));
                req.setStatus(rs.getString("status"));
                req.setRequestDate(rs.getTimestamp("request_date"));
                requests.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public List<Request> getRequestsByStudent(int studentId) {
        List<Request> requests = new ArrayList<>();
        String sql = "SELECT * FROM requests WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Request req = new Request();
                req.setRequestId(rs.getInt("request_id"));
                req.setStudentId(rs.getInt("student_id"));
                req.setPreferredType(rs.getString("preferred_type"));
                req.setAdminMessage(rs.getString("admin_message"));
                req.setStatus(rs.getString("status"));
                req.setRequestDate(rs.getTimestamp("request_date"));
                requests.add(req);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return requests;
    }

    public boolean updateRequestStatus(int requestId, String status, String adminMessage) {
        String sql = "UPDATE requests SET status = ?, admin_message = ? WHERE request_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, adminMessage);
            pstmt.setInt(3, requestId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
