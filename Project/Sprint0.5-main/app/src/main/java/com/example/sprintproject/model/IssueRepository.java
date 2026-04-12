package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import java.util.Map;

public class IssueRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private ListenerRegistration issuesListener;

    public void listenForIssues(EventListener<QuerySnapshot> listener) {
        removeIssuesListener();
        issuesListener = db.collection("issues")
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
        db.collection("issues")
                .document()
                .set(issueData)
                .addOnCompleteListener(listener);
    }

    public void getIssues(OnSuccessListener<QuerySnapshot> onSuccess,
                          OnFailureListener onFailure) {
        db.collection("issues")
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
        db.collection("issues")
                .document(issueId)
                .collection("updates")
                .orderBy("timestamp", Query.Direction.ASCENDING)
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
        db.collection("issues").document(issueId)
                .collection("updates")
                .add(update);
    }

    public void changeIssueStatus(String issueId, String newStatus, String staffName, OnFailureListener onFailure) {
        com.google.firebase.firestore.WriteBatch batch = db.batch();

        com.google.firebase.firestore.DocumentReference issueRef =
                db.collection("issues").document(issueId);
        batch.update(issueRef, "status", newStatus);

        com.google.firebase.firestore.DocumentReference historyRef =
                issueRef.collection("updates").document();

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
        db.collection("issues")
                .document(issueId)
                .update("status", newStatus.getDisplayName())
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

    public void addUpdate(String issueId, UpdateModel updateModel,
                          OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        db.collection("issues")
                .document(issueId)
                .collection("updates")
                .document()
                .set(updateModel)
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    private Task<Void> addUpdateTask(String issueId, UpdateModel update) {
        return db.collection("issues")
                .document(issueId)
                .collection("updates")
                .add(update)
                .continueWith(task -> null);
    }

    public void applyStaffUpdate(String issueId,
                                 String oldStatus,
                                 String newStatus,
                                 String assignedStaff,
                                 String staffUpdate,
                                 String author,
                                 OnSuccessListener<Void> onSuccess,
                                 OnFailureListener onFailure) {

        String trimmedAssignedStaff = assignedStaff == null ? "" : assignedStaff.trim();
        String trimmedStaffUpdate = staffUpdate == null ? "" : staffUpdate.trim();

        Map<String, Object> issueFields = new HashMap<>();
        issueFields.put("status", newStatus);
        issueFields.put("assignedStaff", trimmedAssignedStaff);
        issueFields.put("staffUpdate", trimmedStaffUpdate);

        db.collection("issues")
                .document(issueId)
                .update(issueFields)
                .addOnSuccessListener(unused -> {
                    List<Task<?>> tasks = new ArrayList<>();

                    if (oldStatus != null && !oldStatus.equals(newStatus)) {
                        UpdateModel statusChange = new UpdateModel(
                                author,
                                "Status changed from " + oldStatus + " to " + newStatus,
                                UpdateModel.UpdateType.STATUS_CHANGE
                        );
                        tasks.add(addUpdateTask(issueId, statusChange));
                    }

                    if (!trimmedAssignedStaff.isEmpty()) {
                        UpdateModel assignmentNote = new UpdateModel(
                                author,
                                "Assigned staff changed to " + trimmedAssignedStaff,
                                UpdateModel.UpdateType.STAFF_NOTE
                        );
                        tasks.add(addUpdateTask(issueId, assignmentNote));
                    }

                    if (!trimmedStaffUpdate.isEmpty()) {
                        UpdateModel note = new UpdateModel(
                                author,
                                trimmedStaffUpdate,
                                UpdateModel.UpdateType.STAFF_NOTE
                        );
                        tasks.add(addUpdateTask(issueId, note));
                    }

                    if (tasks.isEmpty()) {
                        onSuccess.onSuccess(null);
                        return;
                    }

                    Tasks.whenAllComplete(tasks)
                            .addOnSuccessListener(results -> onSuccess.onSuccess(null))
                            .addOnFailureListener(onFailure);
                })
                .addOnFailureListener(onFailure);
    }
}
