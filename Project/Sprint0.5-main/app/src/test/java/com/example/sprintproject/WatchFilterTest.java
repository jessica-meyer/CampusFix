package com.example.sprintproject;
import static org.junit.Assert.*;

import com.example.sprintproject.filter.WatchIssuesFilter;
import com.example.sprintproject.filter.WatchingIssuesFilter;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UserAccountModel;

import org.hamcrest.core.Is;
import org.junit.Test;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WatchFilterTest {
    // Lucas Park
    @Test
    public void watchingIssueFilterContainsWatchedIssues() {
        String userId = "user123";
        IssueModel watched = new IssueModel();
        Map<String, String> watchers = new HashMap<>();
        watchers.put(userId, "testUsername");
        watched.setWatchers(watchers);
        IssueModel notWatched = new IssueModel();
        notWatched.setWatchers(new HashMap<>());
        List<IssueModel> issues = Arrays.asList(watched, notWatched);
        WatchingIssuesFilter filter = new WatchingIssuesFilter(userId);
        List<IssueModel> result = filter.filter(issues);
        assertEquals(1, result.size());
        assertTrue(result.contains(watched));
    }
    // Lucas Park
    @Test
    public void watchingIssueFilterReturnsEmpty() {
        String userId = "user123";
        IssueModel issue = new IssueModel();
        issue.setWatchers(new HashMap<>());
        WatchingIssuesFilter filter = new WatchingIssuesFilter(userId);
        List<IssueModel> result = filter.filter(List.of(issue));
        assertTrue(result.isEmpty());
    }
}
