package com.example.sprintproject.model;

public class IssueModel {
    private String issueType;
    private String dataCreated;
    private String dataResolved;
    private String issueUpdate;


    private String category;
    private String description;
    private String location;
    private String priority;
    private String status;
    private com.google.firebase.Timestamp timestamp;
    private String title;
    private String documentId;
    private String creatorUserName;
    private String imageUrl;

    public IssueModel() {

    }

    public String getCategory() {
        return category;
    }

    public String getStatus() {
        return status;
    }

    public String getTitle() {
        return title;
    }

    public String getPriority() {
        return priority;
    }

    public String getCreatorUserName() {
        return creatorUserName;
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public com.google.firebase.Timestamp getTimestamp() {
        return timestamp;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public void setTimestamp(com.google.firebase.Timestamp timestamp) {
        this.timestamp = timestamp;
    }
    public void setStatus(String status) {
        this.status = status;
    }
}
