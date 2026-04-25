package com.example.sprintproject.viewmodel;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.sprintproject.model.AuthenticationModel;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.translation.TranslationCallback;
import com.example.sprintproject.translation.TranslationRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IssueDetailViewModel extends ViewModel {
    private final IssueRepository issueRepository;
    private final AuthenticationModel authenticationModel;
    private final MutableLiveData<List<UpdateModel>> updateList = new MutableLiveData<>();
    private final MutableLiveData<String> submitResults = new MutableLiveData<>();
    private final MutableLiveData<String> errorMsg = new MutableLiveData<>();

    // Translation
    private final MutableLiveData<Boolean> isTranslated = new MutableLiveData<>(false);
    private final MutableLiveData<Map<Integer, String>> translatedContents =
            new MutableLiveData<>(new HashMap<>());
    private  final MutableLiveData<Boolean> translationLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> translationError = new MutableLiveData<>();


    public IssueDetailViewModel() {
        issueRepository = new IssueRepository();
        authenticationModel = AuthenticationModel.getInstance();
    }

    public LiveData<List<UpdateModel>> getUpdateList() {
        return updateList;
    }

    public LiveData<String> getSubmitResults() {
        return submitResults;
    }

    public LiveData<String> getErrorMessage() {
        return errorMsg;
    }

    private final MutableLiveData<String> updateResult = new MutableLiveData<>();

    public LiveData<String> getUpdateResult() {
        return updateResult;
    }

    public void startListeningForUpdates(String issueId) {
        issueRepository.getIssueUpdates(issueId, querySnapshot -> {
            if (querySnapshot != null) {
                List<UpdateModel> updates = querySnapshot.toObjects(UpdateModel.class);
                updateList.setValue(updates);
            }
        }, e -> {
            // Handle error
        });
    }

    public boolean addComment(String issueId, String text, UserAccountModel user) {
        if (text == null || text.trim().isEmpty()) {
            errorMsg.setValue("Comment cannot be empty");
            return false;
        }

        addUpdateEntry(issueId, text.trim(), UpdateModel.UpdateType.COMMENT, user,
                "Failed to add comment: ");

        return true;
    }

    public boolean addStaffNote(String issueId, String text, UserAccountModel user) {
        if (!user.isAdmin()) {
            errorMsg.setValue("Only staff can add staff notes.");
            return false;
        }
        if (text == null || text.trim().isEmpty()) {
            errorMsg.setValue("Staff note cannot be empty.");
            return false;
        }

        addUpdateEntry(issueId, text.trim(), UpdateModel.UpdateType.STAFF_NOTE, user,
                "Failed to add staff note: ");

        return true;
    }

    public boolean changeStatus(IssueModel issue,
                                boolean changeStatus, UserAccountModel user) {
        if (!user.isAdmin() || !changeStatus) {
            return false;
        }

        IssueStatus current = IssueStatus.fromDisplayName(issue.getStatus());
        IssueStatus next = current.getNext();

        if (next == null || !current.canTransitionTo(next)) {
            return false;
        }

        issueRepository.updateIssueStatus(
                issue.getDocumentId(),
                next, user.getUsername(),
                unused -> { },
                e -> submitResults.setValue("Failed to change status: " + e.getMessage())
        );

        return true;
    }

    public void applyStaffUpdate(String issueId,
                                 String currentStatus,
                                 String newStatus,
                                 String previousAssignedStaffId,
                                 String assignedStaff,
                                 String assignedStaffId,
                                 String staffNote,
                                 UserAccountModel user) {
        if (!user.isAdmin()) {
            errorMsg.setValue("Only staff can update issues.");
            return;
        }

        IssueStatus current = IssueStatus.fromDisplayName(currentStatus);
        IssueStatus target = getValidatedTargetStatus(current, newStatus);
        if (target == null) {
            return;
        }

        applyAssignmentChange(
                issueId,
                previousAssignedStaffId,
                assignedStaffId,
                assignedStaff,
                user,
                () -> applyStatusChange(
                        issueId,
                        current,
                        target,
                        user,
                        () -> saveStaffUpdate(
                                issueId,
                                staffNote,
                                user,
                                () -> updateResult.setValue("Issue updated.")
                        )
                )
        );
    }

    private IssueStatus getValidatedTargetStatus(IssueStatus current, String newStatus) {
        IssueStatus next = current.getNext();
        boolean validTransition =
                newStatus.equals(current.getDisplayName())
                        || (next != null && newStatus.equals(next.getDisplayName()));

        if (!validTransition) {
            errorMsg.setValue("Issue status can only stay the same or move to the next stage.");
            return null;
        }

        if (newStatus.equals(current.getDisplayName())) {
            return current;
        }

        return next;
    }

    private void applyAssignmentChange(String issueId,
                                       String previousAssignedStaffId,
                                       String assignedStaffId,
                                       String assignedStaff,
                                       UserAccountModel user,
                                       Runnable onSuccess) {
        String previousId = previousAssignedStaffId == null ? "" : previousAssignedStaffId;
        String nextId = assignedStaffId == null ? "" : assignedStaffId;
        String nextStaffName = assignedStaff == null ? "" : assignedStaff.trim();

        if (previousId.equals(nextId)) {
            onSuccess.run();
            return;
        }

        issueRepository.updateAssignedStaff(
                issueId,
                assignedStaffId,
                assignedStaff,
                unused -> authenticationModel.updateAssignedIssueForStaff(
                        previousId,
                        nextId,
                        issueId,
                        new AuthenticationModel.SimpleCallback() {
                            @Override
                            public void onSuccess() {
                                if (nextStaffName.isEmpty()) {
                                    onSuccess.run();
                                    return;
                                }

                                addUpdateEntry(
                                        issueId,
                                        "Assigned staff changed to " + nextStaffName,
                                        UpdateModel.UpdateType.STAFF_NOTE,
                                        user,
                                        "Failed to record assignment change: ",
                                        onSuccess
                                );
                            }

                            @Override
                            public void onFailure(String error) {
                                errorMsg.setValue("Failed to update assignment: " + error);
                            }
                        }),
                e -> errorMsg.setValue("Failed to update issue: " + e.getMessage())
        );
    }

    private void applyStatusChange(String issueId,
                                   IssueStatus current,
                                   IssueStatus target,
                                   UserAccountModel user,
                                   Runnable onSuccess) {
        if (current == target) {
            onSuccess.run();
            return;
        }

        issueRepository.updateIssueStatus(
                issueId,
                target,
                user.getUsername(),
                unused -> onSuccess.run(),
                e -> errorMsg.setValue("Failed to change status: " + e.getMessage())
        );
    }

    private void saveStaffUpdate(String issueId,
                                 String staffNote,
                                 UserAccountModel user,
                                 Runnable onSuccess) {
        String trimmedStaffNote = staffNote == null ? "" : staffNote.trim();

        issueRepository.updateStaffUpdate(
                issueId,
                trimmedStaffNote,
                unused -> {
                    if (trimmedStaffNote.isEmpty()) {
                        onSuccess.run();
                        return;
                    }

                    addUpdateEntry(
                            issueId,
                            trimmedStaffNote,
                            UpdateModel.UpdateType.STAFF_NOTE,
                            user,
                            "Failed to add staff note: ",
                            onSuccess
                    );
                },
                e -> errorMsg.setValue("Failed to update issue: " + e.getMessage())
        );
    }

    private void addUpdateEntry(String issueId,
                                String text,
                                UpdateModel.UpdateType type,
                                UserAccountModel user,
                                String errorPrefix) {
        addUpdateEntry(issueId, text, type, user, errorPrefix, () -> { });
    }

    private void addUpdateEntry(String issueId,
                                String text,
                                UpdateModel.UpdateType type,
                                UserAccountModel user,
                                String errorPrefix,
                                Runnable onSuccess) {
        UpdateModel update = new UpdateModel(
                user.getUsername(),
                text,
                type
        );

        issueRepository.addUpdate(issueId, update,
                unused -> onSuccess.run(),
                e -> errorMsg.setValue(errorPrefix + e.getMessage())
        );
    }

    public void submitUpdate(IssueModel issue, String comment,
                             String staffNote, boolean canChangeStatus) {
        UserAccountModel user = UserAccountModel.getInstance();
        String issueId = issue.getDocumentId();

        boolean commentAdded = addComment(issueId, comment, user);
        boolean noteAdded = addStaffNote(issueId, staffNote, user);
        boolean statusChanged = changeStatus(issue, canChangeStatus, user);

        if (commentAdded || noteAdded || statusChanged) {
            submitResults.setValue("Update submitted");
        } else {
            submitResults.setValue("Nothing to submit");
        }
    }

    public void toggleTranslation(Context context, List<UpdateModel> updates) {
        if (isTranslated.getValue()) {
            isTranslated.setValue(false);
            return;
        }

        Map<Integer, String> existing = translatedContents.getValue();
        if (existing != null && !existing.isEmpty() && hasAllTranslatable(updates, existing)) {
            isTranslated.setValue(true);
            return;
        }

        List<Integer> targetIndices = new ArrayList<>();
        for (int i = 0; i < updates.size(); i++) {
            UpdateModel u = updates.get(i);
            if (u.getType() == UpdateModel.UpdateType.COMMENT
                    || u.getType() == UpdateModel.UpdateType.STAFF_NOTE) {
                targetIndices.add(i);
            }
        }

        if (targetIndices.isEmpty()) {
            translationError.setValue("No translatable content");
            return;
        }

        translateSequentially(context, updates, targetIndices, 0, new HashMap<>());
    }

    private boolean hasAllTranslatable(List<UpdateModel> updates, Map<Integer, String> cache) {
        for (int i = 0; i < updates.size(); i++) {
            UpdateModel u = updates.get(i);
            boolean isTranslatable = u.getType() == UpdateModel.UpdateType.COMMENT
                                    || u.getType() == UpdateModel.UpdateType.STAFF_NOTE;

            if (isTranslatable && !cache.containsKey(i)) {
                return false;
            }
        }
        return true;
    }

    private void translateSequentially(Context context,
                                       List<UpdateModel> allUpdates,
                                       List<Integer> targetIndices,
                                       int cursor,
                                       Map<Integer, String> results) {
        if (cursor == 0) {
            translationLoading.setValue(true);
        }

        if (cursor >= targetIndices.size()) {
            translatedContents.setValue(results);
            isTranslated.setValue(true);
            translationLoading.setValue(false);
            return;
        }

        int originalIndex = targetIndices.get(cursor);
        UpdateModel current = allUpdates.get(originalIndex);
        String originalText = current.getContent();

        TranslationRepository.getInstance().translate(originalText, context,
                new TranslationCallback() {
                    @Override
                    public void onSuccess(String translatedText) {
                        results.put(originalIndex, translatedText);
                        translateSequentially(context, allUpdates,
                                              targetIndices, cursor + 1, results);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        results.put(originalIndex, originalText);
                        translateSequentially(context, allUpdates,
                                              targetIndices, cursor + 1, results);
                    }
                });
    }
}
