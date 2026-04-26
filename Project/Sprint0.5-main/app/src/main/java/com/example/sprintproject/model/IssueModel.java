package com.example.sprintproject.model;

import com.google.firebase.firestore.Exclude;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class IssueModel {
    private String category;
    private String description;
    private String location;
    private String priority;
    private String status;
    private com.google.firebase.Timestamp timestamp;
    private com.google.firebase.Timestamp lastUpdated;
    private String title;
    private String documentId;
    private String creatorUserName;
    private String imageUrl;
    private List<UpdateModel> updates;
    private Long upvoteCount;
    private Map<String, String> upvoters;
    private Boolean archived;

    // Local state, not persisted to Firestore
    @Exclude
    private boolean isExpanded = false;

    private String assignedStaff;

    private String staffUpdate;

    private String assignedStaffId;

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

    public com.google.firebase.Timestamp getLastUpdated() {
        return lastUpdated;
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

    public void setLastUpdated(com.google.firebase.Timestamp lastUpdated) {
        this.lastUpdated = lastUpdated;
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

    public int getUpvoteCount() {
        return upvoteCount == null ? 0 : upvoteCount.intValue();
    }

    public Map<String, String> getUpvoters() {
        return upvoters == null ? Collections.emptyMap() : upvoters;
    }

    public void setUpvoteCount(Long upvoteCount) {
        this.upvoteCount = upvoteCount;
    }

    public void setUpvoters(Map<String, String> upvoters) {
        this.upvoters = upvoters;
    }

    public boolean isArchived() {
        return Boolean.TRUE.equals(archived);
    }

    public void setArchived(Boolean archived) {
        this.archived = archived;
    }

    @Exclude
    public boolean hasUserUpvoted(String userId) {
        return userId != null && !userId.trim().isEmpty() && getUpvoters().containsKey(userId);
    }

    @Exclude
    public boolean allowsUpvotes() {
        return !isArchived() && IssueStatus.fromDisplayName(status).allowsUpvotes();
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
