package com.example.sprintproject;
import org.hamcrest.core.Is;
import org.junit.Test;
import static org.junit.Assert.*;

import com.example.sprintproject.filter.WatchedIssuesFilter;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.*;


public class WatchFilterTest {
    // Lucas Park
    @Test
    public void onlyHasWatchedIssues() {
        String userId = "user123";
        UserAccountModel.getInstance().setUserId(userId);
        IssueModel issue1 = new IssueModel();
        issue1.setWatchers(Map.of(userId, "testusername"));
        IssueModel issue2 = new IssueModel();
        issue2.setWatchers(new HashMap<>());
        List<IssueModel> issues = Arrays.asList(issue1, issue2);
        WatchedIssuesFilter filter = new WatchedIssuesFilter();
        List<IssueModel> result = filter.filter(issues);
        assertEquals(1, result.size());
        assertTrue(result.contains(issue1));
    }
    // Lucas Park
    @Test
    public void emptyListTest() {
        UserAccountModel.getInstance().setUserId("user123");
        WatchedIssuesFilter filter = new WatchedIssuesFilter();
        List<IssueModel> result = filter.filter(new ArrayList<>());
        assertTrue(result.isEmpty());
    }
}
