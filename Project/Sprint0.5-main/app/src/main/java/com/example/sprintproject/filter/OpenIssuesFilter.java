package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;

import java.util.ArrayList;
import java.util.List;

public class OpenIssuesFilter implements IssueFilter {
    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        List<IssueModel> result = new ArrayList<>();

        for (IssueModel issue : issues) {
            IssueStatus status = IssueStatus.fromDisplayName(issue.getStatus());
            if (status.isOpen()) {
                result.add(issue);
            }
        }

        return result;
    }
}
