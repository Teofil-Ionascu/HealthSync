package com.example.healthapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import com.example.healthapp.R.id;
import com.example.healthapp.R.layout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class HomeFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    public HomeFragment() {}

    public static HomeFragment newInstance(String param1, String param2) {
        HomeFragment fragment = new HomeFragment();
        Bundle args = new Bundle();
        args.putString("param1", param1);
        args.putString("param2", param2);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (this.getArguments() != null) {
        }
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Set up the ConstraintLayouts and their click listeners
        ConstraintLayout walkLayout = view.findViewById(id.walkLayout);
        ConstraintLayout caloriesLayout = view.findViewById(id.caloriesLayout);
        ConstraintLayout heartLayout = view.findViewById(id.heartLayout);
        ConstraintLayout soundLayout = view.findViewById(id.soundLayout);
        ConstraintLayout sleepLayout = view.findViewById(id.sleepLayout);

        walkLayout.setOnClickListener(v -> openWalkActivity());
        caloriesLayout.setOnClickListener(v -> openCaloriesActivity());
        heartLayout.setOnClickListener(v -> openHeartActivity());
        soundLayout.setOnClickListener(v -> openSoundActivity());
        sleepLayout.setOnClickListener(v -> openSleepActivity());
    }

    // Methods to start each activity on click
    public void openWalkActivity() {
        Intent intent = new Intent(getActivity(), WalkActivity.class);
        startActivity(intent);
    }

    public void openCaloriesActivity() {
        Intent intent = new Intent(getActivity(), CaloriesActivity.class);
        startActivity(intent);
    }

    public void openHeartActivity() {
        Intent intent = new Intent(getActivity(), HeartActivity.class);
        startActivity(intent);
    }

    public void openSoundActivity() {
        Intent intent = new Intent(getActivity(), SoundActivity.class);
        startActivity(intent);
    }


    public void openSleepActivity() {
        Intent intent = new Intent(getActivity(), SleepActivity.class);
        startActivity(intent);
    }

    // Optional: Handle Firebase data or user updates
    private void loadUserData() {
        String userId = mAuth.getCurrentUser().getUid();
        db.collection("users").document(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                // Process user data if necessary
                // For example, retrieve user info and display it in the UI
            }
        });
    }
}
