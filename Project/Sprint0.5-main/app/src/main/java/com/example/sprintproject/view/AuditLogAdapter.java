package com.example.sprintproject.view;

import android.content.Context;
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
        Context context = holder.itemView.getContext();
        UpdateModel log = logList.get(position);
        boolean isAdmin = UserAccountModel.getInstance().isAdmin();

        holder.authorText.setText(log.getAuthor());
        holder.messageText.setText(getActionDescription(log, context));

        if (log.getTimestamp() != null) {
            String date = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",
                    java.util.Locale.getDefault())
                    .format(log.getTimestamp().toDate());
            holder.dateText.setText(date);
        } else {
            holder.dateText.setText("N/A");
        }

        displayExtraDetails(holder, log, isAdmin, context);
    }

    private String getActionDescription(UpdateModel log, Context context) {
        switch (log.getType()) {
        case STATUS_CHANGE: return context.getString(R.string.update_type_status_change);
        case COMMENT: return context.getString(R.string.update_type_comment);
        case STAFF_NOTE: return context.getString(R.string.update_type_staff_note);
        case UPVOTE: return context.getString(R.string.audit_action_upvoted);
        case CREATION: return context.getString(R.string.audit_action_issue_created);
        case WATCHER: return context.getString(R.string.audit_action_watch);
        default: return context.getString(R.string.audit_action_default);
        }
    }

    private void displayExtraDetails(ViewHolder holder, UpdateModel log,
                                     boolean isAdmin, Context context) {
        holder.tvStaffUpdates.setVisibility(View.GONE);

        if (log.getType() == UpdateModel.UpdateType.STAFF_NOTE) {
            if (isAdmin) {
                holder.tvStaffUpdates.setVisibility(View.VISIBLE);
                holder.tvStaffUpdates.setText(context.getString(R.string.update_type_comment) + ": "
                        + log.getContent());
            } else {
                holder.tvStaffUpdates.setVisibility(View.VISIBLE);
                holder.tvStaffUpdates.setText(R.string.audit_text_comment_hidden);
            }
        } else if (log.getType() == UpdateModel.UpdateType.STATUS_CHANGE) {
            holder.tvStaffUpdates.setVisibility(View.VISIBLE);
            holder.tvStaffUpdates.setText(log.getContent());
        } else if (log.getType() == UpdateModel.UpdateType.COMMENT) {
            holder.tvStaffUpdates.setVisibility(View.VISIBLE);
            holder.tvStaffUpdates.setText(context.getString(R.string.update_type_comment) + ": "
                    + log.getContent());
        }
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public List<UpdateModel> getCurrentList() {
        return this.logList;
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        private TextView authorText;
        private TextView messageText;
        private TextView dateText;
        private TextView tvStaffUpdates;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            authorText = itemView.findViewById(R.id.authorText);
            messageText = itemView.findViewById(R.id.messageText);
            dateText = itemView.findViewById(R.id.dateText);
            tvStaffUpdates = itemView.findViewById(R.id.tvStaffUpdates);
        }
    }

}