package com.example.sprintproject.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.UpdateModel;
import com.example.sprintproject.util.LanguageHelper;
import com.example.sprintproject.viewmodel.FeedViewModel;
import com.example.sprintproject.viewmodel.IssueDetailViewModel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeedFragment extends Fragment {
    private FeedViewModel feedViewModel;
    private RecyclerView recyclerView;
    private IssueAdapter issueAdapter;
    private Spinner filterSpinner;
    private Spinner sortSpinner;
    private TextView emptyText;
    private IssueDetailViewModel detailViewModel;
    private String expandedIssueId = "";
    private List<IssueModel> issueList = new ArrayList<>();

    public FeedFragment() {
        // basic constructor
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

        initViewModels();
        setupViews(view);
        setupRecycler();
        setupObservers();
        setupFilter();

        feedViewModel.loadIssues();
    }

    private void initViewModels() {
        detailViewModel = new ViewModelProvider(this).get(IssueDetailViewModel.class);
    }

    private void setupViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerViewIssues);
        filterSpinner = view.findViewById(R.id.etFilter);
        sortSpinner = view.findViewById(R.id.spinnerSort);
        emptyText = view.findViewById(R.id.emptyText);
        ImageButton btnNotifications = view.findViewById(R.id.btnNotifications);
        btnNotifications.setOnClickListener(v -> {
            Navigation.findNavController(v)
                    .navigate(R.id.action_feedFragment_to_notificationsFragment);
        });
    }

    private void setupRecycler() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        issueAdapter = new IssueAdapter(
                new ArrayList<>(),
                this::onIssueSelected,
                this::onUpdateSubmitted,
                this::openAuditLog,
                this::openDiscussion,
                this::onUpvoteClicked,
                this::onWatchClicked
        );
        recyclerView.setAdapter(issueAdapter);
    }

    private void setupObservers() {
        feedViewModel.getIssueList().observe(getViewLifecycleOwner(), this::handleIssueListUpdate);
        detailViewModel.getUpdateList().observe(getViewLifecycleOwner(), this::handleUpdates);

        feedViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        detailViewModel.getSubmitResults().observe(getViewLifecycleOwner(), result -> {
            if (result != null) {
                Toast.makeText(getContext(), result, Toast.LENGTH_SHORT).show();
            }
        });

        detailViewModel.getUpvoteResults().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                return;
            }

            issueAdapter.setUpvotePending(result.getIssueId(), false);
            if (!result.isSuccessful() && result.getMessage() != null) {
                Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
        detailViewModel.getWatchResults().observe(getViewLifecycleOwner(), result -> {
            if (result == null) {
                return;
            }
            issueAdapter.notifyDataSetChanged();
            if (!result.isSuccessful() && result.getMessage() != null) {
                Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void onIssueSelected(IssueModel issue) {
        expandedIssueId = issue.getDocumentId();
        detailViewModel.startListeningForUpdates(issue.getDocumentId());
    }

    private void onUpdateSubmitted(IssueModel issue, String comment, String staffNote,
                                   boolean changeStatus) {
        detailViewModel.submitUpdate(issue, comment, staffNote, changeStatus);
    }

    private void onUpvoteClicked(IssueModel issue) {
        if (issue == null || issue.getDocumentId() == null) {
            return;
        }

        issueAdapter.setUpvotePending(issue.getDocumentId(), true);
        detailViewModel.toggleUpvote(issue);
    }
    private void onWatchClicked(IssueModel issue) {
        if (issue == null || issue.getDocumentId() == null) {
            return;
        }
        detailViewModel.toggleWatch(issue);
    }
    private void openAuditLog(String issueId) {
        Bundle args = new Bundle();
        args.putString("issueId", issueId);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_feedFragment_to_auditLogFragment, args);
    }

    private void openDiscussion(String issueId) {
        Bundle args = new Bundle();
        args.putString("issueId", issueId);
        Navigation.findNavController(requireView())
                .navigate(R.id.action_feedFragment_to_discussionFragment, args);
    }

    private void handleIssueListUpdate(List<IssueModel> issues) {
        if (issues == null || issues.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyText.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyText.setVisibility(View.GONE);
            List<IssueModel> mergedIssues = mergeIssueUiState(issues);
            this.issueList = mergedIssues;
            issueAdapter.updateList(mergedIssues);
        }
    }

    private void handleUpdates(List<UpdateModel> updates) {
        if (expandedIssueId == null || expandedIssueId.isEmpty() || issueList == null
                || updates == null) {
            return;
        }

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

    private List<IssueModel> mergeIssueUiState(List<IssueModel> issues) {
        Map<String, IssueModel> existingById = new HashMap<>();
        for (IssueModel existing : issueList) {
            existingById.put(existing.getDocumentId(), existing);
        }

        List<IssueModel> merged = new ArrayList<>();
        for (IssueModel incoming : issues) {
            IssueModel existing = existingById.get(incoming.getDocumentId());
            if (existing != null) {
                incoming.setExpanded(existing.isExpanded());
                incoming.setUpdates(existing.getUpdates());
            }
            merged.add(incoming);
        }
        return merged;
    }

    private void setupFilter() {
        filterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String englishCategory = LanguageHelper.getEnglishValueByPos(
                        requireContext(), R.array.filterCategories, position);
                feedViewModel.filterByCategory(englishCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // do nothing
            }
        });

        sortSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                feedViewModel.sortByOption(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // do nothing
            }
        });
    }
}
