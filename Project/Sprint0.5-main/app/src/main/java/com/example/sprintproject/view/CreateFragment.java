package com.example.sprintproject.view;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.CreateViewModel;
import com.google.firebase.auth.FirebaseAuth;

import java.util.HashMap;
import java.util.Map;

public class CreateFragment extends Fragment {
    private CreateViewModel createViewModel;

    public CreateFragment() {

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        createViewModel = new ViewModelProvider(this).get(CreateViewModel.class);

        EditText titleInput = view.findViewById(R.id.etTitle);
        EditText categoryInput = view.findViewById(R.id.etCategory);
        EditText priorityInput = view.findViewById(R.id.etPriority);
        EditText locationInput = view.findViewById(R.id.etLocation);
        EditText descriptionInput = view.findViewById(R.id.etDescription);

        Button submitButton = view.findViewById(R.id.CreateIssueBtn);
        submitButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String category = categoryInput.getText().toString().trim();
            String priority = priorityInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (title.isEmpty() || category.isEmpty() || priority.isEmpty() ||
                    location.isEmpty() || description.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

            Map<String, Object> issueData = new HashMap<>();
            issueData.put("title", title);
            issueData.put("category", category);
            issueData.put("priority", priority);
            issueData.put("location", location);
            issueData.put("description", description);
            issueData.put("uid", uid);

            createViewModel.processSubmission(issueData);

            Toast.makeText(getContext(), "Submitting...", Toast.LENGTH_SHORT).show();
        });

    }

}