package com.example.news_launcher;

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        Log.d(TAG, "onCreate: Activity started");

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;
            int id = item.getItemId();
            Log.d(TAG, "Navigation item selected: " + id);
            
            if (id == R.id.navigation_home) {
                selectedFragment = NewsFragment.newInstance(false);
            } else if (id == R.id.navigation_saved) {
                selectedFragment = NewsFragment.newInstance(true);
            }

            if (selectedFragment != null) {
                getSupportFragmentManager().beginTransaction()
                        .replace(R.id.fragment_container, selectedFragment)
                        .commit();
            }
            return true;
        });

        // Set default fragment
        if (savedInstanceState == null) {
            Log.d(TAG, "Initial load: Adding NewsFragment");
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, NewsFragment.newInstance(false))
                    .commit();
        }
    }
}
