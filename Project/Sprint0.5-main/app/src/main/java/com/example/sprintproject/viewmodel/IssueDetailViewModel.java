package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;
import com.google.firebase.firestore.QuerySnapshot;

public class IssueDetailViewModel extends ViewModel {
    private final IssueRepository issueRepository;
    private final MutableLiveData<QuerySnapshot> updateList = new MutableLiveData<QuerySnapshot>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isStaff = new MutableLiveData<>();

    public IssueDetailViewModel() {
        issueRepository = new IssueRepository();
        checkStaffStatus();
    }

    public LiveData<QuerySnapshot> getUpdateList() {
        return updateList;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public LiveData<Boolean> getIsStaff() {
        return isStaff;
    }

    public void startListeningForUpdates(String issueId) {
        issueRepository.getIssueUpdates(issueId,
                updates -> {
                    updateList.setValue(updates);
                },
                e -> {
                    errorMsg.setValue("Failed to load updates: " + e.getMessage());
                }
        );
    }

    public void addComment(String issueId, String text) {
        UpdateModel comment = new UpdateModel(
                UserAccountModel.getInstance().getUsername(),
                text,
                UpdateModel.UpdateType.COMMENTS
        );
        issueRepository.addUpdateToFirestore(issueId, comment);
    }

    public void addStaffNotes(String issueId, String text) {
        if(Boolean.TRUE.equals(isStaff.getValue())) {
            UpdateModel note = new UpdateModel(
                    UserAccountModel.getInstance().getUsername(),
                    text,
                    UpdateModel.UpdateType.STAFF_NOTES
            );
            issueRepository.addUpdateToFirestore(issueId, note);
        } else {
            errorMsg.setValue("Only staff can add staff notes.");
        }
    }

    public void changeStatus(String issueId, String newStatus) {
        String username = UserAccountModel.getInstance().getUsername();

        if(Boolean.TRUE.equals(isStaff.getValue())) {
            issueRepository.changeIssueStatus(issueId, newStatus, username, e -> {
                errorMsg.setValue("Failed to change status: " + e.getMessage());
            });
        } else {
            errorMsg.setValue("Only staff can change the status of an issue.");
        }
    }

    private void checkStaffStatus() {
        String role = String.valueOf(UserAccountModel.getInstance().isAdmin());
        isStaff.setValue("admin".equalsIgnoreCase(role));
    }


}
