package com.example.sprintproject.model;

import com.google.firebase.firestore.Exclude;
import java.util.List;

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
    private List<UpdateModel> updates;

    // Local state, not persisted to Firestore
    @Exclude
    private boolean isExpanded = false;

    private String assignedStaff;

    private String staffUpdate;

    private String assignedStaffId;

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

    public String getDocumentId() {
        return documentId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public com.google.firebase.Timestamp getTimestamp() {
        return timestamp;
    }

    public String getAssignedStaff() {
        return assignedStaff;
    }

    public String getAssignedStaffId() {
        return assignedStaffId;
    }

    public String getStaffUpdate() {
        return staffUpdate;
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

    public void setPriority(String priority) {
        this.priority = priority;
    }
    public List<UpdateModel> getUpdates() {
        return updates;
    }

    public void setUpdates(List<UpdateModel> updates) {
        this.updates = updates;
    }

    @Exclude
    public boolean isExpanded() {
        return isExpanded;
    }

    @Exclude
    public void setExpanded(boolean expanded) {
        isExpanded = expanded;
    }
}
