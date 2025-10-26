package com.example.healthapp;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.health.connect.client.PermissionController;
import androidx.lifecycle.ViewModelProvider;
import androidx.health.connect.client.HealthConnectClient;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Set;
import java.util.HashSet;


public class WalkActivity extends AppCompatActivity {
    private TextView stepCountTextView, stepCountTargetTextView, caloriesTextView, distanceTextView, timeTextView;
    private ProgressBar progressBar;
    private ConstraintLayout backButtonLayout;
    private ImageButton statisticsButton;

    private SharedViewModel sharedViewModel;
    private HealthConnectClient healthConnectClient;
    private ExecutorService executor;
    private ActivityResultLauncher<Set<String>> permissionLauncher;

    private final Handler handler = new Handler();
    private boolean notificationSent = false;

    private int stepGoal = 10000;

    private static final float STEP_LENGTH_METERS = 0.762F;
    private static final float CALORIES_PER_STEP = 0.04F;
    private long startTimeMillis;
    private final Handler timerHandler = new Handler();
    private ImageButton doneButton;
    private EditText goalInput;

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

        setContentView(R.layout.activity_walk);

        startTimeMillis = System.currentTimeMillis();
        timerHandler.post(timerRunnable);

        permissionLauncher = registerForActivityResult(
                PermissionController.createRequestPermissionResultContract(),
                granted -> {
                    if (granted.containsAll(HealthConnectHelper.getReadStepPermissions())) {
                        handler.post(fetchStepsRunnable);
                    } else {
                        stepCountTextView.setText("Permission not granted");
                    }
                }
        );

        sharedViewModel = new ViewModelProvider(this).get(SharedViewModel.class);
        executor = Executors.newSingleThreadExecutor();
        healthConnectClient = HealthConnectClient.getOrCreate(this);

        initViews();
        checkPermissionsAndFetch();

        doneButton = findViewById(R.id.doneButton);
        goalInput = findViewById(R.id.goalInput);

        doneButton.setOnClickListener(v -> {
            String goalText = goalInput.getText().toString().trim();

            if (!goalText.isEmpty()) {
                try {
                    int newGoal = Integer.parseInt(goalText);

                    if (newGoal > 0) {
                        stepGoal = newGoal;

                        // Save goal to SharedPreferences
                        SharedPreferences prefs = getSharedPreferences("WalkPrefs", MODE_PRIVATE);
                        prefs.edit().putInt("stepGoal", stepGoal).apply();

                        progressBar.setMax(stepGoal);
                        stepCountTargetTextView.setText("OBJECTIVE: " + stepGoal + " STEPS");
                    }
                } catch (NumberFormatException e) {
                    goalInput.setError("Please enter a valid number");
                }
            } else {
                goalInput.setError("Goal cannot be empty");
            }
        });

        SharedPreferences prefs = getSharedPreferences("WalkPrefs", MODE_PRIVATE);
        stepGoal = prefs.getInt("stepGoal", stepGoal);
        initViews();

    }
    private final Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            long elapsedMillis = System.currentTimeMillis() - startTimeMillis;

            int seconds = (int) (elapsedMillis / 1000) % 60;
            int minutes = (int) (elapsedMillis / (1000 * 60)) % 60;
            int hours = (int) (elapsedMillis / (1000 * 60 * 60));

            String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
            timeTextView.setText(timeFormatted);

            timerHandler.postDelayed(this, 1000); // update every second
        }
    };


    private void initViews() {
        stepCountTextView = findViewById(R.id.stepCountTextView);
        stepCountTargetTextView = findViewById(R.id.stepCountTargetTextView);
        caloriesTextView = findViewById(R.id.caloriesTextView);
        distanceTextView = findViewById(R.id.distanceTextView);
        timeTextView = findViewById(R.id.timeTextView);
        progressBar = findViewById(R.id.progressBar);
        backButtonLayout = findViewById(R.id.backButtonLayout);
        statisticsButton = findViewById(R.id.statisticsButton);

        progressBar.setMax(stepGoal);
        stepCountTargetTextView.setText("OBJECTIVE " + stepGoal);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        backButtonLayout.setOnClickListener(v -> finish());
        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(WalkActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "statistics");
            startActivity(intent);
        });
    }

    private void checkPermissionsAndFetch() {
        executor.execute(() -> {
            boolean granted = HealthConnectHelper.areStepPermissionsGranted(WalkActivity.this);
            if (granted) {
                runOnUiThread(() -> handler.post(fetchStepsRunnable));
            } else {
                runOnUiThread(() -> {
                    // Request permission
                    permissionLauncher.launch(HealthConnectHelper.getReadStepPermissions());
                });
            }
        });
    }

    private final Runnable fetchStepsRunnable = new Runnable() {
        @Override
        public void run() {
            executor.execute(() -> {
                Log.d("WalkActivity", "Fetching steps...");

                try {
                    long steps = HealthConnectHelper.readTodayStepCountForJava(WalkActivity.this);
                    Log.d("WalkActivity", "Steps fetched: " + steps);

                    float calories = steps * CALORIES_PER_STEP;
                    float distance = steps * STEP_LENGTH_METERS / 1000f;


                    runOnUiThread(() -> {
                        sharedViewModel.setStepCount((int) steps);
                        sharedViewModel.setCaloriesBurned(calories);

                        stepCountTextView.setText(String.valueOf(steps));
                        caloriesTextView.setText(String.format(Locale.getDefault(), "%.2f kcal", calories));
                        distanceTextView.setText(String.format(Locale.getDefault(), "%.2f km", distance));
                        progressBar.setProgress((int) steps);

                        saveWalkDataToFirestore(steps, calories, distance);


                        if (steps >= stepGoal && !notificationSent) {
                            sendStepGoalNotification();
                            notificationSent = true;
                            stepCountTargetTextView.setText("OBJECTIVE ACHIEVED!");
                        } else {
                            stepCountTargetTextView.setText("OBJECTIVE " + stepGoal);
                        }
                    });



                } catch (Exception e) {
                    Log.e("WalkActivity", "Error fetching steps", e);
                    runOnUiThread(() -> stepCountTextView.setText("Error fetching steps"));
                }
            });

            handler.postDelayed(this, 10000);
        }
    };


    private void fetchStepCount() {
        new Thread(() -> {
            try {
                long steps = HealthConnectHelper.readTodayStepCountForJava(WalkActivity.this);
                runOnUiThread(() -> updateUI((int) steps));
            } catch (Exception e) {
                runOnUiThread(() -> stepCountTextView.setText("Error fetching steps"));
                e.printStackTrace();
            }
        }).start();
    }

    private void updateUI(int steps) {
        float calories = steps * CALORIES_PER_STEP;
        float distance = steps * STEP_LENGTH_METERS / 1000f;

        stepCountTextView.setText(String.valueOf(steps));
        caloriesTextView.setText(String.format(Locale.getDefault(), "%.2f cal", calories));
        distanceTextView.setText(String.format(Locale.getDefault(), "%.2f km", distance));
        progressBar.setProgress(steps);

        sharedViewModel.setStepCount(steps);
        sharedViewModel.setCaloriesBurned(calories);

        if (steps >= stepGoal && !notificationSent) {
            sendStepGoalNotification();
            notificationSent = true;
            stepCountTargetTextView.setText("OBJECTIVE ACHIEVED!");
        } else {
            stepCountTargetTextView.setText("OBJECTIVE " + stepGoal);
        }
    }

    private void sendStepGoalNotification() {
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "step_goal_channel";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Step Goal", NotificationManager.IMPORTANCE_HIGH);
            notificationManager.createNotificationChannel(channel);
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(R.drawable.footsteps)
                .setContentTitle("Goal Reached")
                .setContentText("You've reached " + stepGoal + " steps today!")
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        notificationManager.notify(1001, builder.build());
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.post(fetchStepsRunnable);
        startTimeMillis = System.currentTimeMillis();
        timerHandler.post(timerRunnable);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(fetchStepsRunnable); // existing line
        timerHandler.removeCallbacks(timerRunnable); // stop timer updates
    }


    private void saveWalkDataToFirestore(long steps, float calories, float distance) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Log.e("WalkActivity", "User not authenticated");
            return;
        }

        String email = user.getEmail();  // e.g. "ti@gmail.com"
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        Map<String, Object> walkData = new HashMap<>();
        walkData.put("steps", steps);
        walkData.put("calories", calories);
        walkData.put("distance", distance);

        db.collection("walkData")
                .document(email)
                .collection(today)
                .document("summary")
                .set(walkData)
                .addOnSuccessListener(unused -> Log.d("WalkActivity", "Walk data saved"))
                .addOnFailureListener(e -> Log.e("WalkActivity", "Error saving walk data", e));
    }

}
