package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.ArrayList;
import java.util.List;

public class WatchingIssuesFilter implements IssueFilter {
    private final String userId;

    public WatchingIssuesFilter(String userId) {
        this.userId = userId;
    }

    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        List<IssueModel> result = new ArrayList<>();
        if (issues == null || userId == null || userId.trim().isEmpty()) {
            return result;
        }

        for (IssueModel issue : issues) {
            if (issue != null && issue.isUserWatching(userId)) {
                result.add(issue);
            }
        }
        return result;
    }
}
