package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.R;

import androidx.core.splashscreen.SplashScreen;

public class StartScreenActivity extends AppCompatActivity {
    private final String tag = "StartScreenActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_start_screen);
        Button startButton = findViewById(R.id.startButton);
        Button quitButton = findViewById(R.id.quitButton);

        startButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
        });

        quitButton.setOnClickListener(v -> {
            this.finishAffinity();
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

