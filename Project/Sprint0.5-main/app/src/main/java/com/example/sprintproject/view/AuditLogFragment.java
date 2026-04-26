package com.example.sprintproject.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueRepository;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.model.UpvoteModel;
import com.example.sprintproject.model.UserAccountModel;

import java.util.ArrayList;
import java.util.List;

public class AuditLogFragment extends Fragment {
    private RecyclerView recyclerView;
    private AuditLogAdapter adapter;
    private final IssueRepository repository = new IssueRepository();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_audit_log, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.auditRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AuditLogAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        Spinner sortSpinner = view.findViewById(R.id.sortSpinner);
        String[] sortOptions = {"Sort by...", "Date", "Type", "User"};

        ArrayAdapter<CharSequence> spinnerAdapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.auditSortOptions,
                android.R.layout.simple_spinner_item
        );
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        sortSpinner.setAdapter(spinnerAdapter);

        String[] internalSortKeys = {"", "DATE", "TYPE", "USER"};

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position > 0) {
                    String mode = internalSortKeys[position];
                    List<UpdateModel> sorted = AuditLogFragment.sortLogs(adapter.getCurrentList(),
                            mode);
                    adapter.updateList(sorted);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        Button btnBack = view.findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> {
            Navigation.findNavController(v).navigateUp();
        });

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
                    UpdateModel.UpdateType.CREATION);
            creationRow.setTimestamp(issue.getTimestamp());
            masterLogList.add(creationRow);

            repository.getUpvotes(issueId, upvotes -> {
                for (UpvoteModel upvote : upvotes) {
                    UpdateModel upvoteRow = new UpdateModel(
                            upvote.getUserName(),
                            "Upvoted",
                            UpdateModel.UpdateType.UPVOTE);
                    upvoteRow.setTimestamp(upvote.getTimestamp());
                    masterLogList.add(upvoteRow);
                }

                repository.getWatchers(issueId, watchers -> {
                    for (UpvoteModel watch : watchers) {
                        UpdateModel watchRow = new UpdateModel(
                                watch.getUserName(),
                                "Watching Issue",
                                UpdateModel.UpdateType.WATCHER
                        );
                        watchRow.setTimestamp(watch.getTimestamp());
                        masterLogList.add(watchRow);
                    }

                    repository.getIssueUpdates(issueId, snapshot -> {
                        List<UpdateModel> dbUpdates = snapshot.toObjects(UpdateModel.class);
                        masterLogList.addAll(dbUpdates);
                        masterLogList.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
                        processAndDisplayLogs(masterLogList);
                    }, e -> Toast.makeText(getContext(), "Error loading updates",
                            Toast.LENGTH_SHORT).show());

                }, e -> Toast.makeText(getContext(), "Error loading watchers",
                        Toast.LENGTH_SHORT).show());
            }, e -> Toast.makeText(getContext(), "Error loading upvotes",
                    Toast.LENGTH_SHORT).show());
        }, e -> Toast.makeText(getContext(), "Error loading issue",
                Toast.LENGTH_SHORT).show());
    }

    private void processAndDisplayLogs(List<UpdateModel> masterLogList) {
        boolean isAdmin = UserAccountModel.getInstance().isAdmin();

        if (isAdmin) {
            adapter.updateList(masterLogList);
        } else {
            List<UpdateModel> studentViewList = new ArrayList<>();
            for (UpdateModel log : masterLogList) {
                if (log.getType() != UpdateModel.UpdateType.STAFF_NOTE) {
                    studentViewList.add(log);
                }
            }
            adapter.updateList(studentViewList);
        }
    }

    public static List<UpdateModel> sortLogs(List<UpdateModel> logs, String mode) {
        List<UpdateModel> sortedList = new ArrayList<>(logs);

        switch (mode) {
        case "DATE":
            sortedList.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
            break;
        case "TYPE":
            sortedList.sort((a, b) -> a.getType().compareTo(b.getType()));
            break;
        case "USER":
            sortedList.sort((a, b) -> a.getAuthor().compareTo(b.getAuthor()));
            break;
        default:
            sortedList.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));
            break;
        }
        return sortedList;
    }
}