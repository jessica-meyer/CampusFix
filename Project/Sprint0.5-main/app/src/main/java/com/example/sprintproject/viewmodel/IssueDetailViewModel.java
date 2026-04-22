package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.List;

public class IssueDetailViewModel extends ViewModel {
    private final IssueRepository issueRepository;
    private final MutableLiveData<List<UpdateModel>> updateList = new MutableLiveData<>();
    private final MutableLiveData<String> submitResults = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    public IssueDetailViewModel() {
        issueRepository = new IssueRepository();
    }

    public LiveData<List<UpdateModel>> getUpdateList() {
        return updateList;
    }

    public LiveData<String> getSubmitResults() {
        return submitResults;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    private final MutableLiveData<String> updateResult = new MutableLiveData<>();

    public LiveData<String> getUpdateResult() {
        return updateResult;
    }

    public void startListeningForUpdates(String issueId) {
        issueRepository.getIssueUpdates(issueId, querySnapshot -> {
            if (querySnapshot != null) {
                List<UpdateModel> updates = querySnapshot.toObjects(UpdateModel.class);
                updateList.setValue(updates);
            }
        }, e -> {
            // Handle error
        });
    }

    public boolean addComment(String issueId, String text, UserAccountModel user) {
        if (text == null || text.trim().isEmpty()) {
            errorMsg.setValue("Comment cannot be empty");
            return false;
        }

        UpdateModel comment = new UpdateModel(
                user.getUsername(),
                text,
                UpdateModel.UpdateType.COMMENT
        );

        issueRepository.addUpdate(issueId, comment,
                unused -> { },
                e -> errorMsg.setValue("Failed to add comment: " + e.getMessage())
        );

        return true;
    }

    public boolean addStaffNote(String issueId, String text, UserAccountModel user) {
        if (!user.isAdmin()) {
            errorMsg.setValue("Only staff can add staff notes.");
            return false;
        }
        if (text == null || text.trim().isEmpty()) {
            errorMsg.setValue("Staff note cannot be empty.");
            return false;
        }

        UpdateModel staffNote = new UpdateModel(
                user.getUsername(),
                text,
                UpdateModel.UpdateType.STAFF_NOTE
        );

        issueRepository.addUpdate(issueId, staffNote,
                unused -> { },
                e -> errorMsg.setValue("Failed to add staff note: " + e.getMessage())
        );

        return true;
    }

    public boolean changeStatus(IssueModel issue,
                                boolean changeStatus, UserAccountModel user) {
        if (!user.isAdmin() || !changeStatus) {
            return false;
        }

        IssueStatus current = IssueStatus.fromDisplayName(issue.getStatus());
        IssueStatus next = current.getNext();

        if (next == null) {
            return false;
        } else if (!current.canTransitionTo(next)) {
            return false;
        }

        issueRepository.updateIssueStatus(
                issue.getDocumentId(),
                next, user.getUsername(),
                unused -> { },
                e -> submitResults.setValue("Failed to change status: " + e.getMessage())
        );

        return true;
    }

    public void applyStaffUpdate(String issueId,
                                 String currentStatus,
                                 String newStatus,
                                 String assignedStaff,
                                 String staffNote,
                                 UserAccountModel user) {
        if (!user.isAdmin()) {
            errorMsg.setValue("Only staff can update issues.");
            return;
        }

        IssueStatus current = IssueStatus.fromDisplayName(currentStatus);
        IssueStatus next = current.getNext();

        boolean validTransition =
                newStatus.equals(current.getDisplayName())
                        || (next != null && newStatus.equals(next.getDisplayName()));

        if (!validTransition) {
            errorMsg.setValue("Issue status can only stay the same or move to the next stage.");
            return;
        }

        IssueRepository.StaffUpdateRequest request =
                new IssueRepository.StaffUpdateRequest(
                        issueId,
                        current.getDisplayName(),
                        newStatus,
                        assignedStaff,
                        staffNote,
                        user.getUsername()
                );

        issueRepository.applyStaffUpdate(
                request,
                unused -> updateResult.setValue("Issue updated."),
                e -> errorMsg.setValue("Failed to update issue: " + e.getMessage())
        );
    }

    public void submitUpdate(IssueModel issue, String comment,
                             String staffNote, boolean canChangeStatus) {
        UserAccountModel user = UserAccountModel.getInstance();
        String issueId = issue.getDocumentId();

        boolean commentAdded = addComment(issueId, comment, user);
        boolean noteAdded = addStaffNote(issueId, staffNote, user);
        boolean statusChanged = changeStatus(issue, canChangeStatus, user);

        if (commentAdded || noteAdded || statusChanged) {
            submitResults.setValue("Update submitted");
        } else {
            submitResults.setValue("Nothing to submit");
        }
    }
}
