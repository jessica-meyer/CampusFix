package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import com.example.sprintproject.R;
import com.example.sprintproject.util.LanguageManager;
import com.example.sprintproject.viewmodel.AccountViewModel;

public class ProfileFragment extends Fragment {
    public ProfileFragment() {
        // Required empty public constructor
    }

    public static ProfileFragment newInstance() {
        ProfileFragment fragment = new ProfileFragment();
        Bundle args = new Bundle();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        AccountViewModel viewModel = new ViewModelProvider(this).get(AccountViewModel.class);
        Button logoutButton = view.findViewById(R.id.logoutButton);
        logoutButton.setOnClickListener(v -> {
            viewModel.signOut();
            Intent intent = new Intent(this.getActivity(), LoginActivity.class);
            startActivity(intent);
        });

        setupLanguageSpinner(view);

        // Inflate the layout for this fragment
        return view;
    }

    private void setupLanguageSpinner(View rootView) {
        Spinner languageSpinner = rootView.findViewById(R.id.profileLanguageSpinner);
        LanguageManager.SupportedLanguage[] languages = LanguageManager.getSupportedLanguages();

        String[] displayNames = new String[languages.length];
        for (int i = 0; i < languages.length; i++) {
            displayNames[i] = languages[i].getDisplayName();
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                displayNames
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        languageSpinner.setAdapter(adapter);

        int savedIndex = LanguageManager.getSavedLanguageIndex(requireContext());
        languageSpinner.setSelection(savedIndex);


        languageSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCode = languages[position].getCode();
                String currentCode = LanguageManager.getSavedLanguageCode(requireContext());

                if (selectedCode.equals(currentCode)) {
                    return;
                }

                LanguageManager.saveLanguageCode(requireContext(), selectedCode);

                Toast.makeText(requireContext(),
                        R.string.profile_toast_language_changed,
                        Toast.LENGTH_SHORT).show();

                restartApp();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // do nothing
            }
        });
    }

    private void restartApp() {
        Intent intent = new Intent(requireContext(), SplashActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}