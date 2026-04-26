package com.example.sprintproject.model;
import com.google.firebase.Timestamp;

public class UpvoteModel {
    private String userId;
    private String userName;
    private Timestamp timestamp;

    public UpvoteModel() { } // Required for Firestore

    public UpvoteModel(String userId, String userName, Timestamp timestamp) {
        this.userId = userId;
        this.userName = userName;
        this.timestamp = timestamp;
    }

    public String getUserName() {
        return userName;
    }
    public Timestamp getTimestamp() {
        return timestamp;
    }
}
