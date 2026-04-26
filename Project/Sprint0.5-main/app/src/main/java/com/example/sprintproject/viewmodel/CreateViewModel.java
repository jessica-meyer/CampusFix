package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueStatus;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

public class CreateViewModel extends ViewModel {
    private final IssueRepository repository = new IssueRepository();

    private final MutableLiveData<Boolean> submissionSuccess = new MutableLiveData<>();

    public LiveData<Boolean> getSubmissionSuccess() {
        return submissionSuccess;
    }

    public void processSubmission(Map<String, Object> data) {
        data.put("timestamp", FieldValue.serverTimestamp());
        data.put("lastUpdated", FieldValue.serverTimestamp());
        data.put("status", IssueStatus.SUBMITTED.getDisplayName());
        data.put("upvoteCount", 0L);
        data.put("upvoters", new HashMap<String, String>());
        data.put("archived", false);

        repository.addIssueToFirestore(data, task -> {
            if (task.isSuccessful()) {
                submissionSuccess.postValue(true);
            } else {
                submissionSuccess.postValue(false);
            }
        });
    }
}
