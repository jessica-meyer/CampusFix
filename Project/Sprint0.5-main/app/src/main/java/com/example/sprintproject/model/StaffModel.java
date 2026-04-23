package com.example.sprintproject.model;

import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StaffModel {
    private final IssueRepository issueRepository;
    private final AuthenticationModel authenticationModel;

    public StaffModel() {
        issueRepository = new IssueRepository();
        authenticationModel = AuthenticationModel.getInstance();
    }
    public void startListeningForIssues(OnIssuesChangedListener listener) {
        issueRepository.listenForIssues((querySnapshot, error) -> {
            if (error != null) {
                listener.onFailure(error);
                return;
            }

            List<IssueModel> issues = new ArrayList<>();
            if (querySnapshot != null) {
                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    IssueModel issue = doc.toObject(IssueModel.class);
                    if (issue != null) {
                        issue.setDocumentId(doc.getId());
                        issues.add(issue);
                    }
                }
            }
            listener.onSuccess(issues);
        });
    }

    public void stopListeningForIssues() {
        issueRepository.removeIssuesListener();
    }

    public void loadStaffMembers(OnStaffMembersLoadedListener listener) {
        authenticationModel.loadStaffMembers(listener::onSuccess);
    }

    public interface OnIssuesChangedListener {
        void onSuccess(List<IssueModel> issues);
        void onFailure(Exception e);
    }

    public interface OnStaffMembersLoadedListener {
        void onSuccess(List<UserAccountModel> staffMembers);
    }

}
