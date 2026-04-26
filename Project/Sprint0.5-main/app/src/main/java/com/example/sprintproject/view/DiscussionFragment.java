package com.example.sprintproject.view;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.DiscussionMessage;
import com.example.sprintproject.viewmodel.DiscussionViewModel;

public class DiscussionFragment extends Fragment implements
        DiscussionAdapter.DiscussionActionListener {
    private DiscussionViewModel viewModel;
    private DiscussionAdapter adapter;
    private RecyclerView recyclerView;
    private EditText inputMessage;
    private TextView issueTitleText;
    private TextView replyContextText;
    private Button clearReplyButton;
    private Button sendButton;
    private Button loadMoreButton;
    private ProgressBar loadingIndicator;

    private String issueId;
    private DiscussionMessage replyingToMessage;
    private DiscussionMessage editingMessage;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_discussion, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DiscussionViewModel.class);
        issueId = getArguments() != null ? getArguments().getString("issueId") : null;

        bindViews(view);
        setupRecycler();
        setupObservers();
        setupActions(view);

        viewModel.start(issueId);
    }

    private void bindViews(View view) {
        recyclerView = view.findViewById(R.id.discussionRecyclerView);
        inputMessage = view.findViewById(R.id.discussionInput);
        issueTitleText = view.findViewById(R.id.discussionIssueTitle);
        replyContextText = view.findViewById(R.id.discussionReplyContext);
        clearReplyButton = view.findViewById(R.id.discussionClearReplyButton);
        sendButton = view.findViewById(R.id.discussionSendButton);
        loadMoreButton = view.findViewById(R.id.discussionLoadMoreButton);
        loadingIndicator = view.findViewById(R.id.discussionLoadingIndicator);
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new DiscussionAdapter(this);
        recyclerView.setAdapter(adapter);
    }

    private void setupObservers() {
        viewModel.getThreadItems().observe(getViewLifecycleOwner(), items -> {
            adapter.updateItems(items);
            if (items != null
                    && !items.isEmpty()
                    && !Boolean.TRUE.equals(viewModel.getLoadingMore().getValue())) {
                recyclerView.scrollToPosition(items.size() - 1);
            }
        });

        viewModel.getLoading().observe(getViewLifecycleOwner(), isLoading ->
                loadingIndicator.setVisibility(Boolean.TRUE.equals(isLoading)
                        ? View.VISIBLE : View.GONE));

        viewModel.getLoadingMore().observe(getViewLifecycleOwner(), isLoadingMore ->
                loadMoreButton.setEnabled(!Boolean.TRUE.equals(isLoadingMore)));

        viewModel.getHasMoreMessages().observe(getViewLifecycleOwner(), hasMore ->
                loadMoreButton.setVisibility(Boolean.TRUE.equals(hasMore)
                        ? View.VISIBLE : View.GONE));

        viewModel.getIssueTitle().observe(getViewLifecycleOwner(), title -> {
            if (title == null || title.trim().isEmpty()) {
                issueTitleText.setText(R.string.discussion_title_default);
            } else {
                issueTitleText.setText(getString(R.string.discussion_title_issue, title));
            }
        });

        viewModel.getInfoMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                viewModel.consumeInfoMessage();
                editingMessage = null;
                replyingToMessage = null;
                inputMessage.setText("");
                updateComposerState();
            }
        });

        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                viewModel.consumeErrorMessage();
            }
        });
    }

    private void setupActions(View view) {
        Button backButton = view.findViewById(R.id.discussionBackButton);
        backButton.setOnClickListener(v -> Navigation.findNavController(v).navigateUp());

        clearReplyButton.setOnClickListener(v -> {
            replyingToMessage = null;
            editingMessage = null;
            inputMessage.setText("");
            updateComposerState();
        });

        sendButton.setOnClickListener(v -> submitComposer());
        loadMoreButton.setOnClickListener(v -> viewModel.loadMoreMessages());
    }

    private void submitComposer() {
        String text = inputMessage.getText().toString();
        if (editingMessage != null) {
            viewModel.editMessage(editingMessage, text);
            return;
        }

        String parentId = replyingToMessage == null ? "" : replyingToMessage.getDocumentId();
        viewModel.sendMessage(text, parentId);
    }

    private void updateComposerState() {
        if (editingMessage != null) {
            replyContextText.setVisibility(View.VISIBLE);
            clearReplyButton.setVisibility(View.VISIBLE);
            replyContextText.setText(getString(
                    R.string.discussion_editing_message,
                    safeAuthor(editingMessage)));
            sendButton.setText(R.string.discussion_button_save);
            return;
        }

        if (replyingToMessage != null) {
            replyContextText.setVisibility(View.VISIBLE);
            clearReplyButton.setVisibility(View.VISIBLE);
            replyContextText.setText(getString(
                    R.string.discussion_replying_to,
                    safeAuthor(replyingToMessage)));
            sendButton.setText(R.string.discussion_button_send);
            return;
        }

        replyContextText.setVisibility(View.GONE);
        clearReplyButton.setVisibility(View.GONE);
        replyContextText.setText("");
        sendButton.setText(R.string.discussion_button_send);
    }

    private String safeAuthor(DiscussionMessage message) {
        if (message == null || message.getAuthorName() == null
                || message.getAuthorName().trim().isEmpty()) {
            return getString(R.string.discussion_author_unknown);
        }
        return message.getAuthorName();
    }

    @Override
    public void onReply(DiscussionMessage message) {
        editingMessage = null;
        replyingToMessage = message;
        inputMessage.setText("");
        inputMessage.requestFocus();
        updateComposerState();
    }

    @Override
    public void onEdit(DiscussionMessage message) {
        replyingToMessage = null;
        editingMessage = message;
        inputMessage.setText(message.getContent());
        inputMessage.setSelection(inputMessage.getText().length());
        inputMessage.requestFocus();
        updateComposerState();
    }

    @Override
    public void onDelete(DiscussionMessage message) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.discussion_delete_title)
                .setMessage(R.string.discussion_delete_message)
                .setPositiveButton(R.string.discussion_delete_confirm,
                        (dialog, which) -> {
                            if (editingMessage != null
                                    && message.getDocumentId() != null
                                    && message.getDocumentId().equals(editingMessage.
                                    getDocumentId())) {
                                editingMessage = null;
                                inputMessage.setText("");
                            }
                            if (replyingToMessage != null
                                    && message.getDocumentId() != null
                                    && message.getDocumentId().equals(replyingToMessage.
                                    getDocumentId())) {
                                replyingToMessage = null;
                            }
                            updateComposerState();
                            viewModel.deleteMessage(message);
                        })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
}
