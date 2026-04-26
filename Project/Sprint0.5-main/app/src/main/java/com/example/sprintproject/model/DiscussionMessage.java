package com.example.sprintproject.model;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.Exclude;

public class DiscussionMessage {
    private String documentId;
    private String authorId;
    private String authorName;
    private String authorRole;
    private String content;
    private String parentMessageId;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private Boolean edited;
    private Boolean deleted;

    public DiscussionMessage() {
    }

    public DiscussionMessage(String authorId,
                             String authorName,
                             String authorRole,
                             String content,
                             String parentMessageId) {
        this.authorId = authorId;
        this.authorName = authorName;
        this.authorRole = authorRole;
        this.content = content;
        this.parentMessageId = parentMessageId;
    }

    public String getDocumentId() {
        return documentId;
    }

    public void setDocumentId(String documentId) {
        this.documentId = documentId;
    }

    public String getAuthorId() {
        return authorId;
    }

    public void setAuthorId(String authorId) {
        this.authorId = authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public void setAuthorName(String authorName) {
        this.authorName = authorName;
    }

    public String getAuthorRole() {
        return authorRole;
    }

    public void setAuthorRole(String authorRole) {
        this.authorRole = authorRole;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getParentMessageId() {
        return parentMessageId;
    }

    public void setParentMessageId(String parentMessageId) {
        this.parentMessageId = parentMessageId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isEdited() {
        return Boolean.TRUE.equals(edited);
    }

    public void setEdited(Boolean edited) {
        this.edited = edited;
    }

    public boolean isDeleted() {
        return Boolean.TRUE.equals(deleted);
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }

    @Exclude
    public String getDisplayContent() {
        if (isDeleted()) {
            return "Message deleted";
        }

        String displayContent = content;
        if (displayContent == null) {
            displayContent = "";
        }
        return displayContent;
    }

    @Exclude
    public boolean hasParent() {
        return parentMessageId != null && !parentMessageId.trim().isEmpty();
    }
}
