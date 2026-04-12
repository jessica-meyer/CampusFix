package com.example.sprintproject.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.StaffViewModel;

import java.util.ArrayList;

public class StaffFragment extends Fragment {

    private StaffViewModel staffViewModel;
    private RecyclerView recyclerView;
    private StaffIssueAdapter staffIssueAdapter;
    private TextView emptyText;
    private Button updateButton;

    public StaffFragment() {
    }

    public static StaffFragment newInstance() {
        return new StaffFragment();
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        staffViewModel = new ViewModelProvider(this).get(StaffViewModel.class);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_staff, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerViewStaffIssues);
        emptyText = view.findViewById(R.id.emptyStaffText);
        updateButton = view.findViewById(R.id.btnUpdateStaff);

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        staffIssueAdapter = new StaffIssueAdapter(new ArrayList<>());
        recyclerView.setAdapter(staffIssueAdapter);

        staffViewModel.getIssueList().observe(getViewLifecycleOwner(), issues -> {
            if (issues == null || issues.isEmpty()) {
                recyclerView.setVisibility(View.GONE);
                emptyText.setVisibility(View.VISIBLE);
            } else {
                recyclerView.setVisibility(View.VISIBLE);
                emptyText.setVisibility(View.GONE);
                staffIssueAdapter.updateList(issues);
            }
        });

        staffViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && getContext() != null) {
                Toast.makeText(getContext(), error, Toast.LENGTH_SHORT).show();
            }
        });

        updateButton.setOnClickListener(v -> staffViewModel.refreshIssues());

        staffViewModel.loadIssues();
    }
}