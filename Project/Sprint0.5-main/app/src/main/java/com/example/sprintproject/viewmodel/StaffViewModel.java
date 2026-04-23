package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.StaffModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.ArrayList;
import java.util.List;

public class StaffViewModel extends ViewModel {
    private final StaffModel staffModel;
    private final MutableLiveData<List<IssueModel>> issueList = new MutableLiveData<>(
            new ArrayList<>());
    private final MutableLiveData<List<UserAccountModel>> staffMembers = new MutableLiveData<>(
            new ArrayList<>());
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();
    private final List<IssueModel> allIssues = new ArrayList<>();
    private boolean showAssignedToMeOnly;

    public StaffViewModel() {
        staffModel = new StaffModel();
    }

    public LiveData<List<IssueModel>> getIssueList() {
        return issueList;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public LiveData<List<UserAccountModel>> getStaffMembers() {
        return staffMembers;
    }

    public void startListening() {
        staffModel.startListeningForIssues(new StaffModel.OnIssuesChangedListener() {
            @Override
            public void onSuccess(List<IssueModel> issues) {
                allIssues.clear();
                allIssues.addAll(issues);
                applyIssueFilter();
            }

            @Override
            public void onFailure(Exception e) {
                errorMsg.setValue("Failed to load staff issues: " + e.getMessage());
            }
        });

        staffModel.loadStaffMembers(staffMembers::setValue);
    }

    public void setShowAssignedToMeOnly(boolean showAssignedToMeOnly) {
        this.showAssignedToMeOnly = showAssignedToMeOnly;
        applyIssueFilter();
    }

    private void applyIssueFilter() {
        if (!showAssignedToMeOnly) {
            issueList.setValue(new ArrayList<>(allIssues));
            return;
        }

        String currentUserId = UserAccountModel.getInstance().getUserId();
        List<IssueModel> filteredIssues = new ArrayList<>();

        for (IssueModel issue : allIssues) {
            if (currentUserId != null && currentUserId.equals(issue.getAssignedStaffId())) {
                filteredIssues.add(issue);
            }
        }

        issueList.setValue(filteredIssues);
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        staffModel.stopListeningForIssues();
    }
}
