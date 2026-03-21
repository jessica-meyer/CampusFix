package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;

import java.util.ArrayList;
import java.util.List;

public class IssueAdapter extends RecyclerView.Adapter<IssueAdapter.IssueViewHolder> {

    private List<IssueModel> issues = new ArrayList<>();

    public void setIssues(List<IssueModel> newIssues) {
        issues = newIssues;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IssueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_issue, parent, false);
        return new IssueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IssueViewHolder holder, int position) {
        IssueModel issue = issues.get(position);

        holder.title.setText(issue.getTitle());
        holder.category.setText("Category: " + issue.getCategory());
        holder.location.setText("Location: " + issue.getLocation());
        holder.description.setText("Description: " + issue.getDescription());
    }

    @Override
    public int getItemCount() {
        return issues.size();
    }

    static class IssueViewHolder extends RecyclerView.ViewHolder {
        TextView title;
        TextView category;
        TextView location;
        TextView description;

        IssueViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            category = itemView.findViewById(R.id.tvCategory);
            location = itemView.findViewById(R.id.tvLocation);
            description = itemView.findViewById(R.id.tvDescription);
        }
    }
}