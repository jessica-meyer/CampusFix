package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.NotificationModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.List;

public class NotificationsViewModel extends ViewModel {
    private final IssueRepository issueRepository = new IssueRepository();
    private final MutableLiveData<List<NotificationModel>> notifications = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();
    public LiveData<List<NotificationModel>> getNotifications() {
        return notifications;
    }
    public LiveData<String> getErrorMsg() {
        return errorMsg;
    }
    public void loadNotifications() {
        String userId = UserAccountModel.getInstance().getUserId();
        if (userId == null || userId.trim().isEmpty()) {
            errorMsg.setValue("User not logged in");
            return;
        }
        issueRepository.getNotifications(
                userId,
                snapshot -> notifications.setValue(snapshot.toObjects(NotificationModel.class)),
                e -> errorMsg.setValue(e.getMessage())
        );
    }
}
