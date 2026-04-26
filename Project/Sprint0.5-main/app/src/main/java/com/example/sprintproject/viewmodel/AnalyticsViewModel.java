package com.example.sprintproject.viewmodel;
import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;


import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.util.LanguageHelper;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.data.BarEntry;
import com.google.firebase.database.core.utilities.Tree;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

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
    public void loadIssues(Context context) {
        issueRepository.getIssues(
                querySnapshot -> buildMaps(querySnapshot, context),
                e -> errorMsg.setValue("Failed to load issues: " + e.getMessage())
        );
    }

    private void buildMaps(QuerySnapshot querySnapshot, Context context) {
        Map<String, Integer> categoryMap = new HashMap<>();
        Map<String, Integer> priorityMap = new HashMap<>();
        TreeMap<Long, Integer> timeMap = new TreeMap<>();
        for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
            IssueModel issue = doc.toObject(IssueModel.class);
            if (issue == null) {
                continue;
            }
            mapPut(categoryMap, issue.getCategory());
            mapPut(priorityMap, issue.getPriority());
            timeMapPut(timeMap, doc);
        }
        categoryData.setValue(addPieEntries(categoryMap, context));
        statusData.setValue(addBarEntries(priorityMap));
        timeData.setValue(addLineEntries(timeMap));
    }
    private void mapPut(Map<String, Integer> map, String key) {
        if (key != null) {
            map.put(key, map.getOrDefault(key, 0) + 1);
        }
    }
    private void timeMapPut(TreeMap<Long, Integer> map, DocumentSnapshot doc) {
        if (doc.getTimestamp("timestamp") != null) {
            long date = doc.getTimestamp("timestamp").toDate().getTime() / 86400000;
            map.put(date, map.getOrDefault(date, 0) + 1);
        }
    }
    private List<PieEntry> addPieEntries(Map<String, Integer> map, Context context) {
        List<PieEntry> entries = new ArrayList<>();
        for (String key : map.keySet()) {
            String translated = LanguageHelper.getTranslatedCategory(context, key);
            entries.add(new PieEntry(map.get(key), translated));
        }
        return entries;
    }
    private List<BarEntry> addBarEntries(Map<String, Integer> map) {
        List<BarEntry> entries = new ArrayList<>();
        for (String key : map.keySet()) {
            entries.add(new BarEntry(priorityToFloat(key), map.get(key)));
        }
        return entries;
    }

    private float priorityToFloat(String priority) {
        switch(priority) {
            case "Low" :
                return 0;
            case "Medium" :
                return 1;
            case "High" :
                return 2;
            default :
                return -1;
        }
    }
    private List<Entry> addLineEntries(TreeMap<Long, Integer> map) {
        List<Entry> entries = new ArrayList<>();
        for (long key : map.keySet()) {
            entries.add(new Entry(key, map.get(key)));
        }
        return entries;
    }
}
