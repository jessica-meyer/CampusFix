package com.example.sprintproject.view;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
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

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.IssueViewHolder> {
    private List<IssueModel> issueList;
    private final OnIssueClickListener listener;

    public IssueAdapter(List<IssueModel> issueList, OnIssueClickListener listener) {
        this.issueList = issueList;
        this.listener = listener;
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
        holder.categoryText.setText(issue.getCategory());
        holder.statusText.setText(status.getDisplayName());
        holder.priorityText.setText(issue.getPriority());

        // expanded
        holder.creatorText.setText("Creator: " + issue.getCreatorUserName());
        holder.locationText.setText("Location: " + issue.getLocation());
        holder.descriptionText.setText("Description: " + issue.getDescription());
        String time = issue.getTimestamp() != null ? issue.getTimestamp().toDate().toString() : "N/A";
        holder.timestampText.setText("Created: " + time);
        String imageUrl = issue.getImageUrl();
        List<UpdateModel> updates = issue.getUpdates();
        if(updates != null && !updates.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            for(UpdateModel update : updates) {
                builder.append(update.getType())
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

        holder.updateFormLayout.setVisibility(View.GONE);

        holder.addUpdateButton.setOnClickListener(v -> {
            if (holder.updateFormLayout.getVisibility() == View.VISIBLE) {
                holder.updateFormLayout.setVisibility(View.GONE);
            } else {
                holder.updateFormLayout.setVisibility(View.VISIBLE);
            }
        });

        holder.submitUpdateButton.setOnClickListener(v -> {
            String commentText = holder.commentInput.getText().toString().trim();
            if(!commentText.isEmpty()) {
                listener.onAddUpdate(issue.getDocumentId(), commentText);
                holder.commentInput.setText("");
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

        void onAddUpdate(String issueId, String content);

        void onStatusChange(String issueId, String newStatus);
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
        private final Button submitUpdateButton;
        private final EditText commentInput;
        private final TextView updatesHistoryText;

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
            submitUpdateButton = itemView.findViewById(R.id.submitUpdateButton);
            commentInput = itemView.findViewById(R.id.commentInput);
            updatesHistoryText = itemView.findViewById(R.id.updatesHistoryText);
        }
    }
}
