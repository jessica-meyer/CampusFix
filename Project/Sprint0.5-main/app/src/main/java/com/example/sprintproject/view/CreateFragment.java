package com.example.sprintproject.view;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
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
import com.example.sprintproject.viewmodel.CreateViewModel;

import java.util.HashMap;
import java.util.Map;

public class CreateFragment extends Fragment {
    private CreateViewModel createViewModel;
    private ImageView imagePreview;
    private Uri selectedImageUri;
    private ActivityResultLauncher<Intent> imageLauncher;

    public CreateFragment() {

    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setImageLauncher();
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
        AppCompatSpinner categoryInput = view.findViewById(R.id.etCategory);
        AppCompatSpinner priorityInput = view.findViewById(R.id.etPriority);
        EditText locationInput = view.findViewById(R.id.etLocation);
        EditText descriptionInput = view.findViewById(R.id.etDescription);

        Button selectImageBtn = view.findViewById(R.id.selectImageBtn);
        imagePreview = view.findViewById(R.id.imagePreview);

        selectImageBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_PICK_IMAGES);
            imageLauncher.launch(intent);
        });

        Button submitButton = view.findViewById(R.id.CreateIssueBtn);
        submitButton.setOnClickListener(v -> {
            String title = titleInput.getText().toString().trim();
            String category = categoryInput.getSelectedItem().toString().trim();
            String priority = priorityInput.getSelectedItem().toString().trim();
            String location = locationInput.getText().toString().trim();
            String description = descriptionInput.getText().toString().trim();

            if (title.isEmpty() || category.isEmpty() || priority.isEmpty()
                    || location.isEmpty() || description.isEmpty()) {
                Toast.makeText(getContext(), "Please fill in all fields",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> issueData = new HashMap<>();
            issueData.put("title", title);
            issueData.put("category", category);
            issueData.put("priority", priority);
            issueData.put("location", location);
            issueData.put("description", description);
            issueData.put("status", "Open");

            String username = UserAccountModel.getInstance().getUsername();
            issueData.put("creatorUserName", username);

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
        });
    }

    private void setImageLauncher() {
        imageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        try {
                            Uri imageUri = result.getData().getData();
                            selectedImageUri = imageUri;
                            imagePreview.setImageURI(imageUri);
                            imagePreview.setVisibility(View.VISIBLE);
                        } catch (Exception e) {
                            Toast.makeText(getContext(), "Failed to load image",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                }
        );
    }
}