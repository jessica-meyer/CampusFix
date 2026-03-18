package com.example.sprintproject.model;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.firestore.FirebaseFirestore;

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

}
