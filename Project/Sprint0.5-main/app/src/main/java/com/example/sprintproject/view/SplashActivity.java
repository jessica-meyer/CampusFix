package com.example.sprintproject.view;

import android.content.Intent;
import android.os.Bundle;
public class SplashActivity extends BaseActivity {
    private final String tag = "SplashActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent intent = new Intent(this, StartScreenActivity.class);
        startActivity(intent);
        finish();
    }
}
