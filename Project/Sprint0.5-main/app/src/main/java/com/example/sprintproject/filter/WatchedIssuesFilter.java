package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UserAccountModel;

import java.util.ArrayList;
import java.util.List;

public class WatchedIssuesFilter implements IssueFilter {
    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        String userId = UserAccountModel.getInstance().getUserId();
        List<IssueModel> result = new ArrayList<>();

        for (IssueModel issue : issues) {
            if (issue.isUserWatching(userId)) {
                result.add(issue);
            }
        }
        return result;
    }
}
