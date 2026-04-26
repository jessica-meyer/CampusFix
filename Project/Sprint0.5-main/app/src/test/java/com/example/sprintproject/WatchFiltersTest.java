package com.example.sprintproject;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.sprintproject.filter.WatchIssuesFilter;
import com.example.sprintproject.filter.WatchingIssuesFilter;
import com.example.sprintproject.model.IssueModel;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
//Bate-Enow Johnson-Agborsangaya
public class WatchFiltersTest {

    @Test
    public void watchingFilterReturnsOnlyIssuesUserIsWatching() throws Exception {
        String userId = "user-1";
        IssueModel watchedIssue = buildIssue("watched-1", mapOf(userId, "Alex"));
        IssueModel notWatchedIssue = buildIssue("not-watched-1", mapOf("user-2", "Sam"));

        WatchingIssuesFilter filter = new WatchingIssuesFilter(userId);
        List<IssueModel> filtered = filter.filter(Arrays.asList(watchedIssue, notWatchedIssue));

        assertEquals(1, filtered.size());
        assertEquals("watched-1", filtered.get(0).getDocumentId());
        assertTrue(filtered.get(0).isUserWatching(userId));
    }

    @Test
    public void notWatchingFilterReturnsOnlyIssuesUserIsNotWatching() throws Exception {
        String userId = "user-1";
        IssueModel watchedIssue = buildIssue("watched-1", mapOf(userId, "Alex"));
        IssueModel notWatchedIssue = buildIssue("not-watched-1", mapOf("user-2", "Sam"));

        WatchIssuesFilter filter = new WatchIssuesFilter(userId);
        List<IssueModel> filtered = filter.filter(Arrays.asList(watchedIssue, notWatchedIssue));

        assertEquals(1, filtered.size());
        assertEquals("not-watched-1", filtered.get(0).getDocumentId());
        assertFalse(filtered.get(0).isUserWatching(userId));
    }

    private IssueModel buildIssue(String documentId, Map<String, String> watchers) throws Exception {
        IssueModel issue = new IssueModel();
        issue.setDocumentId(documentId);

        Field watchersField = IssueModel.class.getDeclaredField("watchers");
        watchersField.setAccessible(true);
        watchersField.set(issue, watchers);
        return issue;
    }

    private Map<String, String> mapOf(String key, String value) {
        Map<String, String> map = new HashMap<>();
        map.put(key, value);
        return map;
    }
}
