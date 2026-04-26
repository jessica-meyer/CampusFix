package com.example.sprintproject.view;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.DiscussionMessage;
import com.example.sprintproject.model.DiscussionThreadItem;
import com.example.sprintproject.model.UserAccountModel;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class DiscussionAdapter extends RecyclerView.Adapter<DiscussionAdapter.ViewHolder> {
    private static final int INDENT_DP = 18;
    private static final int MAX_INDENT_LEVEL = 4;

    private final List<DiscussionThreadItem> items = new ArrayList<>();
    private final DiscussionActionListener listener;

    public DiscussionAdapter(DiscussionActionListener listener) {
        this.listener = listener;
    }

    public void updateItems(List<DiscussionThreadItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_discussion_message, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        DiscussionThreadItem item = items.get(position);
        DiscussionMessage message = item.getMessage();
        Context context = holder.itemView.getContext();
        UserAccountModel currentUser = UserAccountModel.getInstance();

        bindIndent(holder, context, item.getDepth());
        holder.authorText.setText(message.getAuthorName());
        holder.roleText.setText(message.getAuthorRole());
        holder.roleText.setTypeface(holder.roleText.getTypeface(), Typeface.BOLD);

        if (message.getCreatedAt() != null) {
            String timestamp = new SimpleDateFormat("h:mm a · MMM d, yyyy", Locale.getDefault())
                    .format(message.getCreatedAt().toDate());
            holder.timestampText.setText(timestamp);
        } else {
            holder.timestampText.setText(R.string.discussion_text_sending);
        }

        holder.contentText.setText(message.getDisplayContent());
        holder.deletedText.setVisibility(message.isDeleted() ? View.VISIBLE : View.GONE);
        holder.editedText.setVisibility(message.isEdited() && !message.isDeleted()
                ? View.VISIBLE : View.GONE);
        holder.replyTag.setVisibility(message.hasParent() ? View.VISIBLE : View.GONE);

        holder.replyButton.setOnClickListener(v -> listener.onReply(message));

        boolean canEdit = !message.isDeleted()
                && message.getAuthorId() != null
                && message.getAuthorId().equals(currentUser.getUserId());
        holder.editButton.setVisibility(canEdit ? View.VISIBLE : View.GONE);
        holder.editButton.setOnClickListener(v -> listener.onEdit(message));

        boolean canDelete = !message.isDeleted() && ((message.getAuthorId() != null
                && message.getAuthorId().equals(currentUser.getUserId()))
                || currentUser.isAdmin());
        holder.deleteButton.setVisibility(canDelete ? View.VISIBLE : View.GONE);
        holder.deleteButton.setOnClickListener(v -> listener.onDelete(message));
    }

    private void bindIndent(ViewHolder holder, Context context, int depth) {
        int clampedDepth = Math.min(depth, MAX_INDENT_LEVEL);
        int indentPx = Math.round(clampedDepth * INDENT_DP
                * context.getResources().getDisplayMetrics().density);
        RecyclerView.LayoutParams params =
                (RecyclerView.LayoutParams) holder.itemView.getLayoutParams();
        if (params == null) {
            params = new RecyclerView.LayoutParams(
                    RecyclerView.LayoutParams.MATCH_PARENT,
                    RecyclerView.LayoutParams.WRAP_CONTENT
            );
        }
        params.setMarginStart(indentPx);
        holder.itemView.setLayoutParams(params);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public interface DiscussionActionListener {
        void onReply(DiscussionMessage message);

        void onEdit(DiscussionMessage message);

        void onDelete(DiscussionMessage message);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView authorText;
        private final TextView roleText;
        private final TextView timestampText;
        private final TextView contentText;
        private final TextView editedText;
        private final TextView deletedText;
        private final TextView replyTag;
        private final TextView replyButton;
        private final TextView editButton;
        private final TextView deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            authorText = itemView.findViewById(R.id.discussionAuthorText);
            roleText = itemView.findViewById(R.id.discussionRoleText);
            timestampText = itemView.findViewById(R.id.discussionTimestampText);
            contentText = itemView.findViewById(R.id.discussionContentText);
            editedText = itemView.findViewById(R.id.discussionEditedText);
            deletedText = itemView.findViewById(R.id.discussionDeletedText);
            replyTag = itemView.findViewById(R.id.discussionReplyTag);
            replyButton = itemView.findViewById(R.id.discussionReplyButton);
            editButton = itemView.findViewById(R.id.discussionEditButton);
            deleteButton = itemView.findViewById(R.id.discussionDeleteButton);
        }
    }
}
