package com.example.sprintproject.model;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StaffModel {
    private final IssueRepository issueRepository;

    public interface OnIssuesLoadedListener {
        void onSuccess(List<IssueModel> issues);
        void onFailure(Exception e);
    }

    public StaffModel() {
        issueRepository = new IssueRepository();
    }

    public void getAllIssues(OnIssuesLoadedListener listener) {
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
                    listener.onSuccess(issues);
                },
                listener::onFailure
        );
    }
}