package com.example.sprintproject.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.DiscussionMessage;
import com.example.sprintproject.model.DiscussionThreadItem;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.util.DiscussionThreadUtils;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.ArrayList;
import java.util.List;

public class DiscussionViewModel extends ViewModel {
    private static final int PAGE_SIZE = 20;

    private final IssueRepository issueRepository = new IssueRepository();
    private final MutableLiveData<List<DiscussionThreadItem>> threadItems =
            new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boolean> loading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> hasMoreMessages = new MutableLiveData<>(true);
    private final MutableLiveData<String> infoMessage = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<String> issueTitle = new MutableLiveData<>("");

    private final List<DiscussionMessage> loadedMessages = new ArrayList<>();
    private ListenerRegistration discussionListener;
    private DocumentSnapshot oldestLoadedSnapshot;
    private String activeIssueId;

    public LiveData<List<DiscussionThreadItem>> getThreadItems() {
        return threadItems;
    }

    public LiveData<Boolean> getLoading() {
        return loading;
    }

    public LiveData<Boolean> getLoadingMore() {
        return loadingMore;
    }

    public LiveData<Boolean> getHasMoreMessages() {
        return hasMoreMessages;
    }

    public LiveData<String> getInfoMessage() {
        return infoMessage;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<String> getIssueTitle() {
        return issueTitle;
    }

    public void start(String issueId) {
        if (issueId == null || issueId.trim().isEmpty()) {
            errorMessage.setValue("Missing issue discussion.");
            return;
        }

        stopListening();
        activeIssueId = issueId;
        oldestLoadedSnapshot = null;
        loadedMessages.clear();
        threadItems.setValue(new ArrayList<>());
        loading.setValue(true);
        hasMoreMessages.setValue(true);

        loadIssueTitle(issueId);
        discussionListener = issueRepository.listenForDiscussionMessages(
                issueId,
                PAGE_SIZE,
                (snapshot, error) -> {
                    loading.setValue(false);
                    if (error != null) {
                        errorMessage.setValue("Failed to load discussion: " + error.getMessage());
                        return;
                    }
                    if (snapshot == null) {
                        return;
                    }

                    List<DiscussionMessage> latestMessages =
                            issueRepository.mapDiscussionMessages(snapshot);
                    List<DiscussionMessage> merged =
                            DiscussionThreadUtils.mergeMessages(loadedMessages, latestMessages);

                    loadedMessages.clear();
                    loadedMessages.addAll(merged);

                    if (!snapshot.isEmpty()) {
                        oldestLoadedSnapshot = snapshot.getDocuments()
                                .get(snapshot.getDocuments().size() - 1);
                    }
                    hasMoreMessages.setValue(snapshot.size() >= PAGE_SIZE);
                    publishThread();
                });
    }

    public void loadMoreMessages() {
        if (activeIssueId == null || activeIssueId.trim().isEmpty()
                || oldestLoadedSnapshot == null
                || Boolean.TRUE.equals(loadingMore.getValue())
                || !Boolean.TRUE.equals(hasMoreMessages.getValue())) {
            return;
        }

        loadingMore.setValue(true);
        issueRepository.getMoreDiscussionMessages(
                activeIssueId,
                oldestLoadedSnapshot,
                PAGE_SIZE,
                snapshot -> {
                    loadingMore.setValue(false);
                    if (snapshot == null) {
                        return;
                    }

                    List<DiscussionMessage> olderMessages =
                            issueRepository.mapDiscussionMessages(snapshot);
                    List<DiscussionMessage> merged =
                            DiscussionThreadUtils.mergeMessages(loadedMessages, olderMessages);

                    loadedMessages.clear();
                    loadedMessages.addAll(merged);

                    if (!snapshot.isEmpty()) {
                        oldestLoadedSnapshot = snapshot.getDocuments()
                                .get(snapshot.getDocuments().size() - 1);
                    }
                    hasMoreMessages.setValue(snapshot.size() >= PAGE_SIZE);
                    publishThread();
                },
                error -> {
                    loadingMore.setValue(false);
                    errorMessage.setValue("Failed to load earlier messages: " + error.getMessage());
                }
        );
    }

    public void sendMessage(String text, String parentMessageId) {
        UserAccountModel user = UserAccountModel.getInstance();
        if (!isUserReady(user)) {
            return;
        }

        String trimmed = text == null ? "" : text.trim();
        if (trimmed.isEmpty()) {
            errorMessage.setValue("Message cannot be empty.");
            return;
        }

        DiscussionMessage message = new DiscussionMessage(
                user.getUserId(),
                user.getUsername(),
                user.isAdmin() ? "Staff" : "Student",
                trimmed,
                parentMessageId == null ? "" : parentMessageId.trim()
        );

        issueRepository.addDiscussionMessage(
                activeIssueId,
                message,
                unused -> infoMessage.setValue("Message posted."),
                error -> errorMessage.setValue("Failed to post message: " + error.getMessage())
        );
    }

    public void editMessage(DiscussionMessage message, String newText) {
        UserAccountModel user = UserAccountModel.getInstance();
        if (!canEditMessage(message, user)) {
            errorMessage.setValue("You can only edit your own active messages.");
            return;
        }

        String trimmed = newText == null ? "" : newText.trim();
        if (trimmed.isEmpty()) {
            errorMessage.setValue("Message cannot be empty.");
            return;
        }

        issueRepository.updateDiscussionMessage(
                activeIssueId,
                message.getDocumentId(),
                trimmed,
                unused -> infoMessage.setValue("Message updated."),
                error -> errorMessage.setValue("Failed to update message: " + error.getMessage())
        );
    }

    public void deleteMessage(DiscussionMessage message) {
        UserAccountModel user = UserAccountModel.getInstance();
        if (!canDeleteMessage(message, user)) {
            errorMessage.setValue("You do not have permission to delete this message.");
            return;
        }

        issueRepository.softDeleteDiscussionMessage(
                activeIssueId,
                message.getDocumentId(),
                unused -> infoMessage.setValue("Message deleted."),
                error -> errorMessage.setValue("Failed to delete message: " + error.getMessage())
        );
    }

    public boolean canEditMessage(DiscussionMessage message, UserAccountModel user) {
        return message != null
                && user != null
                && !message.isDeleted()
                && message.getAuthorId() != null
                && message.getAuthorId().equals(user.getUserId());
    }

    public boolean canDeleteMessage(DiscussionMessage message, UserAccountModel user) {
        return message != null
                && user != null
                && !message.isDeleted()
                && ((message.getAuthorId() != null && message.getAuthorId().
                equals(user.getUserId()))
                || user.isAdmin());
    }

    public void consumeInfoMessage() {
        infoMessage.setValue(null);
    }

    public void consumeErrorMessage() {
        errorMessage.setValue(null);
    }

    private void loadIssueTitle(String issueId) {
        issueRepository.getSingleIssue(
                issueId,
                issue -> issueTitle.setValue(getIssueTitle(issue)),
                error -> issueTitle.setValue("")
        );
    }

    private String getIssueTitle(IssueModel issue) {
        if (issue == null || issue.getTitle() == null) {
            return "";
        }
        return issue.getTitle();
    }

    private boolean isUserReady(UserAccountModel user) {
        if (activeIssueId == null || activeIssueId.trim().isEmpty()) {
            errorMessage.setValue("Missing issue discussion.");
            return false;
        }
        if (user == null || user.getUserId() == null || user.getUserId().trim().isEmpty()) {
            errorMessage.setValue("You must be logged in to join the discussion.");
            return false;
        }
        return true;
    }

    private void publishThread() {
        threadItems.setValue(DiscussionThreadUtils.buildThreadItems(loadedMessages));
    }

    private void stopListening() {
        if (discussionListener != null) {
            discussionListener.remove();
            discussionListener = null;
        }
    }

    @Override
    protected void onCleared() {
        stopListening();
        super.onCleared();
    }
}
