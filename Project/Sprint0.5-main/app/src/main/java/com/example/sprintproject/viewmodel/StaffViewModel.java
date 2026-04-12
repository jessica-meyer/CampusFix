package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.StaffModel;

import java.util.ArrayList;
import java.util.List;

public class StaffViewModel extends ViewModel {
    private final StaffModel staffModel;
    private final MutableLiveData<List<IssueModel>> issueList;
    private final MutableLiveData<String> errorMsg;
    private List<IssueModel> allIssues;

    public StaffViewModel() {
        staffModel = new StaffModel();
        issueList = new MutableLiveData<>(new ArrayList<>());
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
        staffModel.getAllIssues(new StaffModel.OnIssuesLoadedListener() {
            @Override
            public void onSuccess(List<IssueModel> issues) {
                allIssues = issues;
                issueList.setValue(issues);
            }

            @Override
            public void onFailure(Exception e) {
                errorMsg.setValue("Failed to load staff issues: " + e.getMessage());
            }
        });
    }

    public void refreshIssues() {
        loadIssues();
    }

    public List<IssueModel> getAllIssuesSnapshot() {
        return allIssues;
    }
}