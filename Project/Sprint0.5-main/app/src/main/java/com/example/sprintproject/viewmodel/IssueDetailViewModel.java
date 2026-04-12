package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.List;

public class IssueDetailViewModel extends ViewModel {
    private final IssueRepository issueRepository;
    private final MutableLiveData<List<UpdateModel>> updateList = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isStaff = new MutableLiveData<>();

    public IssueDetailViewModel() {
        issueRepository = new IssueRepository();
        checkStaffStatus();
    }

    public LiveData<List<UpdateModel>> getUpdateList() {
        return updateList;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public LiveData<Boolean> getIsStaff() {
        return isStaff;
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

    public void addComment(String issueId, String text) {
        UpdateModel comment = new UpdateModel(
                UserAccountModel.getInstance().getUsername(),
                text,
                UpdateModel.UpdateType.COMMENT
        );
        issueRepository.addUpdateToFirestore(issueId, comment);
    }

    public void addStaffNotes(String issueId, String text) {
        if (Boolean.TRUE.equals(isStaff.getValue())) {
            UpdateModel note = new UpdateModel(
                    UserAccountModel.getInstance().getUsername(),
                    text,
                    UpdateModel.UpdateType.STAFF_NOTE
            );
            issueRepository.addUpdateToFirestore(issueId, note);
        } else {
            errorMsg.setValue("Only staff can add staff notes.");
        }
    }

    public void changeStatus(String issueId, String newStatus) {
        String username = UserAccountModel.getInstance().getUsername();

        if (Boolean.TRUE.equals(isStaff.getValue())) {
            issueRepository.changeIssueStatus(issueId, newStatus, username, e -> {
                errorMsg.setValue("Failed to change status: " + e.getMessage());
            });
        } else {
            errorMsg.setValue("Only staff can change the status of an issue.");
        }
    }
    public void applyStaffUpdate(String issueId,
                                 String currentStatus,
                                 String newStatus,
                                 String assignedStaff,
                                 String staffNote) {
        if (!Boolean.TRUE.equals(isStaff.getValue())) {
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
                        UserAccountModel.getInstance().getUsername()
                );

        issueRepository.applyStaffUpdate(
                request,
                unused -> updateResult.setValue("Issue updated."),
                e -> errorMsg.setValue("Failed to update issue: " + e.getMessage())
        );
    }

    private void checkStaffStatus() {
        isStaff.setValue(UserAccountModel.getInstance().isAdmin());
    }


}
