package com.example.sprintproject;

import static org.junit.Assert.assertEquals;

import com.example.sprintproject.model.IssueStatus;

import org.junit.Test;

public class IssueStatusTest {

    // Sabin Choi
    @Test
    public void fromDisplayName_returnsCorrectEnum() {
        assertEquals(IssueStatus.SUBMITTED, IssueStatus.fromDisplayName("Submitted"));
        assertEquals(IssueStatus.IN_REVIEW, IssueStatus.fromDisplayName("In Review"));
        assertEquals(IssueStatus.CLOSED, IssueStatus.fromDisplayName("Closed"));
    }

    // Sabin Choi
    @Test
    public void getNext_returnsCorrectNextStatus() {
        assertEquals(IssueStatus.IN_REVIEW, IssueStatus.SUBMITTED.getNext());
        assertEquals(IssueStatus.IN_PROGRESS, IssueStatus.IN_REVIEW.getNext());
        assertEquals(IssueStatus.RESOLVED, IssueStatus.IN_PROGRESS.getNext());
        assertEquals(IssueStatus.CLOSED, IssueStatus.RESOLVED.getNext());
    }
}
