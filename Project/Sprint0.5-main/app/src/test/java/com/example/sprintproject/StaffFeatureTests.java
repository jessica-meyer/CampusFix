package com.example.sprintproject;

import static org.junit.Assert.*;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;

import org.junit.Test;

import java.lang.reflect.Field;

public class StaffFeatureTests {

    // Alexander Carroll IV
    @Test
    public void issueModel_staffFieldsStoredAndReturnedCorrectly() throws Exception {
        IssueModel issue = new IssueModel();

        Field assignedStaffField = IssueModel.class.getDeclaredField("assignedStaff");
        assignedStaffField.setAccessible(true);
        assignedStaffField.set(issue, "Alex");

        Field staffUpdateField = IssueModel.class.getDeclaredField("staffUpdate");
        staffUpdateField.setAccessible(true);
        staffUpdateField.set(issue, "Maintenance team has been assigned.");

        assertEquals("Alex", issue.getAssignedStaff());
        assertEquals("Maintenance team has been assigned.", issue.getStaffUpdate());
    }

    // Alexander Carroll IV
    @Test
    public void issueStatus_allowsOnlyNextStepInWorkflow() {
        assertTrue(IssueStatus.SUBMITTED.canTransitionTo(IssueStatus.IN_REVIEW));
        assertFalse(IssueStatus.SUBMITTED.canTransitionTo(IssueStatus.IN_PROGRESS));

        assertTrue(IssueStatus.IN_REVIEW.canTransitionTo(IssueStatus.IN_PROGRESS));
        assertFalse(IssueStatus.IN_REVIEW.canTransitionTo(IssueStatus.RESOLVED));

        assertTrue(IssueStatus.IN_PROGRESS.canTransitionTo(IssueStatus.RESOLVED));
        assertFalse(IssueStatus.IN_PROGRESS.canTransitionTo(IssueStatus.CLOSED));

        assertTrue(IssueStatus.RESOLVED.canTransitionTo(IssueStatus.CLOSED));
        assertFalse(IssueStatus.CLOSED.canTransitionTo(IssueStatus.SUBMITTED));
    }
}