package com.example.sprintproject.viewmodel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueModel;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class AnalyticsViewModel extends ViewModel {
    private final IssueRepository issueRepository = new IssueRepository();
    private final MutableLiveData<List<PieEntry>> categoryData = new MutableLiveData<>();
    private final MutableLiveData<List<BarEntry>> statusData = new MutableLiveData<>();
    private final MutableLiveData<List<Entry>> timeData = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    public LiveData<List<PieEntry>> getCategoryData() {
        return categoryData;
    }
    public LiveData<List<BarEntry>> getStatusData() {
        return statusData;
    }
    public LiveData<List<Entry>> getTimeData() {
        return timeData;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    @SuppressWarnings("checkstyle:Indentation")
    public void loadIssues() {
        issueRepository.getIssues(
                querySnapshot -> {
                    Map<String, Integer> categoryMap = new HashMap<>();
                    Map<String, Integer> priorityMap = new HashMap<>();
                    TreeMap<Long, Integer> timeMap = new TreeMap<>();
                    for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                        IssueModel issue = doc.toObject(IssueModel.class);
                        if (issue == null) {
                            continue;
                        }
                        if (issue.getCategory() != null) {
                            String category = issue.getCategory();
                            categoryMap.put(category, categoryMap.getOrDefault(category, 0) + 1);
                        }
                        if (issue.getPriority() != null) {
                            String priority = issue.getPriority();
                            priorityMap.put(priority, priorityMap.getOrDefault(priority, 0) + 1);
                        }
                        if (doc.getTimestamp("timestamp") != null) {
                            long date = doc.getTimestamp("timestamp").toDate().getTime() / 86400000;
                            timeMap.put(date, timeMap.getOrDefault(date, 0) + 1);
                        }
                    }
                    List<PieEntry> pieEntries = new ArrayList<>();
                    for (String key : categoryMap.keySet()) {
                        pieEntries.add(new PieEntry(categoryMap.get(key), key));
                    }
                    categoryData.setValue(pieEntries);
                    List<BarEntry> barEntries = new ArrayList<>();
                    for (String key : priorityMap.keySet()) {
                        float keyFloat = 0;
                        switch (key) {
                        case "Low":
                            keyFloat = 0;
                            break;
                        case "Medium":
                            keyFloat = 1;
                            break;
                        case "High":
                            keyFloat = 2;
                            break;

                        default:
                            break;
                        }
                        barEntries.add(new BarEntry(keyFloat, priorityMap.get(key)));
                    }
                    statusData.setValue(barEntries);
                    List<Entry> lineEntries = new ArrayList<>();
                    int i = 0;
                    for (long key : timeMap.keySet()) {
                        lineEntries.add(new Entry(key, timeMap.get(key)));
                        i++;
                    }
                    timeData.setValue(lineEntries);
                },
                e -> {
                    errorMsg.setValue("Failed to load issues: " + e.getMessage());
                }
        );
    }


}
