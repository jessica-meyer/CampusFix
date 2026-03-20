package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;
import com.google.firebase.auth.FirebaseAuth;

import java.util.Map;

public class CreateViewModel extends ViewModel {
    private final IssueRepository repository = new IssueRepository();

    private final MutableLiveData<Boolean> submissionSuccess = new MutableLiveData<>();

    public LiveData<Boolean> getSubmissionSuccess() {
        return submissionSuccess;
    }

    public void processSubmission(Map<String, Object> data) {
        data.put("timestamp", System.currentTimeMillis());
        data.put("status", "Open");
        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
        data.put("uid", uid);
        data.put("likes", 0);



        repository.addIssueToFirestore(data, task -> {
            if (task.isSuccessful()) {
                submissionSuccess.postValue(true);
            } else {
                submissionSuccess.postValue(false);
            }
        });
    }
}
