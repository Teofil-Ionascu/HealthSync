package com.example.healthapp;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import android.view.View;

public class SleepActivity extends AppCompatActivity {

    private TextView totalSleepTextView, deepSleepTextView, lightSleepTextView, remSleepTextView;
    private ConstraintLayout backButtonLayout;
    private ImageButton statisticsButton;
    private PieChart sleepPieChart;

    private ExecutorService executor;
    private final Handler handler = new Handler();

    @Override
    protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sleep);

        View decorView = getWindow().getDecorView();
        decorView.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
        );

        totalSleepTextView = findViewById(R.id.totalSleepTextView);
        deepSleepTextView = findViewById(R.id.deepSleepTextView);
        lightSleepTextView = findViewById(R.id.lightSleepTextView);
        remSleepTextView = findViewById(R.id.remSleepTextView);
        backButtonLayout = findViewById(R.id.backButtonLayout);
        statisticsButton = findViewById(R.id.statisticsButton);
        sleepPieChart = findViewById(R.id.sleepPieChart);

        executor = Executors.newSingleThreadExecutor();
        handler.post(fetchSleepData);

        backButtonLayout.setOnClickListener(v -> onBackPressed());
        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(SleepActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "statistics");
            startActivity(intent);
        });
    }

    private final Runnable fetchSleepData = () -> executor.execute(() -> {
        FirebaseFirestore db = FirebaseFirestore.getInstance();
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Log.e("SleepActivity", "User not authenticated");
            runOnUiThread(() -> totalSleepTextView.setText("Not signed in"));
            return;
        }

        String email = user.getEmail();
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        db.collection("sleepData")
                .document(email)
                .collection(today)
                .document("summary")
                .get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        double total = doc.getDouble("totalSleep") != null ? doc.getDouble("totalSleep") : 0;
                        double deep = doc.getDouble("deep") != null ? doc.getDouble("deep") : 0;
                        double light = doc.getDouble("light") != null ? doc.getDouble("light") : 0;
                        double rem = doc.getDouble("rem") != null ? doc.getDouble("rem") : 0;

                        runOnUiThread(() -> {
                            totalSleepTextView.setText("Duration of sleep: " + total + "hours"); // decimal
                            deepSleepTextView.setText("Deep: " + decimalToHHMM(deep));
                            lightSleepTextView.setText("Light: " + decimalToHHMM(light));
                            remSleepTextView.setText("REM: " + decimalToHHMM(rem));

                            setupPieChart(deep, light, rem);
                        });

                        if (!doc.contains("totalSleep")) {
                            createInitialSleepData(db, email, today);
                        }
                    } else {
                        createInitialSleepData(db, email, today);
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e("SleepActivity", "Error loading sleep data", e);
                    runOnUiThread(() -> totalSleepTextView.setText("Error loading sleep data"));
                });
    });

    private void setupPieChart(double deep, double light, double rem) {
        ArrayList<PieEntry> entries = new ArrayList<>();
        if (deep > 0) entries.add(new PieEntry((float) (deep * 60), "Deep"));   // convert to minutes
        if (light > 0) entries.add(new PieEntry((float) (light * 60), "Light"));
        if (rem > 0) entries.add(new PieEntry((float) (rem * 60), "REM"));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(14f);
        dataSet.setValueTextColor(android.graphics.Color.WHITE);

        // ✅ Formatter to show percent with % symbol
        dataSet.setValueFormatter(new com.github.mikephil.charting.formatter.ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return Math.round(value) + "%";
            }
        });

        PieData pieData = new PieData(dataSet);
        sleepPieChart.setData(pieData);
        sleepPieChart.setUsePercentValues(true);
        sleepPieChart.setDrawEntryLabels(false);
        sleepPieChart.setDrawHoleEnabled(true);
        sleepPieChart.setHoleColor(android.graphics.Color.TRANSPARENT);
        sleepPieChart.getDescription().setEnabled(false);

        // ✅ Legend settings to center-align it
        Legend legend = sleepPieChart.getLegend();
        legend.setEnabled(true);
        legend.setTextSize(12f);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        sleepPieChart.invalidate(); // refresh
    }


    private void createInitialSleepData(FirebaseFirestore db, String email, String today) {
        Map<String, Object> data = new HashMap<>();
        data.put("totalSleep", 0.0);
        data.put("deep", 0);
        data.put("light", 0);
        data.put("rem", 0);

        db.collection("sleepData")
                .document(email)
                .collection(today)
                .document("summary")
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d("SleepActivity", "Initialized empty sleep fields"))
                .addOnFailureListener(e -> Log.e("SleepActivity", "Error initializing sleep fields", e));
    }

    private String decimalToHHMM(double decimalHours) {
        int hours = (int) decimalHours;
        int minutes = (int) Math.round((decimalHours - hours) * 100); // matches your Firebase format
        return String.format(Locale.getDefault(), "%02d:%02d", hours, minutes);
    }

    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(fetchSleepData, 200);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(fetchSleepData);
    }
}
