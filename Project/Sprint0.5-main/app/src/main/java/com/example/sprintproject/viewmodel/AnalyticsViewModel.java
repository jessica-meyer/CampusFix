package com.example.sprintproject.viewmodel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueModel;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AnalyticsViewModel extends ViewModel {
    private final IssueRepository issueRepository = new IssueRepository();
    private final MutableLiveData<List<PieEntry>> categoryData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    public LiveData<List<PieEntry>> getCategoryData() {
        return categoryData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    public void loadIssues() {
        issueRepository.getIssues(
                querySnapshot -> {
                    Map<String, Integer> map = new HashMap<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        IssueModel issue = doc.toObject(IssueModel.class);
                        if (issue != null && issue.getCategory() != null) {
                            String category = issue.getCategory();
                            map.put(category, map.getOrDefault(category,0) + 1);
                        }
                    }
                    List<PieEntry> entries = new ArrayList<>();
                    for (String key : map.keySet()) {
                        entries.add(new PieEntry(map.get(key), key));
                    }
                    categoryData.setValue(entries);
                },
                e -> {
                    errorMsg.setValue("Failed to load issues: " + e.getMessage());
                }
        );
    }


}
