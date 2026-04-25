package com.example.sprintproject.model;

public enum IssueStatus {
    SUBMITTED("Submitted"),
    IN_REVIEW("In Review"),
    IN_PROGRESS("In Progress"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String displayName;

    IssueStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static IssueStatus fromDisplayName(String name) {
        if (name == null) {
            return SUBMITTED;
        }
        for (IssueStatus status : values()) {
            if (status.displayName.equalsIgnoreCase(name)) {
                return status;
            }
        }
        return SUBMITTED;
    }

    public boolean canTransitionTo(IssueStatus next) {
        if (next == null) {
            return false;
        }
        switch (this) {
        case SUBMITTED:
            return next == IN_REVIEW;
        case IN_REVIEW:
            return next == IN_PROGRESS;
        case IN_PROGRESS:
            return next == RESOLVED;
        case RESOLVED:
            return next == CLOSED;
        case CLOSED:

        default:
            return false;
        }
    }

    public IssueStatus getNext() {
        switch (this) {
        case SUBMITTED:
            return IN_REVIEW;
        case IN_REVIEW:
            return IN_PROGRESS;
        case IN_PROGRESS:
            return RESOLVED;
        case RESOLVED:
            return CLOSED;
        case CLOSED:

        default:
            return null;
        }
    }

    public boolean isOpen() {
        return this != CLOSED;
    }

    public boolean allowsUpvotes() {
        return this == SUBMITTED || this == IN_REVIEW || this == IN_PROGRESS;
    }
}
