package com.example.sprintproject.model;

public class DiscussionThreadItem {
    private final DiscussionMessage message;
    private final int depth;

    public DiscussionThreadItem(DiscussionMessage message, int depth) {
        this.message = message;
        this.depth = depth;
    }

    public DiscussionMessage getMessage() {
        return message;
    }

    public int getDepth() {
        return depth;
    }
}
