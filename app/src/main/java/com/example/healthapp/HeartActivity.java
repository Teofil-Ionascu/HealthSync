// HeartActivity.java
package com.example.healthapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.health.connect.client.HealthConnectClient;
import androidx.health.connect.client.PermissionController;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import kotlin.Triple;

public class HeartActivity extends AppCompatActivity {

    private TextView minHeartRateText;
    private TextView avgHeartRateText;
    private TextView maxHeartRateText;
    private ExecutorService executor;
    private HealthConnectClient client;
    private Set<String> permissions;
    private ImageButton statisticsButton;
    private ConstraintLayout backButtonLayout;
    private ActivityResultLauncher<Set<String>> permissionRequestLauncher;


    private void stopFetching() {
        isFetching = false;
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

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

        setContentView(R.layout.activity_heart);

        minHeartRateText = findViewById(R.id.minHeartRateText);
        avgHeartRateText = findViewById(R.id.avgHeartRateText);
        maxHeartRateText = findViewById(R.id.maxHeartRateText);
        statisticsButton = findViewById(R.id.statisticsButton);

        executor = Executors.newSingleThreadExecutor();

        int status = HealthConnectClient.getSdkStatus(this, "com.google.android.apps.healthdata");
        if (status == HealthConnectClient.SDK_UNAVAILABLE) {
            minHeartRateText.setText("Health Connect not available.");
            avgHeartRateText.setText("Health Connect not available.");
            maxHeartRateText.setText("Health Connect not available.");
            return;
        }

        client = HealthConnectClient.getOrCreate(this);
        permissions = HealthConnectHelper.getReadHeartRatePermission();

        this.backButtonLayout = this.findViewById(R.id.backButtonLayout);
        this.backButtonLayout.setOnClickListener(v -> {
            stopFetching();  // stop the heart rate fetch loop
            finish();        // close the activity
        });

        permissionRequestLauncher = registerForActivityResult(
                PermissionController.createRequestPermissionResultContract(),
                granted -> {
                    if (granted.containsAll(permissions)) {
                        fetchHeartRate();
                    } else {
                        minHeartRateText.setText("Permission denied.");
                        avgHeartRateText.setText("Permission denied.");
                        maxHeartRateText.setText("Permission denied.");
                    }
                }
        );
        checkPermissionsAndRead();

        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(HeartActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "statistics");
            startActivity(intent);
        });
    }

    private void checkPermissionsAndRead() {
        executor.execute(() -> {
            try {
                boolean granted = HealthConnectHelper.areHeartRatePermissionsGranted(this);
                if (!granted) {
                    runOnUiThread(() -> permissionRequestLauncher.launch(permissions));
                } else {
                    fetchHeartRate();
                }
            } catch (Exception e) {
                runOnUiThread(() -> minHeartRateText.setText("Error checking permissions"));
                runOnUiThread(() -> avgHeartRateText.setText("Error checking permissions"));
                runOnUiThread(() -> maxHeartRateText.setText("Error checking permissions"));
                e.printStackTrace();
            }
        });
    }
    private volatile boolean isFetching = true; // flag to control loop
    private void fetchHeartRate() {
        executor.execute(() -> {
            while (isFetching) {
                try {
                    // Get the latest min, avg, and max heart rate values for today
                    Triple<Double, Double, Double> stats = HealthConnectHelper.readTodayHeartRateStatsBlocking(this);

                    runOnUiThread(() -> {
                        if (stats != null) {
                            String minDisplayText = "Min: " + String.format("%.0f", stats.getFirst()) + " bpm";
                            String avgDisplayText = "Avg: " + String.format("%.0f", stats.getSecond()) + " bpm";
                            String maxDisplayText = "Max: " + String.format("%.0f", stats.getThird()) + " bpm";
                            minHeartRateText.setText(minDisplayText);
                            avgHeartRateText.setText(avgDisplayText);
                            maxHeartRateText.setText(maxDisplayText);

                            saveHeartDataToFirestore(stats.getFirst(), stats.getSecond(), stats.getThird());

                        } else {
                            minHeartRateText.setText("No heart rate data found.");
                            avgHeartRateText.setText("No heart rate data found.");
                            maxHeartRateText.setText("No heart rate data found.");
                        }
                    });

                    Thread.sleep(5000); // refresh every 5 seconds
                } catch (Exception e) {
                    runOnUiThread(() -> minHeartRateText.setText("Error reading heart rate"));
                    runOnUiThread(() -> avgHeartRateText.setText("Error reading heart rate"));
                    runOnUiThread(() -> maxHeartRateText.setText("Error reading heart rate"));
                    e.printStackTrace();
                    break;
                }
            }
        });
    }

    private void saveHeartDataToFirestore(double min, double avg, double max) {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Log.e("HeartActivity", "User not authenticated");
            return;
        }

        String email = user.getEmail();
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        Map<String, Object> heartData = new HashMap<>();
        heartData.put("min", min);
        heartData.put("avg", avg);
        heartData.put("max", max);

        db.collection("heartData")
                .document(email)
                .collection(today)
                .document("summary")
                .set(heartData)
                .addOnSuccessListener(unused -> Log.d("HeartActivity", "Heart data saved"))
                .addOnFailureListener(e -> Log.e("HeartActivity", "Error saving heart data", e));
    }



}
