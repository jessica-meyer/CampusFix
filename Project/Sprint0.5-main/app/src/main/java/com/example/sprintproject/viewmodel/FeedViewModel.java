package com.example.sprintproject.viewmodel;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.filter.IssueFilter;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.model.IssueRepository;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class FeedViewModel extends ViewModel {
    public static final int SORT_MOST_RECENT = 0;
    public static final int SORT_HIGHEST_PRIORITY = 1;
    public static final int SORT_MOST_RECENTLY_UPDATED = 2;
    public static final int SORT_MOST_UPVOTED = 3;
    public static final String WATCHED_ISSUES = "Watched Issues";
    private static final Timestamp EARLIEST_TIMESTAMP = new Timestamp(0, 0);

    private final IssueRepository issueRepository;
    private final MutableLiveData<List<IssueModel>> issueList;
    private final MutableLiveData<String> errorMsg;
    private List<IssueModel> allIssues;
    private String selectedCategory = IssueFilter.ALL_ISSUES;
    private int selectedSort = SORT_MOST_RECENT;

    public FeedViewModel() {
        issueRepository = new IssueRepository();
        issueList = new MutableLiveData<>();
        errorMsg = new MutableLiveData<>();
        allIssues = new ArrayList<>();
    }

    public LiveData<List<IssueModel>> getIssueList() {
        return issueList;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public void loadIssues() {
        issueRepository.getIssues(
                querySnapshot -> {
                    List<IssueModel> issues = new ArrayList<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        IssueModel issue = doc.toObject(IssueModel.class);
                        if (issue != null) {
                            issue.setDocumentId(doc.getId());
                            issues.add(issue);
                        }
                    }
                    allIssues = issues;
                    applyFilterAndSort();
                },
                e -> {
                    errorMsg.setValue("Failed to load issues: " + e.getMessage());
                }
        );
    }

    public void filterByCategory(String selectedCategory) {
        this.selectedCategory = selectedCategory;
        applyFilterAndSort();
    }

    public void sortByOption(int selectedSort) {
        this.selectedSort = selectedSort;
        applyFilterAndSort();
    }

    private void applyFilterAndSort() {
        String userName = UserAccountModel.getInstance().getUsername();
        String userId = UserAccountModel.getInstance().getUserId();
        IssueFilter filter = IssueFilter.getFilteredCategory(this.selectedCategory, userName, userId);
        List<IssueModel> filtered = filter.filter(allIssues);
        if (filtered == null) {
            filtered = new ArrayList<>();
        }

        sortIssues(filtered);
        issueList.setValue(filtered);
    }

    private void sortIssues(List<IssueModel> issues) {
        if (issues == null || issues.isEmpty()) {
            return;
        }

        Comparator<IssueModel> comparator;
        if (selectedSort == SORT_HIGHEST_PRIORITY) {
            comparator = Comparator.comparingInt(this::priorityRank)
                    .thenComparing(this::getCreatedAtSafe, Comparator.reverseOrder());
        } else if (selectedSort == SORT_MOST_RECENTLY_UPDATED) {
            comparator = Comparator.comparing(this::getLastUpdatedSafe, Comparator.reverseOrder());
        } else if (selectedSort == SORT_MOST_UPVOTED) {
            comparator = Comparator.comparingInt(IssueModel::getUpvoteCount)
                    .reversed()
                    .thenComparing(this::getLastUpdatedSafe, Comparator.reverseOrder());
        } else {
            comparator = Comparator.comparing(this::getCreatedAtSafe, Comparator.reverseOrder());
        }
        Collections.sort(issues, comparator);
    }

    private int priorityRank(IssueModel issue) {
        if (issue == null || issue.getPriority() == null) {
            return Integer.MAX_VALUE;
        }
        String priority = issue.getPriority().trim();
        if ("High".equalsIgnoreCase(priority)) {
            return 0;
        }
        if ("Medium".equalsIgnoreCase(priority)) {
            return 1;
        }
        if ("Low".equalsIgnoreCase(priority)) {
            return 2;
        }
        return 3;
    }

    private Timestamp getCreatedAtSafe(IssueModel issue) {
        if (issue == null || issue.getTimestamp() == null) {
            return EARLIEST_TIMESTAMP;
        }
        return issue.getTimestamp();
    }

    private Timestamp getLastUpdatedSafe(IssueModel issue) {
        if (issue == null) {
            return EARLIEST_TIMESTAMP;
        }
        Timestamp lastUpdated = issue.getLastUpdated();
        if (lastUpdated != null) {
            return lastUpdated;
        }
        return getCreatedAtSafe(issue);
    }
}
