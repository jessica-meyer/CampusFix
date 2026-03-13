package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.AccountViewModel;

public class AccountActivity extends AppCompatActivity {
    private final String tag = "accountActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_account);
        AccountViewModel viewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        Button registerButton = findViewById(R.id.submitButton);
        EditText emailInput = findViewById(R.id.emailInput);
        EditText passwordInput = findViewById(R.id.passwordInput);
        CheckBox adminBox = findViewById(R.id.adminBox);

        registerButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString();
            String password = passwordInput.getText().toString();
            boolean isAdmin = adminBox.isChecked();

            if (!email.isEmpty() && !password.isEmpty()) {
                viewModel.register(email, password, isAdmin);
            } else {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            }
        });

        viewModel.getAuthResult().observe(this, result -> {

            if ("success".equals(result)) {
                Toast.makeText(this, "Account Created!", Toast.LENGTH_SHORT).show();

                // Optional: navigate to MainActivity
                startActivity(new Intent(this, MainActivity.class));
                finish();

            } else {
                Toast.makeText(this, result, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(tag, "onStart Called");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(tag, "onResume Called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(tag, "onPause Called");
    }
    @Override
    protected void onStop() {
        super.onStop();
        Log.d(tag, "onStop Called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(tag, "onDestroy Called");
    }
}
