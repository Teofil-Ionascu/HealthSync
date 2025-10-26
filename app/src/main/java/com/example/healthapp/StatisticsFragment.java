package com.example.healthapp;

import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StatisticsFragment extends Fragment {

    private BarChart stepsChart, caloriesChart, heartChart, soundChart, calGainedChart;
    private PieChart sleepPieChart;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_statistics, container, false);

        stepsChart = view.findViewById(R.id.stepsChart);
        caloriesChart = view.findViewById(R.id.caloriesChart);
        heartChart = view.findViewById(R.id.heartChart);
        soundChart = view.findViewById(R.id.soundChart);
        calGainedChart = view.findViewById(R.id.calGainedChart);
        sleepPieChart = view.findViewById(R.id.sleepPieChart);

        loadStatistics();

        return view;
    }

    private void loadStatistics() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) return;
        String email = user.getEmail();
        FirebaseFirestore db = FirebaseFirestore.getInstance();

        List<BarEntry> stepEntries = new ArrayList<>();
        List<BarEntry> caloriesBurnedEntries = new ArrayList<>();
        List<BarEntry> heartEntries = new ArrayList<>();
        List<BarEntry> soundEntries = new ArrayList<>();
        List<BarEntry> calGainedEntries = new ArrayList<>();

        final float[] totalDeep = {0f};
        final float[] totalLight = {0f};
        final float[] totalRem = {0f};

        float CALORIES_PER_STEP = 0.04f;
        String[] dayLabels = getLast7DaysShort();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

        for (int i = 0; i < 7; i++) {
            String date = sdf.format(cal.getTime());
            int finalI = i;

            db.collection("walkData")
                    .document(email)
                    .collection(date)
                    .document("summary")
                    .get()
                    .addOnSuccessListener(doc -> {
                        long steps = doc.contains("steps") ? doc.getLong("steps") : 0L;
                        float calories = steps * CALORIES_PER_STEP;

                        stepEntries.add(new BarEntry(finalI, steps));
                        caloriesBurnedEntries.add(new BarEntry(finalI, calories));

                        int stepGoal = requireActivity().getSharedPreferences("WalkPrefs", Context.MODE_PRIVATE).getInt("stepGoal", 10000);

                        updateBarChart(stepsChart, stepEntries, dayLabels, stepGoal);
                        updateBarChart(caloriesChart, caloriesBurnedEntries, dayLabels, 50);
                    });

            db.collection("heartData")
                    .document(email)
                    .collection(date)
                    .document("summary")
                    .get()
                    .addOnSuccessListener(doc -> {
                        float avg = doc.contains("avg") ? doc.getDouble("avg").floatValue() : 0f;
                        heartEntries.add(new BarEntry(finalI, avg));
                        updateBarChart(heartChart, heartEntries, dayLabels, 200);
                    });

            db.collection("soundData")
                    .document(email)
                    .collection(date)
                    .document("summary")
                    .get()
                    .addOnSuccessListener(doc -> {
                        float avg = doc.contains("avg") ? doc.getDouble("avg").floatValue() : 0f;
                        soundEntries.add(new BarEntry(finalI, avg));
                        updateBarChart(soundChart, soundEntries, dayLabels, 15000);
                    });


            db.collection("calories")
                    .document(email)
                    .collection(date)
                    .document("summary")
                    .get()
                    .addOnSuccessListener(doc -> {
                        float gained = doc.contains("calories") ? doc.getDouble("calories").floatValue() : 0f;
                        calGainedEntries.add(new BarEntry(finalI, gained));

                        int goal = requireActivity()
                                .getSharedPreferences("CaloriesGoal", Context.MODE_PRIVATE)
                                .getInt("caloriesGoal", 2000);

                        updateBarChart(calGainedChart, calGainedEntries, dayLabels, goal);
                    });


            db.collection("sleepData")
                    .document(email)
                    .collection(date)
                    .document("summary")
                    .get()
                    .addOnSuccessListener(doc -> {
                        totalDeep[0] += doc.getDouble("deep") != null ? doc.getDouble("deep").floatValue() : 0f;
                        totalLight[0] += doc.getDouble("light") != null ? doc.getDouble("light").floatValue() : 0f;
                        totalRem[0] += doc.getDouble("rem") != null ? doc.getDouble("rem").floatValue() : 0f;

                        if (finalI == 6) { // Last loop iteration
                            float sum = totalDeep[0] + totalLight[0] + totalRem[0];
                            List<PieEntry> pieEntries = new ArrayList<>();
                            if (totalDeep[0] > 0) pieEntries.add(new PieEntry((totalDeep[0] / sum) * 100, "Deep"));
                            if (totalLight[0] > 0) pieEntries.add(new PieEntry((totalLight[0] / sum) * 100, "Light"));
                            if (totalRem[0] > 0) pieEntries.add(new PieEntry((totalRem[0] / sum) * 100, "REM"));

                            PieDataSet pieDataSet = new PieDataSet(pieEntries, "");
                            pieDataSet.setColors(ColorTemplate.MATERIAL_COLORS);
                            pieDataSet.setValueTextColor(Color.WHITE);
                            pieDataSet.setValueTextSize(12f);
                            pieDataSet.setValueFormatter(new ValueFormatter() {
                                @Override
                                public String getFormattedValue(float value) {
                                    return Math.round(value) + "%";
                                }
                            });

                            PieData pieData = new PieData(pieDataSet);
                            sleepPieChart.setData(pieData);
                            sleepPieChart.setUsePercentValues(true);
                            sleepPieChart.setDrawEntryLabels(false);
                            sleepPieChart.setDrawHoleEnabled(true);
                            sleepPieChart.setHoleColor(Color.TRANSPARENT);

                            // ✅ Legend same as in SleepActivity
                            Legend legend = sleepPieChart.getLegend();
                            legend.setEnabled(true);
                            legend.setTextSize(12f);
                            legend.setForm(Legend.LegendForm.CIRCLE);
                            legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
                            legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
                            legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
                            legend.setDrawInside(false);
                            legend.setYOffset(12);
                            legend.setXOffset(-4);
                            legend.setXEntrySpace(10f);


                            sleepPieChart.getDescription().setEnabled(false);
                            sleepPieChart.invalidate();
                        }
                    });

            cal.add(Calendar.DATE, -1);
        }
    }

    private void updateBarChart(BarChart chart, List<BarEntry> entries, String[] dayLabels, int yMax) {
        BarDataSet dataSet = new BarDataSet(entries, "");

        List<Integer> colors = new ArrayList<>();
        float max = 0;
        for (BarEntry entry : entries) {
            if (entry.getY() > max) max = entry.getY();
        }
        for (BarEntry entry : entries) {
            float ratio = entry.getY() / (max > 0 ? max : 1);
            colors.add(Color.HSVToColor(new float[]{ratio * 120, 1f, 1f}));
        }

        dataSet.setColors(colors);
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.9f);
        data.setDrawValues(false);

        chart.setData(data);
        chart.setFitBars(true);

        chart.getAxisRight().setEnabled(false);
        chart.getAxisLeft().setDrawGridLines(true);
        chart.getAxisLeft().setAxisMinimum(0f);
        chart.getAxisLeft().setAxisMaximum(yMax);

        XAxis xAxis = chart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(dayLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setGranularityEnabled(true);
        xAxis.setDrawGridLines(false);
        xAxis.setLabelRotationAngle(-45);

        chart.getLegend().setEnabled(false);
        Description desc = new Description();
        desc.setText("");
        chart.setDescription(desc);

        chart.invalidate();
    }

    private String[] getLast7DaysShort() {
        String[] labels = new String[7];
        Calendar cal = Calendar.getInstance();
        for (int i = 6; i >= 0; i--) {
            labels[i] = cal.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.SHORT, Locale.getDefault());
            cal.add(Calendar.DATE, -1);
        }
        return labels;
    }
}
