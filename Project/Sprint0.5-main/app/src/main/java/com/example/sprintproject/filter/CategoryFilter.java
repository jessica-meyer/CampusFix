package com.example.sprintproject.filter;

import com.example.sprintproject.model.IssueModel;

import java.util.ArrayList;
import java.util.List;

public class CategoryFilter implements IssueFilter {
    private final String category;

    public CategoryFilter(String category) {
        this.category = category;
    }

    @Override
    public List<IssueModel> filter(List<IssueModel> issues) {
        List<IssueModel> result = new ArrayList<>();

        if (category == null) {
            return null;
        }

        for (IssueModel issue : issues) {
            if (category.equals(issue.getCategory())) {
                result.add(issue);
            }
        }

        return result;
    }
}
