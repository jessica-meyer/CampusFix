package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import android.os.Bundle;
import android.util.Log;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.AccountViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.core.splashscreen.SplashScreen;

public class MainActivity extends AppCompatActivity {


    private final String tag = "MainActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SplashScreen.installSplashScreen(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        AccountViewModel viewModel = new ViewModelProvider(this).get(AccountViewModel.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);

        viewModel.getIsAdmin().observe(this, admin -> {
            bottomNavigationView.getMenu().findItem(R.id.staffFragment).setVisible(admin);
        });

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        NavController navController = navHostFragment.getNavController();

        NavigationUI.setupWithNavController(bottomNavigationView, navController);

        viewModel.loadUserData();
        viewModel.checkAdminStatus();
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