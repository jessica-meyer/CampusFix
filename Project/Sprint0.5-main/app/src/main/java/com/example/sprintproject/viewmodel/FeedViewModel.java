package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.filter.IssueFilter;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.model.IssueRepository;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class FeedViewModel extends ViewModel {
    private final IssueRepository issueRepository;
    private final MutableLiveData<List<IssueModel>> issueList;
    private final MutableLiveData<String> errorMsg;
    private List<IssueModel> allIssues;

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
                    issueList.setValue(issues);
                },
                e -> {
                    errorMsg.setValue("Failed to load issues: " + e.getMessage());
                }
        );
    }

    public void filterByCategory(String selectedCategory) {
        String userName = UserAccountModel.getInstance().getUsername();
        IssueFilter filter = IssueFilter.getFilteredCategory(selectedCategory, userName);

        issueList.setValue(filter.filter(allIssues));
    }
}
