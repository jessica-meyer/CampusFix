package com.example.sprintproject.model;

public class UpdateModel {
    public enum UpdateType {
        COMMENTS,
        STATUS_CHANGES,
        STAFF_NOTES
    }
    private String issueId;
    private String author;
    private com.google.firebase.Timestamp timestamp;
    private String content;
    private UpdateType type;

    public UpdateModel() {

    }

    public String getIssueId() {
        return issueId;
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
