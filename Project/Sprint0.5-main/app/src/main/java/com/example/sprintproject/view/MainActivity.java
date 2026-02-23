package com.example.sprintproject.view;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;

import com.example.sprintproject.R;
import com.example.sprintproject.viewmodel.AccountViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final String TAG = "MainActivity";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button openbutton = findViewById(R.id.createAccount);

        //set onclick listener to button
        openbutton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //create an intent to move to second activity
                Intent intent = new Intent(MainActivity.this, accountActivity.class);

                //add some data to pass
                intent.putExtra("KEY", "Hello from main activity");

                startActivity(intent);
            }
        });
        AccountViewModel viewModel =
                new ViewModelProvider(this).get(AccountViewModel.class);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottom_nav);

        viewModel.getIsAdmin().observe(this, admin -> {
            bottomNavigationView.getMenu().findItem(R.id.staffFragment).setVisible(admin);
        });

        viewModel.checkAdminStatus();

        NavHostFragment navHostFragment = (NavHostFragment)
                getSupportFragmentManager().findFragmentById(R.id.nav_host_fragment);

        NavController navController = navHostFragment.getNavController();

        NavigationUI.setupWithNavController(bottomNavigationView, navController);
    }

    @Override
    protected void onStart(){
        super.onStart();
        Log.d(TAG, "onStart Called");
    }

    @Override
    protected void onResume(){
        super.onResume();
        Log.d(TAG, "onResume Called");
    }

    @Override
    protected void onPause(){
        super.onPause();
        Log.d(TAG, "onPause Called");
    }
    @Override
    protected void onStop(){
        super.onStop();
        Log.d(TAG, "onStop Called");
    }

    @Override
    protected void onDestroy(){
        super.onDestroy();
        Log.d(TAG, "onDestroy Called");
    }
}