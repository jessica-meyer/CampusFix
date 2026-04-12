package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.example.sprintproject.model.IssueStatus;

import java.util.Map;

public class IssueRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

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
        db.collection("issues").document(issueId).collection("updates")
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
                UpdateModel.UpdateType.STATUS_CHANGES
        );

        batch.set(historyRef, historyEntry);

        batch.commit().addOnFailureListener(onFailure);
    }
    public void updateIssueStatus(String issueId, IssueStatus newStatus,
                                  OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        db.collection("issues")
                .document(issueId)
                .update("status", newStatus.getDisplayName())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void addUpdate(UpdateModel updateModel, OnSuccessListener<Void> onSucess,
                          OnFailureListener onFailure) {
        db.collection("issues")
                .document(updateModel.getIssueId())
                .collection("updates")
                .document()
                .set(updateModel)
                .addOnSuccessListener(onSucess)
                .addOnFailureListener(onFailure);
    }
}
