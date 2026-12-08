package com.hostel.model;

import java.sql.Timestamp;

public class Allocation {
    private int allocationId;
    private int studentId;
    private String roomNo;
    private Timestamp allocationDate;

    public Allocation() {}

    public int getAllocationId() { return allocationId; }
    public void setAllocationId(int allocationId) { this.allocationId = allocationId; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }
    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public Timestamp getAllocationDate() { return allocationDate; }
    public void setAllocationDate(Timestamp allocationDate) { this.allocationDate = allocationDate; }
}
