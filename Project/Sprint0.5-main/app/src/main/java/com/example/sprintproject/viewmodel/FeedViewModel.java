package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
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
    private  final MutableLiveData<String> submitResults = new MutableLiveData<>();

    public FeedViewModel() {
        issueRepository = new IssueRepository();
        issueList = new MutableLiveData<>();
        errorMsg = new MutableLiveData<>();
        allIssues = new ArrayList<>();
    }

    public LiveData<List<IssueModel>> getIssueList() {
        return issueList;
    }

    public LiveData<String> getSubmitResults() {
        return submitResults;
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
        if (selectedCategory == null || selectedCategory.equals("All Issues")) {
            issueList.setValue(allIssues);
            return;
        }

        if (selectedCategory.equals("Open Issues")) {
            List<IssueModel> filtered = new ArrayList<>();
            for (IssueModel issue : allIssues) {
                if ("Not Started".equals(issue.getStatus())) {
                    filtered.add(issue);
                }
            }
            issueList.setValue(filtered);
            return;
        }

        if (selectedCategory.equals("My Issues")) {
            List<IssueModel> filtered = new ArrayList<>();
            for (IssueModel issue : allIssues) {
                if (issue.getCreatorUserName().equals(
                        UserAccountModel.getInstance().getUsername())) {
                    filtered.add(issue);
                }
            }
            issueList.setValue(filtered);
            return;
        }

        List<IssueModel> filtered = new ArrayList<>();
        for (IssueModel issue : allIssues) {
            if (selectedCategory.equals(issue.getCategory())) {
                filtered.add(issue);
            }
        }
        issueList.setValue(filtered);
    }

    public void submitUpdate(IssueModel issue, String comment,
                             String staffNote, boolean changeStatus) {
        UserAccountModel user = UserAccountModel.getInstance();
        String issueId = issue.getDocumentId();

        boolean hasAnyAction = false;

        if (!comment.isEmpty()) {
            UpdateModel commentUpdate = new UpdateModel(user.getUsername(),
                    comment, UpdateModel.UpdateType.COMMENT);
            issueRepository.addUpdate(issueId, commentUpdate,
                    unused -> { },
                    e -> submitResults.setValue("Failed to add comment: " + e.getMessage())
            );
            hasAnyAction = true;
        }

        if (user.isAdmin() && !staffNote.isEmpty()) {
            UpdateModel noteUpdate = new UpdateModel(user.getUsername(),
                    staffNote, UpdateModel.UpdateType.STAFF_NOTE);
            issueRepository.addUpdate(issueId, noteUpdate,
                    unused -> { },
                    e -> submitResults.setValue("Failed to add staff note: " + e.getMessage())
            );
            hasAnyAction = true;
        }

        if (user.isAdmin() && changeStatus) {
            IssueStatus current = IssueStatus.fromDisplayName(issue.getStatus());
            IssueStatus next = current.getNext();
            if (next != null && current.canTransitionTo(next)) {
                issueRepository.updateIssueStatus(issueId, next, user.getUsername(),
                        unused -> { },
                        e -> submitResults.setValue("Failed to change status: " + e.getMessage())
                );
                hasAnyAction = true;
            }
        }

        if (hasAnyAction) {
            submitResults.setValue("Update submitted");
        } else {
            submitResults.setValue("Nothing to submit");
        }
    }
}
