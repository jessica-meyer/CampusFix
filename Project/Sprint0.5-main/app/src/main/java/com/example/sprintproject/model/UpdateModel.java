package com.example.sprintproject.model;

public class UpdateModel {
    public enum UpdateType {
        COMMENTS,
        STATUS_CHANGES,
        STAFF_NOTES
    }
    private String author;
    private com.google.firebase.Timestamp timestamp;
    private String content;
    private UpdateType type;

    public UpdateModel(String author, String content, UpdateType type) {
        this.author = author;
        this.content = content;
        this.type = type;
        this.timestamp = com.google.firebase.Timestamp.now();
    }

    public String getAuthor() {
        return author;
    }
    public com.google.firebase.Timestamp getTimestamp() {
        return timestamp;
    }
    public String getContent() {
        return content;
    }
    public UpdateType getType() {
        return type;
    }
}
