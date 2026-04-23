package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.AuthenticationModel;
import com.example.sprintproject.model.RegValidator;
import com.example.sprintproject.model.UserAccountModel;

public class AccountViewModel extends ViewModel {
    private final AuthenticationModel repository = AuthenticationModel.getInstance();
    private final MutableLiveData<String> authResult = new MutableLiveData<>();

    private final MutableLiveData<Boolean> isAdmin = new MutableLiveData<>(false);

    private final MutableLiveData<String> userEmail = new MutableLiveData<>();
    private final MutableLiveData<String> userUid = new MutableLiveData<>();
    private final MutableLiveData<String> userName = new MutableLiveData<>();

    public LiveData<String> getAuthResult() {
        return authResult;
    }

    public LiveData<String> getUserEmail() {
        return userEmail;
    }

    public LiveData<String> getUserUid() {
        return userUid;
    }

    public LiveData<String> getUserName() {
        return userName;
    }

    public LiveData<Boolean> getIsAdmin() {
        return isAdmin;
    }

    public void register(String email, String password, String userName, boolean isAdmin) {
        String error = RegValidator.getValidationError(email, password);

        if (error != null) {
            authResult.setValue(error);
            return;
        }

        repository.register(email, password, userName,
                isAdmin, new AuthenticationModel.AuthCallback() {
                    @Override
                    public void onSuccess() {
                        authResult.setValue("success");
                        checkAdminStatus();
                    }

                    @Override
                    public void onFailure(String error) {
                        authResult.setValue(error);
                    }
                });
    }

    public void login(String email, String password) {
        // email null verify
        if (email == null) {
            authResult.setValue("Email is null. Please write your correct email.");
            return;
        }
        // email empty verify
        if (email.isEmpty()) {
            authResult.setValue("Email is empty. Please write your correct email.");
            return;
        }
        // email whitespace verify
        if (email.contains(" ")) {
            authResult.setValue("Email has a whitespace. Please write your correct email.");
            return;
        }
        // password null verify
        if (password == null) {
            authResult.setValue("Password is null. Please write your correct password.");
            return;
        }
        // password empty verify
        if (password.isEmpty()) {
            authResult.setValue("Password is empty. Please write your correct password.");
            return;
        }
        // password whitespace verify
        if (password.contains(" ")) {
            authResult.setValue("Password has a whitespace. Please write your correct password.");
            return;
        }

        repository.login(email, password, new AuthenticationModel.AuthCallback() {

            @Override
            public void onSuccess() {
                repository.loadUserData(new AuthenticationModel.UserDataCallback() {
                    @Override
                    public void onResult(String email, String uid,
                                         String uName, boolean isAdmin) {
                        userEmail.setValue(email);
                        userUid.setValue(uid);
                        userName.setValue(uName);

                        UserAccountModel.setCurrentUser(
                                email, null, uid, uName, isAdmin
                        );

                        AccountViewModel.this.isAdmin.setValue(isAdmin);

                        authResult.setValue("success");
                    }
                });
            }

            @Override
            public void onFailure(String error) {
                authResult.setValue(error);
            }
        });
    }

    public void signOut() {
        repository.signOut();
    }
    public void checkAdminStatus() {
        repository.getAdminStatus(new AuthenticationModel.AdminCallback() {
            @Override
            public void onResult(boolean admin) {
                isAdmin.setValue(admin);
                UserAccountModel.getInstance().setAdmin(admin);
            }
        });
    }

    public void loadUserData() {
        repository.loadUserData(new AuthenticationModel.UserDataCallback() {
            @Override
            public void onResult(String email, String uid,
                                 String uName, boolean isAdmin) {
                userEmail.setValue(email);
                userUid.setValue(uid);
                userName.setValue(uName);
                AccountViewModel.this.isAdmin.setValue(isAdmin);
                UserAccountModel.setCurrentUser(email, null, uid, uName, isAdmin);
            }
        });
    }

    public boolean isLogin() {
        return userUid.getValue() != null;
    }
}
