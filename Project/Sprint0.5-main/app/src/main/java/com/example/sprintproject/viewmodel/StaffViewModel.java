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
    private final MutableLiveData<List<IssueModel>> issueList = new MutableLiveData<>(
            new ArrayList<>());
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    public StaffViewModel() {
        staffModel = new StaffModel();
    }

    public LiveData<List<IssueModel>> getIssueList() {
        return issueList;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public void startListening() {
        staffModel.startListeningForIssues(new StaffModel.OnIssuesChangedListener() {
            @Override
            public void onSuccess(List<IssueModel> issues) {
                issueList.setValue(issues);
            }

            @Override
            public void onFailure(Exception e) {
                errorMsg.setValue("Failed to load staff issues: " + e.getMessage());
            }
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        staffModel.stopListeningForIssues();
    }
}