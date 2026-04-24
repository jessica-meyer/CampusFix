package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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

    public Task<Void> addUpdateTask(String issueId, UpdateModel update) {
        return db.collection(ISSUES)
                .document(issueId)
                .collection(UPDATES)
                .add(update)
                .continueWith(task -> null);
    }

    public void applyStaffUpdate(StaffUpdateRequest request,
                                 OnSuccessListener<Void> onSuccess,
                                 OnFailureListener onFailure) {

        String trimmedAssignedStaff = request.getAssignedStaff() == null
                ? "" : request.getAssignedStaff().trim();
        String trimmedStaffUpdate = request.getStaffUpdate() == null
                ? "" : request.getStaffUpdate().trim();

        Map<String, Object> issueFields = new HashMap<>();
        issueFields.put(STATUS, request.getNewStatus());
        issueFields.put("assignedStaff", trimmedAssignedStaff);
        issueFields.put("staffUpdate", trimmedStaffUpdate);

        db.collection(ISSUES)
                .document(request.getIssueId())
                .update(issueFields)
                .addOnSuccessListener(unused -> {
                    List<Task<?>> tasks = new ArrayList<>();

                    if (request.getOldStatus() != null
                            && !request.getOldStatus().equals(request.getNewStatus())) {
                        UpdateModel statusChange = new UpdateModel(
                                request.getAuthor(),
                                "Status changed from " + request.getOldStatus()
                                        + " to " + request.getNewStatus(),
                                UpdateModel.UpdateType.STATUS_CHANGE
                        );
                        tasks.add(addUpdateTask(request.getIssueId(), statusChange));
                    }

                    if (!trimmedAssignedStaff.isEmpty()) {
                        UpdateModel assignmentNote = new UpdateModel(
                                request.getAuthor(),
                                "Assigned staff changed to " + trimmedAssignedStaff,
                                UpdateModel.UpdateType.STAFF_NOTE
                        );
                        tasks.add(addUpdateTask(request.getIssueId(), assignmentNote));
                    }

                    if (!trimmedStaffUpdate.isEmpty()) {
                        UpdateModel note = new UpdateModel(
                                request.getAuthor(),
                                trimmedStaffUpdate,
                                UpdateModel.UpdateType.STAFF_NOTE
                        );
                        tasks.add(addUpdateTask(request.getIssueId(), note));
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
    public static class StaffUpdateRequest {
        private final String issueId;
        private final String oldStatus;
        private final String newStatus;
        private final String assignedStaff;
        private final String staffUpdate;
        private final String author;

        public StaffUpdateRequest(String issueId, String oldStatus, String newStatus,
                                  String assignedStaff, String staffUpdate, String author) {
            this.issueId = issueId;
            this.oldStatus = oldStatus;
            this.newStatus = newStatus;
            this.assignedStaff = assignedStaff;
            this.staffUpdate = staffUpdate;
            this.author = author;
        }

        public String getIssueId() {
            return issueId;
        }
        public String getOldStatus() {
            return oldStatus;
        }
        public String getNewStatus() {
            return newStatus;
        }
        public String getAssignedStaff() {
            return assignedStaff;
        }
        public String getStaffUpdate() {
            return staffUpdate;
        }
        public String getAuthor() {
            return author;
        }
    }
}
