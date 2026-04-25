package com.example.sprintproject.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.UpdateModel;

import java.util.ArrayList;
import java.util.List;

public class AuditLogFragment extends Fragment {
    private RecyclerView recyclerView;
    private AuditLogAdapter adapter;
    private final IssueRepository repository = new IssueRepository();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_audit_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Navigation.findNavController(v).navigateUp();
        });

        recyclerView = view.findViewById(R.id.auditRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AuditLogAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        String issueId = getArguments() != null ? getArguments().getString("issueId") : null;

        if (issueId != null) {
            loadData(issueId);
        } else {
            Toast.makeText(getContext(), "Error: No Issue ID found!", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadData(String issueId) {
        repository.getSingleIssue(issueId, issue -> {
            List<UpdateModel> masterLogList = new ArrayList<>();

            UpdateModel creationRow = new UpdateModel(
                    issue.getCreatorUserName(),
                    "Issue Created",
                    UpdateModel.UpdateType.CREATION
            );
            creationRow.setTimestamp(issue.getTimestamp());
            masterLogList.add(creationRow);

            if (issue.getUpvoters() != null) {
                for (String username : issue.getUpvoters().values()) {
                    UpdateModel upvoteRow = new UpdateModel(
                            username,
                            "Upvoted",
                            UpdateModel.UpdateType.UPVOTE
                    );
                    // FIX TIMESTAMP
                    upvoteRow.setTimestamp(issue.getTimestamp());
                    masterLogList.add(upvoteRow);
                }
            }

            repository.getIssueUpdates(issueId, snapshot -> {
                List<UpdateModel> dbUpdates = snapshot.toObjects(UpdateModel.class);
                masterLogList.addAll(dbUpdates);
                masterLogList.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
                adapter.updateList(masterLogList);
            }, e -> Toast.makeText(getContext(), "Error loading updates", Toast.LENGTH_SHORT).show());

        }, e -> Toast.makeText(getContext(), "Error loading issue", Toast.LENGTH_SHORT).show());
    }
}