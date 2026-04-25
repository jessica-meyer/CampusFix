package com.example.sprintproject.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.sprintproject.R;
import com.example.sprintproject.model.UpdateModel;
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

        holder.authorText.setText(log.getAuthor());
        holder.messageText.setText(log.getContent());

        if (log.getType() == UpdateModel.UpdateType.AUDIT_EVENT) {
            holder.stateContainer.setVisibility(View.VISIBLE);
            holder.beforeText.setText("Before: " + log.getBeforeState());
            holder.afterText.setText("After: " + log.getAfterState());
        } else {
            holder.stateContainer.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return logList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView authorText, messageText, beforeText, afterText;
        View stateContainer;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            authorText = itemView.findViewById(R.id.authorText);
            messageText = itemView.findViewById(R.id.messageText);
            beforeText = itemView.findViewById(R.id.beforeText);
            afterText = itemView.findViewById(R.id.afterText);
            stateContainer = itemView.findViewById(R.id.stateContainer);
        }
    }
}