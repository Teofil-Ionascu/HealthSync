package com.example.healthapp;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import java.util.UUID;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;


public class ProfileFragment extends Fragment {
    private static final int PICK_IMAGE_REQUEST = 1;
    private SharedViewModel sharedViewModel;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private StorageReference storageRef;
    private ImageView profileImage;
    private TextView emailTextView;
    private TextView userNameTextView;
    private Uri imageUri;


    public ProfileFragment() {
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        storageRef = FirebaseStorage.getInstance().getReference("profileImages");

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);
        TextView stepsTextView = view.findViewById(R.id.stepsTextView);
        TextView caloriesTextView = view.findViewById(R.id.caloriesTextView);
        profileImage = view.findViewById(R.id.profileImage);
        emailTextView = view.findViewById(R.id.emailTextView);
        userNameTextView = view.findViewById(R.id.textViewUserName);

        sharedViewModel = new ViewModelProvider(requireActivity()).get(SharedViewModel.class);

        // Load user profile data
        loadUserProfile();

        // Set click listener for image selection
        view.findViewById(R.id.editImageLayout).setOnClickListener(v -> openImagePicker());

        // Observe step count and calories
        sharedViewModel.getStepCount().observe(getViewLifecycleOwner(), stepCount ->
                stepsTextView.setText(String.valueOf(stepCount))
        );

        sharedViewModel.getCaloriesBurned().observe(getViewLifecycleOwner(), calories ->
                caloriesTextView.setText(String.valueOf(calories))
        );

        return view;
    }

    private void loadUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            emailTextView.setText(currentUser.getEmail());

            DocumentReference docRef = db.collection("users").document(currentUser.getUid());
            docRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult() != null) {

                    String imageUrl = task.getResult().getString("profileImageUrl");
                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(requireContext()).load(imageUrl).into(profileImage);
                    }

                }
            });
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == -1 && data != null && data.getData() != null) {
            imageUri = data.getData();
            profileImage.setImageURI(imageUri);
            uploadImageToFirebase();
        }
    }

    private void uploadImageToFirebase() {
        if (imageUri != null) {
            FirebaseUser user = mAuth.getCurrentUser();
            if (user == null) return;

            String userEmail = user.getEmail();
            if (userEmail == null) return;

            String sanitizedEmail = userEmail.replace(".", "_");
            StorageReference fileRef = storageRef.child(sanitizedEmail + "/" + UUID.randomUUID().toString());

            fileRef.putFile(imageUri)
                    .addOnSuccessListener(taskSnapshot -> fileRef.getDownloadUrl().addOnSuccessListener(uri ->
                            saveImageUrlToFirestore(uri.toString())
                    ))
                    .addOnFailureListener(e ->
                            Toast.makeText(getContext(), "Image Upload Failed", Toast.LENGTH_SHORT).show()
                    );
        }
    }
    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            // User is logged in, display user data
            userNameTextView.setText(currentUser.getDisplayName());
        }
    }
    private void saveImageUrlToFirestore(String imageUrl) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        DocumentReference userRef = db.collection("users").document(user.getUid());
        userRef.update("profileImageUrl", imageUrl)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Profile image updated", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent("com.example.healthapp.PROFILE_IMAGE_UPDATED");
                    intent.putExtra("imageUrl", imageUrl);
                    requireActivity().sendBroadcast(intent);
                })
                .addOnFailureListener(e ->
                        Toast.makeText(getContext(), "Error updating profile image", Toast.LENGTH_SHORT).show()
                );
    }
}
