package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.ArrayList;
import java.util.List;

public class MyIssuesFilter implements IssueFilter {
    private final String username;

    public MyIssuesFilter(String username) {
        this.username = username;
    }

    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        List<IssueModel> result = new ArrayList<>();

        if (username == null) {
            return result;
        }

        for (IssueModel issue : issues) {
            if (username.equals(issue.getCreatorUserName())) {
                result.add(issue);
            }
        }

        return result;
    }
}
