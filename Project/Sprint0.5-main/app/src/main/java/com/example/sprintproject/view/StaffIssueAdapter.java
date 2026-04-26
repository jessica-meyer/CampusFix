package com.example.sprintproject.view;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.util.LanguageHelper;

import java.util.List;

public class StaffIssueAdapter extends
        RecyclerView.Adapter<StaffIssueAdapter.StaffIssueViewHolder> {

    private List<IssueModel> issueList;
    private final OnIssueClickListener listener;

    public StaffIssueAdapter(List<IssueModel> issueList, OnIssueClickListener listener) {
        this.issueList = issueList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public StaffIssueViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_staff_issue, parent, false);
        return new StaffIssueViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StaffIssueViewHolder holder, int position) {
        Context context = holder.itemView.getContext();
        IssueModel issue = issueList.get(position);

        holder.issueNameText.setText(issue.getTitle());

        String assignedStaff = issue.getAssignedStaff();
        holder.assignedStaffText.setText(
                assignedStaff == null || assignedStaff.isEmpty()
                        ? context.getString(R.string.staff_text_unassigned) : assignedStaff
        );

        String status = issue.getStatus();
        holder.statusText.setText(
                status == null || status.isEmpty()
                        ? context.getString(R.string.staff_text_open)
                        : LanguageHelper.getTranslatedStatus(context, status)
        );

        String staffUpdate = issue.getStaffUpdate();
        holder.staffUpdatesText.setText(
                context.getString(R.string.staff_text_staff_update)
                        + ": "
                        + ((staffUpdate == null || staffUpdate.isEmpty()) ? "No updates yet."
                        : staffUpdate)
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onIssueClick(issue);
            }
        });
    }

    @Override
    public int getItemCount() {
        return issueList == null ? 0 : issueList.size();
    }

    public void updateList(List<IssueModel> newList) {
        this.issueList = newList;
        notifyDataSetChanged();
    }

    public interface OnIssueClickListener {
        void onIssueClick(IssueModel issue);
    }
    static class StaffIssueViewHolder extends RecyclerView.ViewHolder {
        private final TextView issueNameText;
        private final TextView assignedStaffText;
        private final TextView statusText;
        private final TextView staffUpdatesText;

        public StaffIssueViewHolder(@NonNull View itemView) {
            super(itemView);
            issueNameText = itemView.findViewById(R.id.tvIssueName);
            assignedStaffText = itemView.findViewById(R.id.tvAssignedStaff);
            statusText = itemView.findViewById(R.id.tvIssueStatus);
            staffUpdatesText = itemView.findViewById(R.id.tvStaffUpdates);
        }
    }
}
