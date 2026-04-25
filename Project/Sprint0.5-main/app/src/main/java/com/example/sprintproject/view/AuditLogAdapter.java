package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sprintproject.R;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.ArrayList;
import java.util.List;

public class AuditLogAdapter extends RecyclerView.Adapter<AuditLogAdapter.ViewHolder> {

    private List<UpdateModel> logList = new ArrayList<>();

    public AuditLogAdapter(List<UpdateModel> logList) {
        this.logList = logList;
    }

    public void updateList(List<UpdateModel> newList) {
        this.logList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_audit_log, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        UpdateModel log = logList.get(position);
        boolean isAdmin = UserAccountModel.getInstance().isAdmin();

        holder.authorText.setText(log.getAuthor());
        holder.messageText.setText(getActionDescription(log));

        if (log.getTimestamp() != null) {
            String date = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
                    .format(log.getTimestamp().toDate());
            holder.dateText.setText(date);
        } else {
            holder.dateText.setText("N/A");
        }

        displayExtraDetails(holder, log, isAdmin);
    }

    private String getActionDescription(UpdateModel log) {
        switch (log.getType()) {
            case STATUS_CHANGE: return "Status Changed";
            case COMMENT: return "Comment Added";
            case STAFF_NOTE: return "Staff Note";
            case UPVOTE: return "Upvoted";
            case CREATION: return "Issue Created";
            default: return "Activity Recorded";
        }
    }

    private void displayExtraDetails(ViewHolder holder, UpdateModel log, boolean isAdmin) {
        holder.tvStaffUpdates.setVisibility(View.GONE);

        if (log.getType() == UpdateModel.UpdateType.STAFF_NOTE) {
            if (isAdmin) {
                holder.tvStaffUpdates.setVisibility(View.VISIBLE);
                holder.tvStaffUpdates.setText("Comment: " + log.getContent());
            } else {
                holder.tvStaffUpdates.setVisibility(View.VISIBLE);
                holder.tvStaffUpdates.setText("(Comment hidden)");
            }
        }
        else if (log.getType() == UpdateModel.UpdateType.STATUS_CHANGE) {
            holder.tvStaffUpdates.setVisibility(View.VISIBLE);
            holder.tvStaffUpdates.setText(log.getContent());
        }
        else if (log.getType() == UpdateModel.UpdateType.COMMENT) {
            holder.tvStaffUpdates.setVisibility(View.VISIBLE);
            holder.tvStaffUpdates.setText("Comment: " + log.getContent());
        }
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView authorText, messageText, dateText, tvStaffUpdates;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            authorText = itemView.findViewById(R.id.authorText);
            messageText = itemView.findViewById(R.id.messageText);
            dateText = itemView.findViewById(R.id.dateText);
            tvStaffUpdates = itemView.findViewById(R.id.tvStaffUpdates);
        }
    }

    public List<UpdateModel> getCurrentList() {
        return this.logList;
    }
}