package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.AuthenticationModel;

public class AccountViewModel extends ViewModel {
    private final AuthenticationModel repository = new AuthenticationModel();
    private final MutableLiveData<String> authResult = new MutableLiveData<>();

    private final MutableLiveData<Boolean> isAdmin = new MutableLiveData<>(false);

    private final MutableLiveData<String> userEmail = new MutableLiveData<>();
    private final MutableLiveData<String> userUid = new MutableLiveData<>();

    public LiveData<String> getAuthResult() {
        return authResult;
    }
    public LiveData<String> getUserEmail() { return userEmail; }
    public LiveData<String> getUserUid() { return userUid; }

    public LiveData<Boolean> getIsAdmin() {return isAdmin;}

    public void register(String email, String password, boolean isAdmin) {
        repository.register(email, password, isAdmin, new AuthenticationModel.AuthCallback() {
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
        repository.login(email, password, new AuthenticationModel.AuthCallback() {
            @Override
            public void onSuccess() {
                authResult.setValue("success");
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
            }
        });
    }

    public void loadUserData() {
        repository.loadUserData(new AuthenticationModel.UserDataCallback() {
            @Override
            public void onResult(String email, String uid) {
                userEmail.setValue(email);
                userUid.setValue(uid);
            }
        });
    }

    public boolean isLogin() {
        return userUid.getValue() != null;
    }
}
