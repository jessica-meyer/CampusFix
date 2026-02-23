package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.AuthenticationModel;

public class AccountViewModel extends ViewModel {
    private final AuthenticationModel repository = new AuthenticationModel();
    private final MutableLiveData<String> authResult = new MutableLiveData<>();

    public LiveData<String> getAuthResult() {
        return authResult;
    }

    public void register(String email, String password, boolean isAdmin) {
        repository.register(email, password, isAdmin, new AuthenticationModel.AuthCallback() {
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
}
