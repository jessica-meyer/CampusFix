package com.example.sprintproject.model;
import com.google.firebase.Timestamp;

import java.sql.Time;

public class NotificationModel {
    private String userId;
    private String issueId;
    private String message;
    private Timestamp timestamp;
    public NotificationModel() {}
    public NotificationModel(String userId, String issueId, String message, Timestamp timestamp) {
        this.userId = userId;
        this.issueId = issueId;
        this.message = message;
        this.timestamp = timestamp;
    }
    public String getUserId() {
        return userId;
    }
    public String getIssueId() {
        return issueId;
    }
    public String getMessage() {
        return message;
    }
    public Timestamp getTimestamp() {
        return timestamp;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }
    public void setIssueId(String issueId) {
        this.issueId = issueId;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}
