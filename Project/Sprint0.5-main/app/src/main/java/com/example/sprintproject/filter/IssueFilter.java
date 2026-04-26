package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.List;

public interface IssueFilter {
    String ALL_ISSUES = "All Issues";
    String OPEN_ISSUES = "Open Issues";
    String MY_ISSUES = "My Issues";
    String WATCHED_ISSUES = "Watched Issues";

    List<IssueModel> filter(List<IssueModel> issues);

    static IssueFilter getFilteredCategory(String selectedCategory, String userName) {
        if (selectedCategory == null || userName == null) {
            return new AllIssuesFilter();
        }

        switch (selectedCategory) {
        case ALL_ISSUES:
            return new AllIssuesFilter();
        case OPEN_ISSUES:
            return new OpenIssuesFilter();
        case MY_ISSUES:
            return new MyIssuesFilter(userName);
        case WATCHED_ISSUES:
            return new WatchedIssuesFilter();
        default:
            return new CategoryFilter(selectedCategory);
        }
    }
}
