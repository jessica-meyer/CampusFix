package com.example.sprintproject.model;
import com.google.firebase.Timestamp;

public class WatcherModel {
    private String userId;
    private String userName;
    private Timestamp timestamp;

    public WatcherModel() { } // Required for Firestore

    public WatcherModel(String userId, String userName, Timestamp timestamp) {
        this.userId = userId;
        this.userName = userName;
        this.timestamp = timestamp;
    }

    public String getUserId() {
        return userId;
    }
    public String getUserName() {
        return userName;
    }
    public Timestamp getTimestamp() {
        return timestamp;
    }
}
