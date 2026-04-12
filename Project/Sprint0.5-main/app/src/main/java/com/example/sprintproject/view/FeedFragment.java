package com.example.sprintproject.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.viewmodel.FeedViewModel;
import com.example.sprintproject.viewmodel.IssueDetailViewModel;

import java.util.ArrayList;
import java.util.List;

public class FeedFragment extends Fragment {
    private FeedViewModel feedViewModel;
    private RecyclerView recyclerView;
    private IssueAdapter issueAdapter;
    private Spinner filterSpinner;
    private TextView emptyText;
    private IssueDetailViewModel detailViewModel;
    private String expandedIssueId = "";
    private List<IssueModel> issueList = new ArrayList<>();

    public FeedFragment() {

    }

    public static FeedFragment newInstance() {
        return new FeedFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        feedViewModel = new ViewModelProvider(this).get(FeedViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_feed, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        detailViewModel = new ViewModelProvider(this).get(IssueDetailViewModel.class);

        recyclerView = view.findViewById(R.id.recyclerViewIssues);
        filterSpinner = view.findViewById(R.id.etFilter);
        emptyText = view.findViewById(R.id.emptyText);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        issueAdapter = new IssueAdapter(
                new ArrayList<>(),
                new IssueAdapter.OnIssueClickListener() {
                    @Override
                    public void onIssueClick(IssueModel issue) {
                        expandedIssueId = issue.getDocumentId();
                        detailViewModel.startListeningForUpdates(issue.getDocumentId());
                    }

                    @Override
                    public void onAddUpdate(String issueId, String content) {
                        detailViewModel.addComment(issueId, content);
                    }

                    @Override
                    public void onStatusChange(String issueId, String newStatus) {
                        detailViewModel.changeStatus(issueId, newStatus);
                    }
                },
                (issue, comment, staffNote, changeStatus) -> {
                    feedViewModel.submitUpdate(issue, comment, staffNote, changeStatus);
                }
        );
        recyclerView.setAdapter(issueAdapter);

        detailViewModel.getUpdateList().observe(getViewLifecycleOwner(), updates -> {
            if (expandedIssueId == null || expandedIssueId.isEmpty() || issueList == null) return;
            if (updates != null) {
                boolean found = false;
                for (IssueModel issue : issueList) {
                    if (expandedIssueId.equals(issue.getDocumentId())) {
                        issue.setUpdates(updates);
                        found = true;
                        break;
                    }
                }
                if (found) {
                    issueAdapter.notifyDataSetChanged();
                }
            }
        });

        setupFilter();

        feedViewModel.getIssueList().observe(getViewLifecycleOwner(), issues -> {
            if (issues == null || issues.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyText.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyText.setVisibility(View.GONE);
                this.issueList = issues;
                issueAdapter.updateList(issues);
            }
        });

        feedViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        feedViewModel.getSubmitResults().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                Toast.makeText(getContext(), result, Toast.LENGTH_SHORT).show();
            }
        });

        feedViewModel.loadIssues();
    }

    private void setupFilter() {
        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();
                feedViewModel.filterByCategory(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }
}