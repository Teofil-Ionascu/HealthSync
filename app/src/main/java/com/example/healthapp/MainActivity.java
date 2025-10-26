package com.example.healthapp;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.squareup.picasso.Picasso;

public class MainActivity extends AppCompatActivity {

    private TextView textViewUserName;
    private ImageButton homeButton;
    private ImageButton statisticsButton;
    private ImageButton profileButton;
    private ImageView profileImage;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FragmentManager fragmentManager;

    private ConstraintLayout profile_image_layout;

    private static final int RECORD_AUDIO_PERMISSION_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);  // Set the correct layout

        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );

        // Check for microphone permission
        checkAudioPermission();

        // Initialize views
        textViewUserName = findViewById(R.id.textViewUserName);
        homeButton = findViewById(R.id.homeButton);
        statisticsButton = findViewById(R.id.statisticsButton);
        profileButton = findViewById(R.id.profileButton);
        profileImage = findViewById(R.id.profile_image);
        profile_image_layout = findViewById(R.id.profile_image_layout);

        // Initialize Firebase and Firestore
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        fragmentManager = getSupportFragmentManager();

        // Load the HomeFragment by default
        loadHomeFragment();

        // Set click listeners for buttons
        homeButton.setOnClickListener(v -> {
            loadHomeFragment();
            homeButton.setImageResource(R.drawable.home_active_icon);
            statisticsButton.setImageResource(R.drawable.statistics_icon);
            profileButton.setImageResource(R.drawable.profile_icon);
        });
        statisticsButton.setOnClickListener(v -> {
            loadStatisticsFragment();
            homeButton.setImageResource(R.drawable.home_icon);
            statisticsButton.setImageResource(R.drawable.statistics_active_icon);
            profileButton.setImageResource(R.drawable.profile_icon);
        });

        profileButton.setOnClickListener(v -> {
            loadProfileFragment();
            homeButton.setImageResource(R.drawable.home_icon);
            statisticsButton.setImageResource(R.drawable.statistics_icon);
            profileButton.setImageResource(R.drawable.profile_active_icon);
        });
        profile_image_layout.setOnClickListener(view -> {
            loadProfileFragment();
        });

        String fragmentToLoad = getIntent().getStringExtra("fragmentToLoad");
        if ("statistics".equals(fragmentToLoad)) {
            loadStatisticsFragment();
            homeButton.setImageResource(R.drawable.home_icon);
            statisticsButton.setImageResource(R.drawable.statistics_active_icon);
            profileButton.setImageResource(R.drawable.profile_icon);
        } else {
            loadHomeFragment();
            homeButton.setImageResource(R.drawable.home_active_icon);
        }
    }


    // Check and request microphone permission
    private void checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_PERMISSION_CODE);
        }
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == RECORD_AUDIO_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "Microphone permission granted!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Microphone permission denied. Some features may not work.", Toast.LENGTH_LONG).show();
            }
        }
    }

    // Load the HomeFragment
    private void loadHomeFragment() {
        Fragment homeFragment = new HomeFragment(); // Replace with the correct fragment class
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.frameContainer, homeFragment);  // Replace the fragment container with the HomeFragment
        transaction.commit();
    }

    // Load the StatisticsFragment
    private void loadStatisticsFragment() {
        Fragment statisticsFragment = new StatisticsFragment(); // Replace with the correct fragment class
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.frameContainer, statisticsFragment);  // Replace with the statistics fragment
        transaction.addToBackStack(null);  // Optionally add to back stack so you can navigate back
        transaction.commit();
    }

    // Load the ProfileFragment
    private void loadProfileFragment() {
        Fragment profileFragment = new ProfileFragment(); // Replace with the correct fragment class
        FragmentTransaction transaction = fragmentManager.beginTransaction();
        transaction.replace(R.id.frameContainer, profileFragment);  // Replace with the profile fragment
        transaction.addToBackStack(null);  // Optionally add to back stack
        transaction.commit();
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in, display user data
            textViewUserName.setText(currentUser.getDisplayName());
            loadProfileImage();
        }
    }

    private void loadProfileImage() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();
            DocumentReference docRef = db.collection("users").document(userId);
            docRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {
                    DocumentSnapshot document = task.getResult();
                    String profileImageUrl = document.getString("profileImageUrl");
                    if (profileImageUrl != null && !profileImageUrl.isEmpty()) {
                        Picasso.get().load(profileImageUrl).into(profileImage);  // Load the image using Picasso
                    } else {
                        profileImage.setImageResource(R.drawable.default_profile_image);  // Set default image
                    }
                }
            });
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadProfileImage(); // refresh image in case it changed
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

}
