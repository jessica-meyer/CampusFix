package com.example.sprintproject.viewmodel;

import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;

import java.util.Map;

public class CreateViewModel extends ViewModel {
    private final IssueRepository repository = new IssueRepository();

    public void processSubmission(Map<String, Object> data) {
        data.put("timestamp", System.currentTimeMillis());
        data.put("status", "Open");

        repository.addIssueToFirestore(data, task -> {
            if (task.isSuccessful()) {
                // Handle success
            } else {
                // Handle failure
            }
        });
    }
}
