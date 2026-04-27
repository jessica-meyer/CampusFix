package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.EventListener;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import android.util.Log;

public class IssueRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private ListenerRegistration issuesListener;
    private static final String ISSUES = "issues";
    private static final String UPDATES = "updates";
    private static final String DISCUSSIONS = "discussions";
    private static final String STATUS = "status";
    private static final String UPVOTE_COUNT = "upvoteCount";
    private static final String UPVOTERS = "upvoters";
    private static final String ARCHIVED = "archived";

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

    public ListenerRegistration listenForDiscussionMessages(String issueId,
                                                            int pageSize,
                                                            EventListener<QuerySnapshot> listener) {
        return db.collection(ISSUES)
                .document(issueId)
                .collection(DISCUSSIONS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize)
                .addSnapshotListener(listener);
    }

    public void getMoreDiscussionMessages(String issueId,
                                          DocumentSnapshot lastVisible,
                                          int pageSize,
                                          OnSuccessListener<QuerySnapshot> onSuccess,
                                          OnFailureListener onFailure) {
        Query query = db.collection(ISSUES)
                .document(issueId)
                .collection(DISCUSSIONS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(pageSize);

        if (lastVisible != null) {
            query = query.startAfter(lastVisible);
        }

        query.get()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void addDiscussionMessage(String issueId,
                                     DiscussionMessage message,
                                     OnSuccessListener<Void> onSuccess,
                                     OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        DocumentReference messageRef = issueRef.collection(DISCUSSIONS).document();

        Map<String, Object> payload = new HashMap<>();
        payload.put("authorId", message.getAuthorId());
        payload.put("authorName", message.getAuthorName());
        payload.put("authorRole", message.getAuthorRole());
        payload.put("content", message.getContent());
        payload.put("parentMessageId", message.getParentMessageId() == null
                ? "" : message.getParentMessageId().trim());
        payload.put("createdAt", FieldValue.serverTimestamp());
        payload.put("updatedAt", null);
        payload.put("edited", false);
        payload.put("deleted", false);

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.update(issueRef, "lastUpdated", FieldValue.serverTimestamp());
        batch.set(messageRef, payload);
        batch.commit()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void updateDiscussionMessage(String issueId,
                                        String messageId,
                                        String content,
                                        OnSuccessListener<Void> onSuccess,
                                        OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        DocumentReference messageRef = issueRef.collection(DISCUSSIONS).document(messageId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("content", content);
        updates.put("updatedAt", FieldValue.serverTimestamp());
        updates.put("edited", true);

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.update(issueRef, "lastUpdated", FieldValue.serverTimestamp());
        batch.update(messageRef, updates);
        batch.commit()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void softDeleteDiscussionMessage(String issueId,
                                            String messageId,
                                            OnSuccessListener<Void> onSuccess,
                                            OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        DocumentReference messageRef = issueRef.collection(DISCUSSIONS).document(messageId);

        Map<String, Object> updates = new HashMap<>();
        updates.put("content", "");
        updates.put("deleted", true);
        updates.put("updatedAt", FieldValue.serverTimestamp());

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.update(issueRef, "lastUpdated", FieldValue.serverTimestamp());
        batch.update(messageRef, updates);
        batch.commit()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public List<DiscussionMessage> mapDiscussionMessages(QuerySnapshot snapshot) {
        List<DiscussionMessage> messages = snapshot.toObjects(DiscussionMessage.class);
        List<DocumentSnapshot> docs = snapshot.getDocuments();
        for (int i = 0; i < docs.size() && i < messages.size(); i++) {
            messages.get(i).setDocumentId(docs.get(i).getId());
        }
        return messages;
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
        batch.update(issueRef, STATUS, newStatus, "lastUpdated", FieldValue.serverTimestamp());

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
                .update(STATUS, newStatus.getDisplayName(), "lastUpdated",
                        FieldValue.serverTimestamp())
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
        issueFields.put("lastUpdated", FieldValue.serverTimestamp());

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
                .update("staffUpdate", staffUpdate == null ? "" : staffUpdate,
                        "lastUpdated", FieldValue.serverTimestamp())
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void addUpdate(String issueId, UpdateModel updateModel,
                          OnSuccessListener<Void> onSuccess, OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        DocumentReference updateRef = issueRef.collection(UPDATES).document();

        com.google.firebase.firestore.WriteBatch batch = db.batch();
        batch.update(issueRef, "lastUpdated", FieldValue.serverTimestamp());
        batch.set(updateRef, updateModel);
        batch.commit()
                .addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    public void toggleIssueUpvote(String issueId,
                                  String userId,
                                  String username,
                                  OnSuccessListener<Boolean> onSuccess,
                                  OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        String safeUserId = userId == null ? "" : userId.trim();
        String safeUsername = username == null || username.trim().isEmpty()
                ? safeUserId : username.trim();
        DocumentReference upvoteRef = issueRef.collection("upvotes").document(userId);

        db.runTransaction(transaction -> {
            if (safeUserId.isEmpty()) {
                throw new IllegalStateException("Authenticated user is required to vote.");
            }

            DocumentSnapshot snapshot = transaction.get(issueRef);
            if (!snapshot.exists()) {
                throw new IllegalStateException("Issue no longer exists.");
            }

            boolean archived = Boolean.TRUE.equals(snapshot.getBoolean(ARCHIVED));
            String currentStatus = snapshot.getString(STATUS);
            if (archived || !IssueStatus.fromDisplayName(currentStatus).allowsUpvotes()) {
                throw new IllegalStateException("Upvotes are only allowed on active issues.");
            }

            Map<String, String> existingUpvoters = readUpvoters(snapshot);
            boolean alreadyUpvoted = existingUpvoters.containsKey(safeUserId);

            if (alreadyUpvoted) {
                existingUpvoters.remove(safeUserId);
                //added for logs
                transaction.delete(upvoteRef);
                transaction.update(issueRef, UPVOTERS, existingUpvoters, UPVOTE_COUNT,
                        (long) existingUpvoters.size());
            } else {
                existingUpvoters.put(safeUserId, safeUsername);
                //added for logs
                UpvoteModel newUpvote = new UpvoteModel(userId, username,
                        com.google.firebase.Timestamp.now());
                transaction.set(upvoteRef, newUpvote);
                transaction.update(issueRef, UPVOTERS, existingUpvoters, UPVOTE_COUNT,
                        (long) existingUpvoters.size());
            }

            transaction.update(issueRef,
                    UPVOTERS, existingUpvoters,
                    UPVOTE_COUNT, (long) existingUpvoters.size(),
                    "lastUpdated", FieldValue.serverTimestamp());

            return !alreadyUpvoted;
        }).addOnSuccessListener(onSuccess)
                .addOnFailureListener(onFailure);
    }

    private Map<String, String> readUpvoters(DocumentSnapshot snapshot) {
        Object upvotersObject = snapshot.get(UPVOTERS);
        if (!(upvotersObject instanceof Map)) {
            return new LinkedHashMap<>();
        }

        Map<?, ?> rawMap = (Map<?, ?>) upvotersObject;
        Map<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            Object key = entry.getKey();
            if (key == null) {
                continue;
            }
            Object value = entry.getValue();
            normalized.put(String.valueOf(key), value == null ? "" : String.valueOf(value));
        }
        return normalized;
    }

    public void getSingleIssue(String issueId, OnSuccessListener<IssueModel> onSuccess,
                               OnFailureListener onFailure) {
        db.collection("issues").document(issueId)
                .get()
                .addOnSuccessListener(documentSnapshot -> {
                    IssueModel issue = documentSnapshot.toObject(IssueModel.class);
                    if (issue != null) {
                        issue.setDocumentId(documentSnapshot.getId());
                        onSuccess.onSuccess(issue);
                    }
                })
                .addOnFailureListener(onFailure);
    }

    public void getUpvotes(String issueId, OnSuccessListener<List<UpvoteModel>> onSuccess,
                           OnFailureListener onFailure) {
        db.collection("issues").document(issueId).collection("upvotes")
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(snapshot.
                        toObjects(UpvoteModel.class)))
                .addOnFailureListener(onFailure);
    }

    public void toggleWatch(String issueId, String userId, String username,
                            OnSuccessListener<Boolean> onSuccess, OnFailureListener onFailure) {
        DocumentReference issueRef = db.collection(ISSUES).document(issueId);
        DocumentReference watcherRef = issueRef.collection("watchers").document(userId);
        String safeUserId = userId == null ? "" : userId.trim();
        String safeUsername = username == null || username.trim().isEmpty()
                ? safeUserId : username.trim();
        db.runTransaction(transaction -> {
            if (safeUserId.isEmpty()) {
                throw new IllegalArgumentException("User must be logged in.");
            }
            DocumentSnapshot snapshot = transaction.get(issueRef);
            if (!snapshot.exists()) {
                throw new IllegalArgumentException("Issue no longer exists.");
            }
            Map<String, String> watchers = readWatchers(snapshot);
            boolean alreadyWatching = watchers.containsKey(safeUserId);
            Log.d("WATCH_DEBUG", "userID=" + userId + ", username= " + username);
            if (alreadyWatching) {
                watchers.remove(safeUserId);
                transaction.delete(watcherRef);
            } else {
                watchers.put(safeUserId, safeUsername);
                WatcherModel newWatcher = new WatcherModel(safeUserId, safeUsername,
                        com.google.firebase.Timestamp.now());
                transaction.set(watcherRef, newWatcher);
            }
            transaction.update(issueRef, "watchers", watchers,
                    "watcherCount", (long) watchers.size(), "lastUpdated",
                    FieldValue.serverTimestamp());
            return !alreadyWatching;

        }).addOnSuccessListener(result -> {
            Log.d("WATCH", "SUCCESS: " + result);
            onSuccess.onSuccess(result);
        })
                .addOnFailureListener(e -> {
                    Log.e("WATCH", "FAILED" + e.getMessage());
                    e.printStackTrace();
                    onFailure.onFailure(e);
                });
    }
    private Map<String, String> readWatchers(DocumentSnapshot snapshot) {
        Object watchersObject = snapshot.get("watchers");
        if (!(watchersObject instanceof Map)) {
            return new LinkedHashMap<>();
        }

        Map<?, ?> rawMap = (Map<?, ?>) watchersObject;
        Map<String, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : rawMap.entrySet()) {
            normalized.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
        }
        return normalized;
    }

    public void getWatchers(String issueId, OnSuccessListener<List<UpvoteModel>> onSuccess,
                            OnFailureListener onFailure) {
        db.collection(ISSUES).document(issueId).collection("watchers")
                .get()
                .addOnSuccessListener(snapshot -> onSuccess.onSuccess(snapshot.
                        toObjects(UpvoteModel.class)))
                .addOnFailureListener(onFailure);
    }

    public void getNotifications(String userId,
                                 OnSuccessListener<QuerySnapshot> onSuccess,
                                 OnFailureListener onFailure) {
        db.collection("notifications")
                .whereEqualTo("userId", userId)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, e) -> {
                    if (e != null) {
                        onFailure.onFailure(e);
                        return;
                    }
                    if (snapshot != null) {
                        onSuccess.onSuccess(snapshot);
                    }
                });
    }
}
