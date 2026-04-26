package com.example.sprintproject.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.widget.AppCompatSpinner;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.model.UserAccountModel;
import com.example.sprintproject.util.LanguageHelper;
import com.example.sprintproject.viewmodel.CreateViewModel;

import java.util.HashMap;
import java.util.Map;

public class CreateFragment extends Fragment {
    private ImageView imagePreview;
    private Uri selectedImageUri;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_create, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        CreateViewModel createViewModel = new ViewModelProvider(this).get(CreateViewModel.class);

        EditText titleInput = view.findViewById(R.id.etTitle);
        AppCompatSpinner categoryInput = view.findViewById(R.id.etCategory);
        AppCompatSpinner priorityInput = view.findViewById(R.id.etPriority);
        EditText locationInput = view.findViewById(R.id.etLocation);
        EditText descriptionInput = view.findViewById(R.id.etDescription);

        Button selectImageBtn = view.findViewById(R.id.selectImageBtn);
        imagePreview = view.findViewById(R.id.imagePreview);

        ActivityResultLauncher<Intent> imageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    try {
                        Uri imageUri = result.getData().getData();
                        selectedImageUri = imageUri;
                        imagePreview.setImageURI(imageUri);
                        imagePreview.setVisibility(View.VISIBLE);
                    } catch (NullPointerException e) {
                        Toast.makeText(getContext(), "Failed to load image",
                                Toast.LENGTH_SHORT).show();
                    }
                }
        );

        selectImageBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_PICK_IMAGES);
            imageLauncher.launch(intent);
        });

        createViewModel.getSubmissionSuccess().observe(getViewLifecycleOwner(), success -> {
            if (success != null && success) {
                titleInput.setText("");
                descriptionInput.setText("");
                categoryInput.setSelection(0);
                priorityInput.setSelection(0);
                locationInput.setText("");
                imagePreview.setVisibility(View.GONE);
                selectedImageUri = null;

                Toast.makeText(getContext(), "Issue submitted!", Toast.LENGTH_SHORT).show();
            }
        });

        Button submitButton = view.findViewById(R.id.CreateIssueBtn);
        submitButton.setOnClickListener(v -> handleSubmit(
                titleInput, categoryInput, priorityInput, locationInput, descriptionInput,
                createViewModel
        ));
    }

    private void handleSubmit(EditText titleInput, AppCompatSpinner categoryInput,
                              AppCompatSpinner priorityInput, EditText locationInput,
                              EditText descriptionInput, CreateViewModel createViewModel) {
        int categoryPosition = categoryInput.getSelectedItemPosition();
        int priorityPosition = priorityInput.getSelectedItemPosition();

        String title = titleInput.getText().toString().trim();
        String category = LanguageHelper.getEnglishValueByPos(
                requireContext(), R.array.issueCategories, categoryPosition).trim();
        String priority = LanguageHelper.getEnglishValueByPos(
                requireContext(), R.array.issuePriorities, priorityPosition).trim();
        String location = locationInput.getText().toString().trim();
        String description = descriptionInput.getText().toString().trim();

        if (title.isEmpty() || category.isEmpty() || priority.isEmpty()
                || location.isEmpty() || description.isEmpty()) {
            Toast.makeText(getContext(), "Please fill in all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Object> issueData = buildIssueData(title, category,
                                                       priority, location, description);

        if (selectedImageUri != null) {
            ImgBB.uploadImage(requireContext(), selectedImageUri,
                    new ImgBB.UploadCallback() {
                        @Override
                        public void onSuccess(String imageUrl) {
                            issueData.put("imageUrl", imageUrl);
                            createViewModel.processSubmission(issueData);
                        }

                        @Override
                        public void onFailure(String error) {
                            Toast.makeText(getContext(),
                                    "Image upload failed: " + error,
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        } else {
            createViewModel.processSubmission(issueData);
            Toast.makeText(getContext(), "Submitting...", Toast.LENGTH_SHORT).show();
        }
    }

    private Map<String, Object> buildIssueData(String title, String category, String priority,
                                               String location, String description) {
        Map<String, Object> issueData = new HashMap<>();
        issueData.put("title", title);
        issueData.put("category", category);
        issueData.put("priority", priority);
        issueData.put("location", location);
        issueData.put("description", description);
        issueData.put("status", "Open");
        issueData.put("creatorUserName", UserAccountModel.getInstance().getUsername());
        return issueData;
    }
}