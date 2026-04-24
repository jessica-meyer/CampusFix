package com.example.sprintproject.view;

import android.content.Context;

import androidx.appcompat.app.AppCompatActivity;

import com.example.sprintproject.util.LocaleManager;

public abstract class BaseActivity extends AppCompatActivity {
    @Override
    protected void attachBaseContext(Context newContext) {
        Context updatedContext = LocaleManager.applyLanguage(newContext);
        super.attachBaseContext(updatedContext);
    }
}
