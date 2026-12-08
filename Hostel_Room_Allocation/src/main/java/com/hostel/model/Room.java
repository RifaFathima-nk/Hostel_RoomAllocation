package com.hostel.model;

public class Room {
    private String roomNo;
    private String type; // 2-bed, 4-bed
    private int capacity;
    private int occupancy;
    private String status; // AVAILABLE, FULL

    public Room() {}

    public String getRoomNo() { return roomNo; }
    public void setRoomNo(String roomNo) { this.roomNo = roomNo; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public int getOccupancy() { return occupancy; }
    public void setOccupancy(int occupancy) { this.occupancy = occupancy; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
