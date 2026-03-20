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

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }
}
