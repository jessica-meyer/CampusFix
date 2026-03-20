package com.example.sprintproject.model;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class AuthenticationModel {
    private static AuthenticationModel instance;
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private final FirebaseDatabase database = FirebaseDatabase.getInstance();
    private final DatabaseReference db = database.getReference();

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

                            db.child("users").child(user.getUid()).setValue(account);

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

    public interface AuthCallback {
        void onSuccess();
        void onFailure(String error);
    }
    public interface AdminCallback {
        void onResult(boolean isAdmin);

    }
    public void getAdminStatus(AdminCallback callback) {

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            callback.onResult(false);
            return;
        }

        db.child("users")
                .child(user.getUid())
                .child("admin")
                .get()
                .addOnSuccessListener(snapshot -> {
                    Boolean value = snapshot.getValue(Boolean.class);
                    callback.onResult(Boolean.TRUE.equals(value));
                })
                .addOnFailureListener(e -> callback.onResult(false));
    }

    public void loadUserData(UserDataCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();

        if (user == null) {
            callback.onResult(null, null, null);
            return;
        }

        db.child("users").child(user.getUid()).get()
                .addOnSuccessListener(snapshot -> {
                    String email = snapshot.child("email").getValue(String.class);
                    String uid = snapshot.child("uid").getValue(String.class);
                    String userName = snapshot.child("username").getValue(String.class);
                    callback.onResult(email, uid, userName);
                })
                .addOnFailureListener(e -> callback.onResult(null, null, null));
    }


    public interface AuthCallback {
        void onSuccess();

        void onFailure(String error);
    }

    public interface AdminCallback {
        void onResult(boolean isAdmin);

    }


    public interface UserDataCallback {
        void onResult(String email, String uid, String userName);
    }
}