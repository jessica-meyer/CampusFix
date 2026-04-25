package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Map;

public class IssueRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ListenerRegistration issuesListener;
    private static final String ISSUES = "issues";
    private static final String UPDATES = "updates";
    private static final String STATUS = "status";

    public void listenForIssues(EventListener<QuerySnapshot> listener) {
        removeIssuesListener();
        issuesListener = db.collection(ISSUES)
                .addSnapshotListener(listener);
    }

    public void removeIssuesListener() {
        if (issuesListener != null) {
            issuesListener.remove();
            issuesListener = null;
        }
    }

    public void addIssueToFirestore(Map<String, Object> issueData,
                                    OnCompleteListener<Void> listener) {
        db.collection(ISSUES)
                .document()
                .set(issueData)
                .addOnCompleteListener(listener);
    }

    public void getIssues(OnSuccessListener<QuerySnapshot> onSuccess,
                          OnFailureListener onFailure) {
        db.collection(ISSUES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        onFailure.onFailure(e);
                        return;
                    }
                    if (querySnapshot != null) {
                        onSuccess.onSuccess(querySnapshot);
                    }
                });
    }

    public void getIssueUpdates(String issueId, OnSuccessListener<QuerySnapshot> onSuccess,
                                OnFailureListener onFailure) {
        db.collection(ISSUES)
                .document(issueId)
                .collection(UPDATES)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((querySnapshot, e) -> {
                    if (e != null) {
                        onFailure.onFailure(e);
                        return;
                    }
                    if (querySnapshot != null) {
                        onSuccess.onSuccess(querySnapshot);
                    }
                });
    }

    public void addUpdateToFirestore(String issueId, UpdateModel update) {
        db.collection(ISSUES).document(issueId)
                .collection(UPDATES)
                .add(update);
    }

    public void changeIssueStatus(String issueId, String newStatus, String staffName,
                                  OnFailureListener onFailure) {
        com.google.firebase.firestore.WriteBatch batch = db.batch();

        com.google.firebase.firestore.DocumentReference issueRef =
                db.collection(ISSUES).document(issueId);
        batch.update(issueRef, STATUS, newStatus);

        com.google.firebase.firestore.DocumentReference historyRef =
                issueRef.collection(UPDATES).document();

        UpdateModel historyEntry = new UpdateModel(
                staffName,
                "Status changed to: " + newStatus,
                UpdateModel.UpdateType.STATUS_CHANGE
        );

        batch.set(historyRef, historyEntry);

        batch.commit().addOnFailureListener(onFailure);
    }
    public void updateIssueStatus(String issueId, IssueStatus newStatus, String author,
                                  OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        db.collection(ISSUES)
                .document(issueId)
                .update(STATUS, newStatus.getDisplayName())
                .addOnSuccessListener(unused -> {
                    UpdateModel statusChange = new UpdateModel(
                            author,
                            "Status changed to " + newStatus.getDisplayName(),
                            UpdateModel.UpdateType.STATUS_CHANGE
                    );
                    addUpdate(issueId, statusChange, onSuccess, onFailure);
                })
                .addOnFailureListener(onFailure);
    }

    public void updateAssignedStaff(String issueId,
                                    String assignedStaffId,
                                    String assignedStaffName,
                                    OnSuccessListener<Void> onSuccess,
                                    OnFailureListener onFailure) {
        Map<String, Object> issueFields = new HashMap<>();
        issueFields.put("assignedStaffId", assignedStaffId == null ? "" : assignedStaffId);
        issueFields.put("assignedStaff", assignedStaffName == null ? "" : assignedStaffName);

        db.collection(ISSUES)
                .document(issueId)
                .update(issueFields)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateStaffUpdate(String issueId,
                                  String staffUpdate,
                                  OnSuccessListener<Void> onSuccess,
                                  OnFailureListener onFailure) {
        db.collection(ISSUES)
                .document(issueId)
                .update("staffUpdate", staffUpdate == null ? "" : staffUpdate)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void addUpdate(String issueId, UpdateModel updateModel,
                          OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        db.collection(ISSUES)
                .document(issueId)
                .collection(UPDATES)
                .document()
                .set(updateModel)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }
}
