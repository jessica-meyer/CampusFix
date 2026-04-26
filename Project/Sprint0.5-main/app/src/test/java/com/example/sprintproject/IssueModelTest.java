package com.example.sprintproject;

import static org.junit.Assert.*;

import com.example.sprintproject.model.IssueModel;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class IssueModelTest {

    @Test
    //Bate-Enow Johnson-Agborsangaya
    public void setAndGetCategoryTest() throws Exception {
        IssueModel issue = new IssueModel();

        Field field = IssueModel.class.getDeclaredField("category");
        field.setAccessible(true);
        field.set(issue, "Maintenance");

        assertEquals("Maintenance", issue.getCategory());
    }

    @Test
    //Bate-Enow Johnson-Agborsangaya
    public void setAndGetStatusTest() throws Exception {
        IssueModel issue = new IssueModel();

        Field field = IssueModel.class.getDeclaredField("status");
        field.setAccessible(true);
        field.set(issue, "Open");

        assertEquals("Open", issue.getStatus());
    }

    //Alexander Carroll IV
    @Test
    public void upvoteFieldsDefaultSafelyWhenUnset() {
        IssueModel issue = new IssueModel();

        assertEquals(0, issue.getUpvoteCount());
        assertTrue(issue.getUpvoters().isEmpty());
        assertFalse(issue.hasUserUpvoted("user-1"));
    }

    //Alexander Carroll IV
    @Test
    public void hasUserUpvotedTracksStoredVoters() {
        IssueModel issue = new IssueModel();
        Map<String, String> upvoters = new HashMap<>();
        upvoters.put("user-1", "alex");
        upvoters.put("user-2", "sam");

        issue.setUpvoters(upvoters);
        issue.setUpvoteCount(2L);

        assertEquals(2, issue.getUpvoteCount());
        assertTrue(issue.hasUserUpvoted("user-1"));
        assertFalse(issue.hasUserUpvoted("user-3"));
    }
}
