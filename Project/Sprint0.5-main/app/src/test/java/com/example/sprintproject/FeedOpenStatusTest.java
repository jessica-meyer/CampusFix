package com.example.sprintproject;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.model.IssueModel;

import org.junit.Test;

public class FeedOpenStatusTest {

//Bate-Enow Johnson-Agborsangaya
    private boolean isOpenInFeed(IssueModel issue) {
        return "Not Started".equals(issue.getStatus());
    }

    @Test
    public void issueIsOpenUntilStatusUpdated() {
        IssueModel issue = new IssueModel();
        issue.setStatus("Not Started");
        assertTrue(isOpenInFeed(issue));

        issue.setStatus("In Progress");
        assertFalse(isOpenInFeed(issue));
    }
}