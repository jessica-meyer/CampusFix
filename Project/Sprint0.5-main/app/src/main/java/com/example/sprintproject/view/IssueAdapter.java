package com.example.sprintproject.view;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.util.LanguageHelper;

import java.io.IOException;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.IssueViewHolder> {
    public interface OnLogClickListener {
        void onLogClick(String issueId);
    }
    private List<IssueModel> issueList;
    private final OnIssueClickListener listener;
    private final OnSubmitUpdateListener submitListener;
    private final Map<String, Boolean> statusChangeSelectionMap = new HashMap<>();

    private final OnLogClickListener logClickListener;

    public IssueAdapter(List<IssueModel> issueList, OnIssueClickListener listener,
                        OnSubmitUpdateListener submitListener, OnLogClickListener logClickListener) {
        this.issueList = issueList;
        this.listener = listener;
        this.submitListener = submitListener;
        this.logClickListener = logClickListener;
    }

    @Override
    public IssueViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_issue, parent, false);
        return new IssueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(IssueViewHolder holder, int position) {
        IssueModel issue = issueList.get(position);
        IssueStatus status = IssueStatus.fromDisplayName(issue.getStatus());

        // basic
        holder.titleText.setText(issue.getTitle());

        Context context = holder.itemView.getContext();
        holder.categoryText.setText(LanguageHelper.getTranslatedCategory(context, issue.getCategory()));
        holder.statusText.setText(LanguageHelper.getTranslatedStatus(context, status.getDisplayName()));
        holder.priorityText.setText(LanguageHelper.getTranslatedPriority(context, issue.getPriority()));

        // expanded
        holder.creatorText.setText("Creator: " + issue.getCreatorUserName());
        holder.locationText.setText("Location: " + issue.getLocation());
        holder.descriptionText.setText("Description: " + issue.getDescription());
        String time = issue.getTimestamp() != null ? issue.getTimestamp().
                toDate().toString() : "N/A";
        holder.timestampText.setText("Created: " + time);
        String imageUrl = issue.getImageUrl();
        List<UpdateModel> updates = issue.getUpdates();
        if (updates != null && !updates.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            for (UpdateModel update : updates) {
                builder.append("Updated at: ")
                        .append(update.getTimestamp().toDate())
                        .append("\n")
                        .append(update.getType())
                        .append(" - ")
                        .append(update.getAuthor())
                        .append(": ")
                        .append(update.getContent())
                        .append("\n");
            }
            holder.updatesHistoryText.setText(builder.toString());
            holder.updatesHistoryText.setVisibility(View.VISIBLE);
        } else {
            holder.updatesHistoryText.setText("No updates.");
        }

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

        // Update
        holder.updateFormLayout.setVisibility(View.GONE);

        boolean isStaff = UserAccountModel.getInstance().isAdmin();
        holder.staffOnlyLayout.setVisibility(isStaff ? View.VISIBLE : View.GONE);

        // Change Status
        if (isStaff) {
            IssueStatus nextStatus = status.getNext();

            if (nextStatus != null) {
                holder.changeStatusButton.setText(
                        "Change Status to " + nextStatus.getDisplayName());
                holder.changeStatusButton.setVisibility(View.VISIBLE);

                String issueId = issue.getDocumentId();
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

        holder.addUpdateButton.setOnClickListener(v -> {
            if (holder.updateFormLayout.getVisibility() == View.VISIBLE) {
                holder.updateFormLayout.setVisibility(View.GONE);
            } else {
                holder.updateFormLayout.setVisibility(View.VISIBLE);
            }
        });

        // Submit update button
        holder.submitUpdateButton.setOnClickListener(v -> {
            String issueId = issue.getDocumentId();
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
    }

    private void applyChangeStatusButtonColor(Button button, boolean selected) {
        if (selected) {
            button.setBackgroundColor(Color.parseColor("#8da450"));
        } else {
            button.setBackgroundColor(Color.parseColor("#6750a4"));
        }
    }

    @Override
    public int getItemCount() {
        return issueList.size();
    }

    public void updateList(List<IssueModel> newList) {
        this.issueList = newList;
        notifyDataSetChanged();
    }

    public interface OnIssueClickListener {
        void onIssueClick(IssueModel issue);
    }

    public interface OnSubmitUpdateListener {
        void onSubmitUpdate(IssueModel issue, String comment,
                            String staffNote, boolean changeStatus);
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
        private final TextView updatesHistoryText;
        private final Button btnViewLog;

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
            updatesHistoryText = itemView.findViewById(R.id.updatesHistoryText);
            btnViewLog = itemView.findViewById(R.id.btnViewLog);
        }
    }
}
