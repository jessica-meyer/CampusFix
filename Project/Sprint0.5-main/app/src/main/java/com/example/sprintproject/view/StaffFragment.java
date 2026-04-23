package com.example.sprintproject.view;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.model.IssueModel;
import com.example.sprintproject.model.IssueStatus;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.viewmodel.IssueDetailViewModel;
import com.example.sprintproject.viewmodel.StaffViewModel;

import java.util.ArrayList;
import java.util.List;

public class StaffFragment extends Fragment {

    private StaffViewModel staffViewModel;
    private IssueDetailViewModel issueDetailViewModel;

    private RecyclerView recyclerView;
    private StaffIssueAdapter staffIssueAdapter;
    private TextView emptyText;

    private TextView selectedIssueTitle;
    private Spinner statusSpinner;
    private EditText assignedStaffEditText;
    private EditText staffUpdateEditText;
    private Button updateButton;

    private IssueModel selectedIssue;
    private List<String> allowedStatuses;

    public StaffFragment() {
    }

    public static StaffFragment newInstance() {
        return new StaffFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        staffViewModel = new ViewModelProvider(this).get(StaffViewModel.class);
        issueDetailViewModel = new ViewModelProvider(this).get(IssueDetailViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_staff, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        bindViews(view);
        setupRecyclerView();
        observeViewModels();
        setupListeners();

        staffViewModel.startListening();
    }

    private void bindViews(@NonNull View view) {
        recyclerView = view.findViewById(R.id.recyclerViewStaffIssues);
        emptyText = view.findViewById(R.id.emptyStaffText);
        selectedIssueTitle = view.findViewById(R.id.tvSelectedIssueTitle);
        statusSpinner = view.findViewById(R.id.spinnerStaffStatus);
        assignedStaffEditText = view.findViewById(R.id.etAssignedStaff);
        staffUpdateEditText = view.findViewById(R.id.etStaffUpdate);
        updateButton = view.findViewById(R.id.btnUpdateStaff);
    }

    private void setupRecyclerView() {
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        staffIssueAdapter = new StaffIssueAdapter(new ArrayList<>(), this::populateEditorForIssue);
        recyclerView.setAdapter(staffIssueAdapter);
    }

    private void observeViewModels() {
        staffViewModel.getIssueList().observe(getViewLifecycleOwner(),
                this::handleIssueListChanged);
        staffViewModel.getErrorMessage().observe(getViewLifecycleOwner(), this::showToastIfNotNull);
        issueDetailViewModel.getErrorMessage().observe(getViewLifecycleOwner(),
                this::showToastIfNotNull);
    }

    private void setupListeners() {
        updateButton.setOnClickListener(v -> saveSelectedIssueChanges());
    }

    private void handleIssueListChanged(List<IssueModel> issues) {
        if (issues == null || issues.isEmpty()) {
            showEmptyState();
            return;
        }

        showIssueList(issues);
        refreshSelectedIssue(issues);
    }

    private void showEmptyState() {
        recyclerView.setVisibility(View.GONE);
        emptyText.setVisibility(View.VISIBLE);
    }

    private void showIssueList(List<IssueModel> issues) {
        recyclerView.setVisibility(View.VISIBLE);
        emptyText.setVisibility(View.GONE);
        staffIssueAdapter.updateList(issues);
    }

    private void refreshSelectedIssue(List<IssueModel> issues) {
        if (selectedIssue == null) {
            return;
        }

        IssueModel updatedIssue = findMatchingSelectedIssue(issues);
        if (updatedIssue != null) {
            selectedIssue = updatedIssue;
            populateEditorForIssue(updatedIssue);
        }
    }

    @Nullable
    private IssueModel findMatchingSelectedIssue(List<IssueModel> issues) {
        String selectedIssueId = selectedIssue.getDocumentId();
        if (selectedIssueId == null) {
            return null;
        }

        for (IssueModel issue : issues) {
            if (selectedIssueId.equals(issue.getDocumentId())) {
                return issue;
            }
        }

        return null;
    }

    private void showToastIfNotNull(@Nullable String message) {
        if (message != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }


    private void setupStatusSpinner(List<String> statusesToShow) {
        allowedStatuses = statusesToShow;

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                allowedStatuses
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        statusSpinner.setAdapter(adapter);
    }

    private List<String> getAllowedStatusesForIssue(IssueModel issue) {
        List<String> statuses = new ArrayList<>();

        IssueStatus currentStatus = IssueStatus.fromDisplayName(issue.getStatus());
        statuses.add(currentStatus.getDisplayName());

        IssueStatus nextStatus = currentStatus.getNext();
        if (nextStatus != null) {
            statuses.add(nextStatus.getDisplayName());
        }

        return statuses;
    }

    private void populateEditorForIssue(IssueModel issue) {
        selectedIssue = issue;

        selectedIssueTitle.setText(issue.getTitle());

        List<String> statusesForThisIssue = getAllowedStatusesForIssue(issue);
        setupStatusSpinner(statusesForThisIssue);

        String currentStatus = IssueStatus.fromDisplayName(issue.getStatus()).getDisplayName();
        int statusIndex = statusesForThisIssue.indexOf(currentStatus);
        statusSpinner.setSelection(statusIndex >= 0 ? statusIndex : 0);

        assignedStaffEditText.setText(issue.getAssignedStaff() == null ? ""
                : issue.getAssignedStaff());
        staffUpdateEditText.setText(issue.getStaffUpdate() == null ? "" : issue.getStaffUpdate());
    }

    private void saveSelectedIssueChanges() {
        if (selectedIssue == null || TextUtils.isEmpty(selectedIssue.getDocumentId())) {
            Toast.makeText(getContext(), "Select an issue first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String selectedStatus = statusSpinner.getSelectedItem().toString();
        String assignedStaff = assignedStaffEditText.getText().toString().trim();
        String staffUpdate = staffUpdateEditText.getText().toString().trim();

        issueDetailViewModel.applyStaffUpdate(
                selectedIssue.getDocumentId(),
                selectedIssue.getStatus(),
                selectedStatus,
                assignedStaff,
                staffUpdate,
                UserAccountModel.getInstance()
        );
    }
}