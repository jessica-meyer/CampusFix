package com.example.sprintproject.model;

import com.google.firebase.Timestamp;

public class UpdateModel {
    public enum UpdateType {
        COMMENT,
        COMMENTS, // For backward compatibility with DB
        STATUS_CHANGE,
        STAFF_NOTE
    }
    private String author;
    private Timestamp timestamp;
    private String content;
    private UpdateType type;

    // Required for Firestore deserialization
    public UpdateModel() {
    }

    public UpdateModel(String author, String content, UpdateType type) {
        this.author = author;
        this.content = content;
        this.type = type;
        this.timestamp = Timestamp.now();
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public UpdateType getType() {
        return type;
    }

    public void setType(UpdateType type) {
        this.type = type;
    }
}
