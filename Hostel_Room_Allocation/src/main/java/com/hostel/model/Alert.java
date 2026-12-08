package com.hostel.model;

import java.sql.Timestamp;

public class Alert {
    private int alertId;
    private int senderId;
    private String targetGroup;
    private String priority;
    private String title;
    private String message;
    private Timestamp createdAt;

    public Alert() {}

    public Alert(int senderId, String targetGroup, String priority, String title, String message) {
        this.senderId = senderId;
        this.targetGroup = targetGroup;
        this.priority = priority;
        this.title = title;
        this.message = message;
    }

    public int getAlertId() { return alertId; }
    public void setAlertId(int alertId) { this.alertId = alertId; }

    public int getSenderId() { return senderId; }
    public void setSenderId(int senderId) { this.senderId = senderId; }

    public String getTargetGroup() { return targetGroup; }
    public void setTargetGroup(String targetGroup) { this.targetGroup = targetGroup; }

    public String getPriority() { return priority; }
    public void setPriority(String priority) { this.priority = priority; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
