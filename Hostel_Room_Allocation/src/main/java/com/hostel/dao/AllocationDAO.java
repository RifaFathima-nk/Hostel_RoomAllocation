package com.hostel.dao;

import com.hostel.model.Allocation;
import com.hostel.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AllocationDAO {

    public boolean createAllocation(int studentId, String roomNo) {
        String sql = "INSERT INTO allocations (student_id, room_no) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            pstmt.setString(2, roomNo);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public Allocation getAllocationByStudent(int studentId) {
        String sql = "SELECT * FROM allocations WHERE student_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, studentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Allocation alloc = new Allocation();
                alloc.setAllocationId(rs.getInt("allocation_id"));
                alloc.setStudentId(rs.getInt("student_id"));
                alloc.setRoomNo(rs.getString("room_no"));
                alloc.setAllocationDate(rs.getTimestamp("allocation_date"));
                return alloc;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public List<Allocation> getAllAllocations() {
        List<Allocation> allocations = new ArrayList<>();
        String sql = "SELECT * FROM allocations";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Allocation alloc = new Allocation();
                alloc.setAllocationId(rs.getInt("allocation_id"));
                alloc.setStudentId(rs.getInt("student_id"));
                alloc.setRoomNo(rs.getString("room_no"));
                alloc.setAllocationDate(rs.getTimestamp("allocation_date"));
                allocations.add(alloc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allocations;
    }

    public List<Allocation> getAllocationsByRoom(String roomNo) {
        List<Allocation> allocations = new ArrayList<>();
        String sql = "SELECT * FROM allocations WHERE room_no = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, roomNo);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Allocation alloc = new Allocation();
                alloc.setAllocationId(rs.getInt("allocation_id"));
                alloc.setStudentId(rs.getInt("student_id"));
                alloc.setRoomNo(rs.getString("room_no"));
                alloc.setAllocationDate(rs.getTimestamp("allocation_date"));
                allocations.add(alloc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return allocations;
    }
}
