package com.example.sprintproject.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.translation.TranslationCallback;
import com.example.sprintproject.translation.TranslationRepository;
import com.example.sprintproject.util.LanguageHelper;

import java.io.IOException;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.IssueViewHolder> {
    private List<IssueModel> issueList;
    private final OnIssueClickListener listener;
    private final OnSubmitUpdateListener submitListener;
    private final Map<String, Boolean> statusChangeSelectionMap = new HashMap<>();
    private final Map<String, Boolean> translationModeMap = new HashMap<>();
    private final Map<String, Map<String, String>> translatedContentsMap = new HashMap<>();
    private final Set<String> loadingIssueIds = new HashSet<>();
    private final Set<String> pendingUpvoteIssueIds = new HashSet<>();
    private static final String KEY_TITLE = "title";
    private static final String KEY_DESCRIPTION = "description";

    private final OnLogClickListener logClickListener;
    private final OnDiscussionClickListener discussionClickListener;
    private final OnUpvoteClickListener upvoteClickListener;
    private final OnWatchClickListener watchClickListener;

    public IssueAdapter(List<IssueModel> issueList, OnIssueClickListener listener,
                        OnSubmitUpdateListener submitListener,
                        OnLogClickListener logClickListener,
                        OnDiscussionClickListener discussionClickListener,
                        OnUpvoteClickListener upvoteClickListener,
                        OnWatchClickListener watchClickListener) {
        this.issueList = issueList;
        this.listener = listener;
        this.submitListener = submitListener;
        this.logClickListener = logClickListener;
        this.discussionClickListener = discussionClickListener;
        this.upvoteClickListener = upvoteClickListener;
        this.watchClickListener = watchClickListener;
    }

    @Override
    public IssueViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_issue, parent, false);
        return new IssueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(IssueViewHolder holder, int position) {
        Context context = holder.itemView.getContext();

        IssueModel issue = issueList.get(position);
        IssueStatus status = IssueStatus.fromDisplayName(issue.getStatus());
        String issueId = issue.getDocumentId();

        boolean isTranslated = Boolean.TRUE.equals(translationModeMap.get(issueId));
        Map<String, String> translations = translatedContentsMap.get(issueId);

        // basic
        setBasicFeed(holder, context, issue, status, isTranslated, translations);
        bindUpvoteState(holder, issue);
        bindWatchState(holder, issue);

        // expanded
        setExpandedFeed(holder, context, issue, isTranslated, translations);

        // Translate button
        boolean isLoading = loadingIssueIds.contains(issueId);

        if (isTranslated) {
            holder.translateButton.setText(R.string.issue_detail_button_show_original);
        } else {
            holder.translateButton.setText(R.string.issue_detail_button_translate);
        }

        if (isLoading) {
            holder.translateProgressBar.setVisibility(View.VISIBLE);
            holder.translateButton.setEnabled(false);
            holder.translateButton.setAlpha(0.5f);
        } else {
            holder.translateProgressBar.setVisibility(View.GONE);
            holder.translateButton.setEnabled(true);
            holder.translateButton.setAlpha(1.0f);
        }

        holder.translateButton.setOnClickListener(v -> {
            handleTranslateClick(issue, holder);
        });

        // Update
        holder.updateFormLayout.setVisibility(View.GONE);

        boolean isStaff = UserAccountModel.getInstance().isAdmin();
        holder.staffOnlyLayout.setVisibility(isStaff ? View.VISIBLE : View.GONE);

        // Change Status
        if (isStaff) {
            IssueStatus nextStatus = status.getNext();

            if (nextStatus != null) {
                holder.changeStatusButton.setText(
                        context.getString(R.string.item_button_change_status)
                        + LanguageHelper.getTranslatedStatus(context, nextStatus.getDisplayName()));
                holder.changeStatusButton.setVisibility(View.VISIBLE);

                boolean isSelected = Boolean.TRUE.equals(
                        statusChangeSelectionMap.get(issueId));
                applyChangeStatusButtonColor(holder.changeStatusButton,
                        isSelected);

                holder.changeStatusButton.setOnClickListener(v -> {
                    boolean newState = !Boolean.TRUE.equals(statusChangeSelectionMap.get(issueId));
                    statusChangeSelectionMap.put(issueId, newState);
                    applyChangeStatusButtonColor(holder.changeStatusButton, newState);
                });
            } else {
                holder.changeStatusButton.setVisibility(View.GONE);
            }
        }

        // Add Update Button
        holder.addUpdateButton.setOnClickListener(v -> {
            if (holder.updateFormLayout.getVisibility() == View.VISIBLE) {
                holder.updateFormLayout.setVisibility(View.GONE);
            } else {
                holder.updateFormLayout.setVisibility(View.VISIBLE);
            }
        });

        // Submit button
        holder.submitUpdateButton.setOnClickListener(v -> {
            String comment = holder.commentInput.getText().toString().trim();
            String staffNote = "";
            boolean changeStatus = false;

            if (isStaff) {
                staffNote = holder.staffNoteInput.getText().toString().trim();
                changeStatus = Boolean.TRUE.equals(
                        statusChangeSelectionMap.get(issueId));
            }

            submitListener.onSubmitUpdate(issue, comment, staffNote, changeStatus);

            holder.commentInput.setText("");
            if (isStaff) {
                holder.staffNoteInput.setText("");
                statusChangeSelectionMap.remove(issueId);
                applyChangeStatusButtonColor(holder.changeStatusButton, false);
            }
            holder.updateFormLayout.setVisibility(View.GONE);
        });

        // Set Background Color
        setFeedBackgroundColor(holder, issue);

        // Apply expanded state from data model
        holder.expandedLayout.setVisibility(issue.isExpanded() ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            // Toggle expanded state in data model
            boolean nextExpanded = !issue.isExpanded();
            issue.setExpanded(nextExpanded);

            // Apply visibility immediately
            holder.expandedLayout.setVisibility(nextExpanded ? View.VISIBLE : View.GONE);

            if (nextExpanded) {
                listener.onIssueClick(issue);
            }
        });

        holder.btnViewLog.setOnClickListener(v -> {
            if (logClickListener != null) {
                logClickListener.onLogClick(issue.getDocumentId());
            }
        });

        holder.btnViewDiscussion.setOnClickListener(v -> {
            if (discussionClickListener != null) {
                discussionClickListener.onDiscussionClick(issue.getDocumentId());
            }
        });
    }

    private void bindUpvoteState(IssueViewHolder holder, IssueModel issue) {
        Context context = holder.itemView.getContext();
        String userId = UserAccountModel.getInstance().getUserId();
        boolean hasUpvoted = issue.hasUserUpvoted(userId);
        boolean canUpvote = issue.allowsUpvotes();
        boolean pending = pendingUpvoteIssueIds.contains(issue.getDocumentId());

        holder.upvoteCountText.setText(
                context.getString(R.string.item_text_upvotes, issue.getUpvoteCount()));

        if (!canUpvote) {
            holder.upvoteButton.setText(R.string.item_button_upvote_closed);
            holder.upvoteButton.setEnabled(false);
            holder.upvoteButton.setAlpha(0.6f);
            holder.upvoteButton.setOnClickListener(null);
            return;
        }

        holder.upvoteButton.setText(
                hasUpvoted ? R.string.item_button_remove_upvote : R.string.item_button_upvote);
        holder.upvoteButton.setEnabled(!pending);
        holder.upvoteButton.setAlpha(pending ? 0.6f : 1.0f);
        holder.upvoteButton.setOnClickListener(v -> {
            if (pending || upvoteClickListener == null) {
                return;
            }

            pendingUpvoteIssueIds.add(issue.getDocumentId());
            int position = holder.getAdapterPosition();
            if (position != RecyclerView.NO_POSITION) {
                notifyItemChanged(position);
            }
            upvoteClickListener.onUpvoteClick(issue);
        });
    }
    private void bindWatchState(IssueViewHolder holder, IssueModel issue) {
        String userId = UserAccountModel.getInstance().getUserId();
        boolean isWatching = issue.isUserWatching(userId);
        holder.watchButton.setText(
                isWatching ? "watching" : "watch"
        );
        holder.watchButton.setOnClickListener(v -> {
            if (watchClickListener != null) {
                watchClickListener.onWatchClick(issue);
            }
        });
    }
    private void setBasicFeed(IssueViewHolder holder, Context context,
                              IssueModel issue, IssueStatus status,
                              boolean isTranslated, Map<String, String> translations) {
        String titleToShow = issue.getTitle();
        if (isTranslated && translations != null && translations.containsKey(KEY_TITLE)) {
            titleToShow = translations.get(KEY_TITLE);
        }
        holder.titleText.setText(titleToShow);

        holder.categoryText.setText(LanguageHelper
                .getTranslatedCategory(context, issue.getCategory()));
        holder.statusText.setText(LanguageHelper
                .getTranslatedStatus(context, status.getDisplayName()));
        holder.priorityText.setText(LanguageHelper
                .getTranslatedPriority(context, issue.getPriority()));
    }

    private void setExpandedFeed(IssueViewHolder holder, Context context, IssueModel issue,
                                 boolean isTranslated, Map<String, String> translations) {
        holder.creatorText.setText(context.getString(R.string.feed_text_creator)
                                   + ": " + issue.getCreatorUserName());

        holder.locationText.setText(context.getString(R.string.feed_text_location)
                                    + ": " + issue.getLocation());

        String descToShow = issue.getDescription();
        if (isTranslated && translations != null && translations.containsKey(KEY_DESCRIPTION)) {
            descToShow = translations.get(KEY_DESCRIPTION);
        }
        holder.descriptionText.setText(context.getString(R.string.feed_text_description)
                                       + ": " + descToShow);

        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a · MMM d, yyyy",
                Locale.getDefault());
        String time = issue.getTimestamp() != null
                ? sdf.format(issue.getTimestamp().toDate())
                : "";
        holder.timestampText.setText(context.getString(R.string.feed_text_created) + ": " + time);

        String imageUrl = issue.getImageUrl();

        renderUpdates(holder.updatesContainer, issue);

        // image
        if (imageUrl != null && !imageUrl.isEmpty()) {
            holder.issueImage.setVisibility(View.VISIBLE);
            new Thread(() -> {
                try {
                    URL url = new URL(imageUrl);
                    Bitmap bitmap = BitmapFactory.decodeStream(url.openStream());
                    holder.issueImage.post(() -> holder.issueImage.setImageBitmap(bitmap));
                } catch (IOException e) {
                    holder.issueImage.post(() -> holder.issueImage.setVisibility(View.GONE));
                }
            }).start();
        } else {
            holder.issueImage.setVisibility(View.GONE);
        }
    }

    private void setFeedBackgroundColor(IssueViewHolder holder, IssueModel issue) {
        String priority = issue.getPriority();
        FrameLayout border = holder.itemView.findViewById(R.id.border);
        if (priority != null) {
            if (priority.equals("Low")) {
                border.setBackgroundResource(R.drawable.green_border);
            } else if (priority.equals("Medium")) {
                border.setBackgroundResource(R.drawable.yellow_border);
            } else if (priority.equals("High")) {
                border.setBackgroundResource(R.drawable.red_border);
            }
        }
    }

    private void applyChangeStatusButtonColor(Button button, boolean selected) {
        if (selected) {
            button.setBackgroundColor(Color.parseColor("#8da450"));
        } else {
            button.setBackgroundColor(Color.parseColor("#6750a4"));
        }
    }

    private void renderUpdates(LinearLayout container, IssueModel issue) {
        Context context = container.getContext();
        container.removeAllViews();

        List<UpdateModel> updates = issue.getUpdates();
        if (updates == null || updates.isEmpty()) {
            TextView emptyText = new TextView(context);
            emptyText.setText(R.string.feed_text_no_updates);
            emptyText.setTextColor(Color.GRAY);
            container.addView(emptyText);
            return;
        }

        String issueId = issue.getDocumentId();
        boolean isTranslationMode = Boolean.TRUE.equals(translationModeMap.get(issueId));
        Map<String, String> translations = translatedContentsMap.get(issueId);

        LayoutInflater inflater = LayoutInflater.from(context);
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a · MMM d, yyyy",
                Locale.getDefault());

        for (int i = 0; i < updates.size(); i++) {
            UpdateModel update = updates.get(i);

            View updateView = inflater.inflate(R.layout.item_update, container, false);
            TextView headerText = updateView.findViewById(R.id.updateHeader);
            TextView contentText = updateView.findViewById(R.id.updateContent);

            String username = update.getAuthor() != null ? update.getAuthor() : "unknown";
            String typeLabel = "@" + LanguageHelper.getTranslatedUpdateType(
                    context, update.getType());
            String time = update.getTimestamp() != null
                    ? sdf.format(update.getTimestamp().toDate())
                    : "";

            String headerFull = username + " " + typeLabel + "  " + time;
            SpannableString spannable = new SpannableString(headerFull);

            int usernameEnd = username.length();
            spannable.setSpan(new StyleSpan(Typeface.BOLD),
                    0, usernameEnd, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            spannable.setSpan(new ForegroundColorSpan(Color.GRAY),
                    usernameEnd, headerFull.length(),
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);

            headerText.setText(spannable);


            String displayContent;
            String key = updateKey(i);

            if (isTranslationMode && translations != null && translations.containsKey(key)) {
                displayContent = translations.get(key);
            } else {
                displayContent = update.getContent();
            }
            contentText.setText(displayContent);

            container.addView(updateView);
        }
    }

    private void handleTranslateClick(IssueModel issue, IssueViewHolder holder) {
        String issueId = issue.getDocumentId();
        boolean currentMode = Boolean.TRUE.equals(translationModeMap.get(issueId));

        // Translation -> Original
        if (currentMode) {
            translationModeMap.put(issueId, false);
            notifyItemChanged(issueList.indexOf(issue));
            return;
        }


        // Translated once - in cache
        Map<String, String> existingTranslations = translatedContentsMap.get(issueId);
        if (existingTranslations != null && !existingTranslations.isEmpty()
                && translatedBefore(issue, existingTranslations)) {
            translationModeMap.put(issueId, true);
            notifyItemChanged(issueList.indexOf(issue));
            return;
        }


        // Initial translation
        List<TranslationTask> tasks = new ArrayList<>();

        tasks.add(new TranslationTask(KEY_TITLE, issue.getTitle()));
        tasks.add(new TranslationTask(KEY_DESCRIPTION, issue.getDescription()));

        List<UpdateModel> updates = issue.getUpdates();
        if (updates != null) {
            for (int i = 0; i < updates.size(); i++) {
                UpdateModel u = updates.get(i);
                if (u.getType() == UpdateModel.UpdateType.COMMENT
                        || u.getType() == UpdateModel.UpdateType.STAFF_NOTE) {
                    tasks.add(new TranslationTask(updateKey(i), u.getContent()));
                }
            }
        }

        List<Map.Entry<String, String>> items = new ArrayList<>();
        for (TranslationTask task : tasks) {
            items.add(new AbstractMap.SimpleEntry<>(task.key, task.originalText));
        }

        loadingIssueIds.add(issueId);
        notifyItemChanged(issueList.indexOf(issue));

        Context context = holder.itemView.getContext();
        TranslationRepository.getInstance().translate(items, context,
                new TranslationCallback() {
                    @Override
                    public void onSuccess(Map<String, String> translations) {
                        translatedContentsMap.put(issueId, translations);
                        translationModeMap.put(issueId, true);
                        loadingIssueIds.remove(issueId);

                        int position = issueList.indexOf(issue);
                        if (position >= 0) {
                            notifyItemChanged(position);
                        }
                    }

                    @Override
                    public void onError(String errorMessage) {
                        Map<String, String> fallback = new HashMap<>();
                        for (Map.Entry<String, String> e : items) {
                            fallback.put(e.getKey(), e.getValue());
                        }
                        translatedContentsMap.put(issueId, fallback);
                        translationModeMap.put(issueId, false);
                        loadingIssueIds.remove(issueId);

                        Toast.makeText(holder.itemView.getContext(),
                                R.string.issue_detail_translation_failed,
                                Toast.LENGTH_SHORT).show();

                        int position = issueList.indexOf(issue);
                        if (position >= 0) {
                            notifyItemChanged(position);
                        }
                    }
                });
    }

    private boolean translatedBefore(IssueModel issue, Map<String, String> cache) {
        if (cache == null) {
            return false;
        }

        if (!cache.containsKey(KEY_TITLE)) {
            return false;
        }

        if (!cache.containsKey(KEY_DESCRIPTION)) {
            return false;
        }

        List<UpdateModel> updates = issue.getUpdates();
        if (updates != null) {
            for (int i = 0; i < updates.size(); i++) {
                UpdateModel u = updates.get(i);

                boolean isTranslatable = u.getType() == UpdateModel.UpdateType.COMMENT
                        || u.getType() == UpdateModel.UpdateType.STAFF_NOTE;

                if (isTranslatable && !cache.containsKey(updateKey(i))) {
                    return false;
                }
            }
        }

        return true;
    }

    private static String updateKey(int index) {
        return "update_" + index;
    }

    @Override
    public int getItemCount() {
        return issueList.size();
    }

    public void updateList(List<IssueModel> newList) {
        this.issueList = newList;
        notifyDataSetChanged();
    }

    public void setUpvotePending(String issueId, boolean pending) {
        if (issueId == null || issueId.trim().isEmpty()) {
            return;
        }

        if (pending) {
            pendingUpvoteIssueIds.add(issueId);
        } else {
            pendingUpvoteIssueIds.remove(issueId);
        }

        int position = findIssuePosition(issueId);
        if (position >= 0) {
            notifyItemChanged(position);
        }
    }

    private int findIssuePosition(String issueId) {
        for (int i = 0; i < issueList.size(); i++) {
            if (issueId.equals(issueList.get(i).getDocumentId())) {
                return i;
            }
        }
        return -1;
    }

    public interface OnIssueClickListener {
        void onIssueClick(IssueModel issue);
    }

    public interface OnSubmitUpdateListener {
        void onSubmitUpdate(IssueModel issue, String comment,
                            String staffNote, boolean changeStatus);
    }

    public interface OnLogClickListener {
        void onLogClick(String issueId);
    }

    public interface OnUpvoteClickListener {
        void onUpvoteClick(IssueModel issue);
    }

    public interface OnDiscussionClickListener {
        void onDiscussionClick(String issueId);
    }
    public interface  OnWatchClickListener {
        void onWatchClick(IssueModel issue);
    }

    private static class TranslationTask {
        private final String key;
        private final String originalText;

        TranslationTask(String key, String originalText) {
            this.key = key;
            this.originalText = originalText;
        }
    }

    public static class IssueViewHolder extends RecyclerView.ViewHolder {
        // basic
        private final TextView titleText;
        private final TextView categoryText;
        private final TextView statusText;
        private final TextView priorityText;

        // expand
        private final LinearLayout expandedLayout;
        private final TextView creatorText;
        private final TextView timestampText;
        private final TextView locationText;
        private final TextView descriptionText;
        private final ImageView issueImage;

        // update
        private final Button addUpdateButton;
        private final LinearLayout updateFormLayout;
        private final EditText commentInput;
        private final LinearLayout staffOnlyLayout;
        private final Button changeStatusButton;
        private final EditText staffNoteInput;
        private final Button submitUpdateButton;
        private final LinearLayout updatesContainer;
        private final TextView translateButton;
        private final ProgressBar translateProgressBar;
        private final TextView btnViewLog;
        private final Button btnViewDiscussion;
        private final Button upvoteButton;
        private final TextView upvoteCountText;
        private final Button watchButton;

        public IssueViewHolder(View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.issueTitle);
            categoryText = itemView.findViewById(R.id.issueCategory);
            statusText = itemView.findViewById(R.id.issueStatus);
            priorityText = itemView.findViewById(R.id.issuePriority);

            expandedLayout = itemView.findViewById(R.id.expandedLayout);
            creatorText = itemView.findViewById(R.id.issueCreator);
            timestampText = itemView.findViewById(R.id.issueTimestamp);
            locationText = itemView.findViewById(R.id.issueLocation);
            descriptionText = itemView.findViewById(R.id.issueDescription);
            issueImage = itemView.findViewById(R.id.issueImage);

            addUpdateButton = itemView.findViewById(R.id.addUpdateButton);
            updateFormLayout = itemView.findViewById(R.id.updateFormLayout);
            commentInput = itemView.findViewById(R.id.commentInput);
            staffOnlyLayout = itemView.findViewById(R.id.staffOnlyLayout);
            changeStatusButton = itemView.findViewById(R.id.changeStatusButton);
            staffNoteInput = itemView.findViewById(R.id.staffNoteInput);
            submitUpdateButton = itemView.findViewById(R.id.submitUpdateButton);

            updatesContainer = itemView.findViewById(R.id.updatesContainer);
            translateButton = itemView.findViewById(R.id.translateButton);
            translateProgressBar = itemView.findViewById(R.id.translateProgressBar);
            btnViewLog = itemView.findViewById(R.id.btnViewLog);
            btnViewDiscussion = itemView.findViewById(R.id.btnViewDiscussion);
            upvoteButton = itemView.findViewById(R.id.upvoteButton);
            upvoteCountText = itemView.findViewById(R.id.upvoteCountText);
            watchButton = itemView.findViewById(R.id.watchButton);
        }
    }
}
