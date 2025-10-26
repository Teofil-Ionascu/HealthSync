package com.example.healthapp;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat.Type;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import android.content.BroadcastReceiver;
import android.content.IntentFilter;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class SoundActivity extends AppCompatActivity {
    private static final int REQUEST_RECORD_AUDIO_PERMISSION = 100;

    private ConstraintLayout backButtonLayout;
    private TextView soundLevelTextView;
    private TextView soundState;
    private ImageButton statisticsButton;
    private SoundBarVisualizerView soundVisualizer;
    private int minLevel = Integer.MAX_VALUE;
    private int maxLevel = Integer.MIN_VALUE;
    private int totalLevel = 0;
    private int count = 0;



    private final BroadcastReceiver soundLevelReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(android.content.Context context, Intent intent) {
            int soundLevel = intent.getIntExtra("soundLevel", 0);
            soundLevelTextView.setText(""+ soundLevel);
            soundState.setText(getSoundState(soundLevel));
            soundVisualizer.updateVisualizer(soundLevel);

            minLevel = Math.min(minLevel, soundLevel);
            maxLevel = Math.max(maxLevel, soundLevel);
            totalLevel += soundLevel;
            count++;

            if (count >= 10) { // For example, every 10 samples
                saveSoundStatsToFirebase();
                count = 0;
                totalLevel = 0;
            }

        }
    };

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

        setContentView(R.layout.activity_sound);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        soundVisualizer = findViewById(R.id.soundVisualizer);
        soundLevelTextView = findViewById(R.id.soundLevelTextView);
        soundState = findViewById(R.id.soundState);
        backButtonLayout = findViewById(R.id.backButtonLayout);
        statisticsButton = findViewById(R.id.statisticsButton);

        backButtonLayout.setOnClickListener(v -> finish());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, REQUEST_RECORD_AUDIO_PERMISSION);
            } else {
                startSoundService();
            }
        } else {
            startSoundService();
        }


        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }else {
            startSoundService();
        }

        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(SoundActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "statistics");
            startActivity(intent);
        });
    }
    private void saveSoundStatsToFirebase() {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;

        String email = user.getEmail();
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        double avg = count == 0 ? 0 : (double) totalLevel / count;

        Map<String, Object> data = new HashMap<>();
        data.put("min", minLevel);
        data.put("max", maxLevel);
        data.put("avg", avg);

        db.collection("soundData")
                .document(email)
                .collection(today)
                .document("summary")
                .set(data)
                .addOnSuccessListener(aVoid -> {
                    minLevel = Integer.MAX_VALUE;
                    maxLevel = Integer.MIN_VALUE;
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_RECORD_AUDIO_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startSoundService(); // <-- not startSoundMonitoringService()
            } else {
                Toast.makeText(this, "Microphone permission is required", Toast.LENGTH_LONG).show();
                finish();
            }
        }

    }
    private void startSoundService() {
        Intent serviceIntent = new Intent(this, SoundMonitorService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        LocalBroadcastManager.getInstance(this).registerReceiver(soundLevelReceiver, new IntentFilter("com.example.healthapp.SOUND_LEVEL_UPDATED"));
    }

    @Override
    protected void onPause() {
        super.onPause();
        LocalBroadcastManager.getInstance(this).unregisterReceiver(soundLevelReceiver);
    }

    private String getSoundState(int amplitude) {
        if (amplitude < 1000) {
            return "Quiet";
        } else if (amplitude < 3000) {
            return "Normal";
        } else if (amplitude < 6000) {
            return "Noisy";
        } else if (amplitude < 10000) {
            return "Loud";
        } else {
            return amplitude < 14000 ? "Very Loud" : "Too Loud";
        }
    }
}
