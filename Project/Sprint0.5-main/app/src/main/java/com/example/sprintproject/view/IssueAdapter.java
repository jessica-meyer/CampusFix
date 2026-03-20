package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;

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

        holder.titleText.setText(issue.getTitle());
        holder.categoryText.setText(issue.getCategory());
        holder.statusText.setText(issue.getStatus());
        holder.priorityText.setText(issue.getPriority());

        String priority = issue.getPriority();
        if (priority != null) {
            // set priority color here
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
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
    }

    public static class IssueViewHolder extends RecyclerView.ViewHolder {
        private final TextView titleText;
        private final TextView categoryText;
        private final TextView statusText;
        private final TextView priorityText;

        public IssueViewHolder(@NonNull View itemView) {
            super(itemView);
            titleText = itemView.findViewById(R.id.issueTitle);
            categoryText = itemView.findViewById(R.id.issueCategory);
            statusText = itemView.findViewById(R.id.issueStatus);
            priorityText = itemView.findViewById(R.id.issuePriority);
        }
    }
}
