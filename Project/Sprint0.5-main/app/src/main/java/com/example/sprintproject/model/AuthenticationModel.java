package com.example.sprintproject.model;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class AuthenticationModel {
    private static AuthenticationModel instance;
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseDatabase database = FirebaseDatabase.getInstance();
    private final DatabaseReference db = database.getReference();
    private final String users = "users";

    private AuthenticationModel() {
    }

    public static synchronized AuthenticationModel getInstance() {
        if (instance == null) {
            instance = new AuthenticationModel();
        }
        return instance;
    }

    public void register(String email, String password, String userName,
                         boolean isAdmin, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            UserAccountModel account = new UserAccountModel(
                                    user.getEmail(),
                                    password,
                                    user.getUid(),
                                    userName,
                                    isAdmin
                            );

                            db.child(users).child(user.getUid()).setValue(account);

                            UserAccountModel.setCurrentUser(
                                    user.getEmail(), password, user.getUid(), userName, isAdmin
                            );
                        }
                        callback.onSuccess();
                    } else {
                        callback.onFailure(
                                task.getException() != null
                                        ?
                                        task.getException().getMessage()
                                        :
                                        "Registration failed"
                        );
                    }
                });
    }

    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(
                                task.getException() != null
                                        ?
                                        task.getException().getMessage()
                                        :
                                        "Login failed"
                        );
                    }
                });
    }

    public void signOut() {
        mAuth.signOut();
    }

    public void getAdminStatus(AdminCallback callback) {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onResult(false);
            return;
        }

        db.child(users)
                .child(user.getUid())
                .get()
                .addOnSuccessListener(snapshot -> {
                    callback.onResult(readIsAdmin(snapshot));
                })
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public void loadUserData(UserDataCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            callback.onResult(null, null, null, false);
            return;
        }

        db.child(users).child(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    String email = snapshot.child("email").getValue(String.class);
                    String uid = readUserId(snapshot);
                    String userName = readUsername(snapshot);
                    callback.onResult(email, uid, userName, readIsAdmin(snapshot));
                })
                .addOnFailureListener(e -> callback.onResult(null, null, null, false));
    }

    public void loadStaffMembers(StaffMembersCallback callback) {
        db.child("users")
                .get()
                .addOnSuccessListener(snapshot -> {
                    List<UserAccountModel> staffMembers = new ArrayList<>();
                    for (DataSnapshot child : snapshot.getChildren()) {
                        if (!readIsAdmin(child)) {
                            continue;
                        }

                        UserAccountModel account = buildUserAccount(child);
                        staffMembers.add(account);
                    }
                    callback.onResult(staffMembers);
                })
                .addOnFailureListener(e -> callback.onResult(new ArrayList<>()));
    }

    public void updateAssignedIssueForStaff(String previousStaffId,
                                            String newStaffId,
                                            String issueId,
                                            SimpleCallback callback) {
        Map<String, Object> updates = new HashMap<>();

        if (previousStaffId != null && !previousStaffId.trim().isEmpty()) {
            updates.put("users/" + previousStaffId + "/assignedIssueIds/" + issueId, null);
        }

        if (newStaffId != null && !newStaffId.trim().isEmpty()) {
            updates.put("users/" + newStaffId + "/assignedIssueIds/" + issueId, true);
        }

        if (updates.isEmpty()) {
            callback.onSuccess();
            return;
        }

        db.updateChildren(updates)
                .addOnSuccessListener(unused -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }


    public interface AuthCallback {
        void onSuccess();

        void onFailure(String error);
    }

    public interface AdminCallback {
        void onResult(boolean isAdmin);

    }


    public interface UserDataCallback {
        void onResult(String email, String uid, String userName, boolean isAdmin);
    }

    public interface StaffMembersCallback {
        void onResult(List<UserAccountModel> staffMembers);
    }

    public interface SimpleCallback {
        void onSuccess();
        void onFailure(String error);
    }

    private UserAccountModel buildUserAccount(DataSnapshot snapshot) {
        UserAccountModel account = new UserAccountModel();
        account.setEmail(snapshot.child("email").getValue(String.class));
        account.setUserId(readUserId(snapshot));
        account.setUsername(readUsername(snapshot));
        account.setAdmin(readIsAdmin(snapshot));

        DataSnapshot assignedIssuesSnapshot = snapshot.child("assignedIssueIds");
        if (assignedIssuesSnapshot.exists()) {
            Map<String, Boolean> assignedIssueIds = new HashMap<>();
            for (DataSnapshot child : assignedIssuesSnapshot.getChildren()) {
                Boolean assigned = child.getValue(Boolean.class);
                assignedIssueIds.put(child.getKey(), Boolean.TRUE.equals(assigned));
            }
            account.setAssignedIssueIds(assignedIssueIds);
        }

        return account;
    }

    private String readUserId(DataSnapshot snapshot) {
        String userId = snapshot.child("userId").getValue(String.class);
        if (userId == null || userId.trim().isEmpty()) {
            userId = snapshot.child("uid").getValue(String.class);
        }
        if (userId == null || userId.trim().isEmpty()) {
            userId = snapshot.getKey();
        }
        return userId;
    }

    private String readUsername(DataSnapshot snapshot) {
        String userName = snapshot.child("username").getValue(String.class);
        if (userName == null || userName.trim().isEmpty()) {
            userName = snapshot.child("userName").getValue(String.class);
        }
        if (userName == null || userName.trim().isEmpty()) {
            userName = snapshot.child("name").getValue(String.class);
        }
        if (userName == null || userName.trim().isEmpty()) {
            userName = readUserId(snapshot);
        }
        return userName;
    }

    private boolean readIsAdmin(DataSnapshot snapshot) {
        Boolean admin = snapshot.child("admin").getValue(Boolean.class);
        if (admin != null) {
            return admin;
        }

        admin = snapshot.child("isAdmin").getValue(Boolean.class);
        return Boolean.TRUE.equals(admin);
    }
}
