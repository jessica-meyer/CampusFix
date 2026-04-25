package com.example.sprintproject;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.model.IssueStatus;

import org.junit.Test;

public class IssueStatusUpvoteTest {

    //Alexander Carroll IV
    @Test
    public void upvotesAllowedOnlyForActiveStatuses() {
        assertTrue(IssueStatus.SUBMITTED.allowsUpvotes());
        assertTrue(IssueStatus.IN_REVIEW.allowsUpvotes());
        assertTrue(IssueStatus.IN_PROGRESS.allowsUpvotes());
        assertFalse(IssueStatus.RESOLVED.allowsUpvotes());
        assertFalse(IssueStatus.CLOSED.allowsUpvotes());
    }
}
