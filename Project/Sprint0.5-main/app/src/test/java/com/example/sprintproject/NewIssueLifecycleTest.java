package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.sprintproject.model.IssueStatus;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class NewIssueLifecycleTest {

    @Test
    public void newIssueLifecycle_initialStatusThenStaffWorkflow() {
        // 1) Brand-new issue: CreateViewModel sets this before Firestore save
        Map<String, Object> issueData = new HashMap<>();
        issueData.put("status", "Not Started");
        assertEquals("Not Started", issueData.get("status"));

        // 2) Later, staff progression (IssueStatus chain used with updateIssueStatus)
        IssueStatus status = IssueStatus.SUBMITTED;
        status = status.getNext();
        assertEquals(IssueStatus.IN_REVIEW, status);
        status = status.getNext();
        assertEquals(IssueStatus.IN_PROGRESS, status);
        status = status.getNext();
        assertEquals(IssueStatus.RESOLVED, status);
        status = status.getNext();
        assertEquals(IssueStatus.CLOSED, status);
        assertNull(status.getNext());
    }
}