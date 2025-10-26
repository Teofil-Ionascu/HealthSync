package com.example.healthapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.auth.User;

import java.util.HashMap;
import java.util.Map;

public class CreateAccount extends AppCompatActivity {

    private Button button_back, sign_up;
    private TextInputEditText editTextName, editTextEmail, editTextPassword;
    private SwitchCompat switch_therms;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN |
                            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
                            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
                            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        }

        setContentView(R.layout.activity_create_account);

        button_back = findViewById(R.id.button_back);
        sign_up = findViewById(R.id.sign_up_credentials);
        editTextName = findViewById(R.id.Name);
        editTextEmail = findViewById(R.id.Email);
        editTextPassword = findViewById(R.id.Password);
        switch_therms = findViewById(R.id.switch_therms);
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        Log.d("CreateAccount", "onCreate: " + currentUser);
        button_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });

        sign_up.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String name, email, password;
                name = String.valueOf(editTextName.getText());
                email = String.valueOf(editTextEmail.getText());
                password = String.valueOf(editTextPassword.getText());
                Log.d("CreateAccount", "onClick: ");
                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(CreateAccount.this, "Enter name", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(CreateAccount.this, "Enter email", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(CreateAccount.this, "Enter password", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (switch_therms.isChecked()) {
                    Log.d("CreateAccount", "onComplete: isChecked" );
                    mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(CreateAccount.this, new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        // Sign in success, update UI with the signed-in user's information
                                        Log.d("CreateAccount", "createUserWithEmail:success");
                                        FirebaseUser user = mAuth.getCurrentUser();
                                    } else {
                                        // If sign in fails, display a message to the user.
                                        Log.w("CreateAccount", "createUserWithEmail:failure", task.getException());
                                        Toast.makeText(CreateAccount.this, "Authentication failed.",
                                                Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                    /*mAuth.createUserWithEmailAndPassword(email, password)
                            .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                                @Override
                                public void onComplete(@NonNull Task<AuthResult> task) {
                                    if (task.isSuccessful()) {
                                        FirebaseUser user = mAuth.getCurrentUser();
                                        // Update user's profile with the name
                                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                                .setDisplayName(name)
                                                .build();

                                        assert user != null;
                                        Log.d("CreateAccount", "onComplete: user " + user);
                                        user.updateProfile(profileUpdates)
                                                .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                    @Override
                                                    public void onComplete(@NonNull Task<Void> profileUpdateTask) {
                                                        if (profileUpdateTask.isSuccessful()) {
                                                            // Save user data to Firestore
                                                            Map<String, Object> userData = new HashMap<>();
                                                            userData.put("name", name);
                                                            userData.put("email", email);
                                                            Log.d("CreateAccount", "onComplete: Update Profile " + userData.values());
                                                            db.collection("users").document(user.getUid())
                                                                    .set(userData)
                                                                    .addOnCompleteListener(new OnCompleteListener<Void>() {
                                                                        @Override
                                                                        public void onComplete(@NonNull Task<Void> firestoreTask) {
                                                                            if (firestoreTask.isSuccessful()) {
                                                                                Toast.makeText(CreateAccount.this, "Account created and data saved.",
                                                                                        Toast.LENGTH_SHORT).show();
                                                                                Intent intent = new Intent(CreateAccount.this, MainActivity.class);
                                                                                intent.putExtra("userName", "Welcome, " + name);  // Pass the name to MainActivity
                                                                                startActivity(intent);
                                                                                finish();
                                                                            } else {
                                                                                Toast.makeText(CreateAccount.this, "Firestore saving failed.",
                                                                                        Toast.LENGTH_SHORT).show();
                                                                            }
                                                                        }
                                                                    });
                                                        } else {
                                                            Toast.makeText(CreateAccount.this, "Profile update failed.",
                                                                    Toast.LENGTH_SHORT).show();
                                                        }
                                                    }
                                                });
                                    } else {
                                        // If sign in fails, display a message to the user.
                                        Toast.makeText(CreateAccount.this, "Invalid Email address.", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            });
                */} else {
                    Toast.makeText(CreateAccount.this, "Please accept the terms and conditions.", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }
}
