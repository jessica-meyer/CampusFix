package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.List;

public interface IssueFilter {
    String ALL_ISSUES = "All Issues";
    String OPEN_ISSUES = "Open Issues";
    String MY_ISSUES = "My Issues";
    String WATCHING_ISSUES = "Watching";
    String NOT_WATCHING_ISSUES = "Not Watching";

    List<IssueModel> filter(List<IssueModel> issues);

    static IssueFilter getFilteredCategory(String selectedCategory, String userName,
                                           String userId) {
        if (selectedCategory == null) {
            return new AllIssuesFilter();
        }

        switch (selectedCategory) {
        case ALL_ISSUES:
            return new AllIssuesFilter();
        case OPEN_ISSUES:
            return new OpenIssuesFilter();
        case MY_ISSUES:
            return new MyIssuesFilter(userName);
        case WATCHING_ISSUES:
            return new WatchingIssuesFilter(userId);
        case NOT_WATCHING_ISSUES:
            return new WatchIssuesFilter(userId);
        default:
            return new CategoryFilter(selectedCategory);
        }
    }
}
