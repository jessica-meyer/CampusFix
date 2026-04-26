package com.example.sprintproject.model;

import com.google.firebase.Timestamp;

public class UpdateModel {
    public enum UpdateType {
        COMMENT,
        STATUS_CHANGE,
        STAFF_NOTE,
        AUDIT_EVENT,
        CREATION,
        UPVOTE,
        WATCHER
    }
    private String author;
    private Timestamp timestamp;
    private String content;
    private UpdateType type;
    private String beforeState;
    private String afterState;
    private Boolean isPrivate;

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

    public String getBeforeState() {
        return beforeState;
    }

    public String getAfterState() {
        return afterState;
    }

    public boolean isPrivate() {
        if (this.isPrivate == null) {
            return false;
        }
        return this.isPrivate;
    }
}

