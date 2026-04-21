package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.ArrayList;
import java.util.List;

public class AllIssuesFilter implements IssueFilter {
    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        return new ArrayList<>(issues);
    }
}
