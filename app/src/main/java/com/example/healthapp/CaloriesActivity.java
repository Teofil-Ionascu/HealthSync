
package com.example.healthapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.healthapp.R.id;
import com.example.healthapp.R.layout;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CaloriesActivity extends AppCompatActivity implements ConsumedItemAdapter.OnConsumedItemChangeListener {
    private ConstraintLayout backButtonLayout;
    private Button addButton;
    private ImageButton doneButton;
    private RecyclerView recyclerView;
    private ConsumedItemAdapter myAdapter;
    private List<ConsumedItem> itemList;
    private FirebaseAuth mAuth = FirebaseAuth.getInstance();
    private FirebaseFirestore db = FirebaseFirestore.getInstance();
    private TextView totalCalories;
    private TextView totalCaloriesProgress;
    private TextView totalGrams;
    private TextView totalProteins;
    private TextView totalFats;
    private TextView totalCarbs;
    private TextView caloriesGoal;
    private TextView proteinsValue;
    private TextView fatsValue;
    private TextView carbsValue;
    private TextView proteinsGoal;
    private TextView fatsGoal;
    private TextView carbsGoal;
    private EditText goalInput;
    private CircularProgressIndicator circularProgressIndicator;
    private LinearProgressIndicator proteinsLinearProgressIndicator;
    private LinearProgressIndicator fatsLinearProgressIndicator;
    private LinearProgressIndicator carbsLinearProgressIndicator;
    private int totalCaloriesValue = 0;
    private double totalCarbsValue = (double)0.0F;
    private double totalFatsValue = (double)0.0F;
    private double totalProteinsValue = (double)0.0F;
    private int totalWeightValue = 0;
    private ImageButton statisticsButton;
    public CaloriesActivity() {
    }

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

        setContentView(R.layout.activity_calories);


        this.totalCalories = (TextView)this.findViewById(id.totalCalories);
        this.totalCaloriesProgress = (TextView)this.findViewById(id.totalCaloriesProgress);
        this.totalGrams = (TextView)this.findViewById(id.totalGrams);
        this.totalProteins = (TextView)this.findViewById(id.totalProteins);
        this.totalFats = (TextView)this.findViewById(id.totalFats);
        this.totalCarbs = (TextView)this.findViewById(id.totalCarbs);
        this.proteinsValue = (TextView)this.findViewById(id.proteinsValue);
        this.fatsValue = (TextView)this.findViewById(id.fatsValue);
        this.carbsValue = (TextView)this.findViewById(id.carbsValue);
        this.proteinsGoal = (TextView)this.findViewById(id.proteinsGoal);
        this.fatsGoal = (TextView)this.findViewById(id.fatsGoal);
        this.carbsGoal = (TextView)this.findViewById(id.carbsGoal);
        this.caloriesGoal = (TextView)this.findViewById(id.caloriesGoal);
        this.goalInput = (EditText)this.findViewById(id.goalInput);
        this.doneButton = (ImageButton)this.findViewById(id.doneButton);
        this.proteinsLinearProgressIndicator = (LinearProgressIndicator)this.findViewById(id.proteinsLinearProgressIndicator);
        this.fatsLinearProgressIndicator = (LinearProgressIndicator)this.findViewById(id.fatsLinearProgressIndicator);
        this.carbsLinearProgressIndicator = (LinearProgressIndicator)this.findViewById(id.carbsLinearProgressIndicator);
        this.circularProgressIndicator = (CircularProgressIndicator)this.findViewById(id.circularProgressIndicator);
        this.circularProgressIndicator.setProgress(this.totalCaloriesValue);
        SharedPreferences sharedPreferences = this.getSharedPreferences("CaloriesGoal", 0);
        int savedGoal = sharedPreferences.getInt("caloriesGoal", 2000);
        this.circularProgressIndicator.setMax(savedGoal);
        this.caloriesGoal.setText("of " + savedGoal + " kcal");
        this.goalInput.setText(String.valueOf(savedGoal));
        this.calculateMacronutrientGoals(savedGoal);
        this.recyclerView = (RecyclerView)this.findViewById(id.recyclerViewCalories);
        this.recyclerView.setLayoutManager(new LinearLayoutManager(this));
        this.itemList = new ArrayList();
        this.myAdapter = new ConsumedItemAdapter(this, this.itemList, this);
        this.recyclerView.setAdapter(this.myAdapter);
        this.addButton = (Button)this.findViewById(id.addProductButton);
        this.addButton.setOnClickListener((view) -> {
            Intent addIntent = new Intent(this, AddProductsActivity.class);
            this.startActivity(addIntent);
        });
        this.backButtonLayout = (ConstraintLayout)this.findViewById(id.backButtonLayout);
        this.backButtonLayout.setOnClickListener((v) -> this.onBackPressed());
        this.doneButton.setOnClickListener((v) -> {
            String inputText = this.goalInput.getText().toString().trim();
            int goalInputInt = Integer.parseInt(inputText);
            this.circularProgressIndicator.setMax(goalInputInt);
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putInt("caloriesGoal", goalInputInt);
            editor.apply();
            if (!inputText.isEmpty()) {
                this.caloriesGoal.setText("of " + inputText + " kcal");
                this.calculateMacronutrientGoals(goalInputInt);
            }

        });

        statisticsButton = findViewById(R.id.statisticsButton);
        statisticsButton.setOnClickListener(v -> {
            Intent intent = new Intent(CaloriesActivity.this, MainActivity.class);
            intent.putExtra("fragmentToLoad", "statistics");
            startActivity(intent);
        });
    }


    private void calculateMacronutrientGoals(int calorieGoal) {
        int proteinGoalGrams = (int)Math.round((double)calorieGoal * (double)0.25F / (double)4.0F);
        int fatGoalGrams = (int)Math.round((double)calorieGoal * (double)0.25F) / 9;
        int carbGoalGrams = (int)Math.round((double)calorieGoal * (double)0.5F) / 4;
        this.proteinsGoal.setText(String.format("of %d", proteinGoalGrams));
        this.fatsGoal.setText(String.format("of %d", fatGoalGrams));
        this.carbsGoal.setText(String.format("of %d", carbGoalGrams));
        this.proteinsLinearProgressIndicator.setMax(proteinGoalGrams);
        this.fatsLinearProgressIndicator.setMax(fatGoalGrams);
        this.carbsLinearProgressIndicator.setMax(carbGoalGrams);
        this.updateLinearProgressIndicators();
    }

    private void updateLinearProgressIndicators() {
        this.proteinsLinearProgressIndicator.setProgress((int)Math.round(this.totalProteinsValue));
        this.fatsLinearProgressIndicator.setProgress((int)Math.round(this.totalFatsValue));
        this.carbsLinearProgressIndicator.setProgress((int)Math.round(this.totalCarbsValue));
    }

    protected void onResume() {
        super.onResume();
        this.fetchConsumedItemsFromFirestore();
        this.circularProgressIndicator.setProgress(this.totalCaloriesValue);
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
    }

    private void fetchConsumedItemsFromFirestore() {
        FirebaseUser currentUser = this.mAuth.getCurrentUser();
        if (currentUser != null) {
            String userEmail = currentUser.getEmail();
            String currentDate = (new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())).format(new Date());
            this.db.collection("consumedItems").document(userEmail).collection(currentDate).get().addOnCompleteListener((task) -> {
                if (task.isSuccessful()) {
                    this.itemList.clear();

                    for(DocumentSnapshot document : (QuerySnapshot)task.getResult()) {
                        String name = document.getString("name");
                        int quantity = document.getLong("quantity") != null ? document.getLong("quantity").intValue() : 0;
                        int calories = document.getLong("calories") != null ? document.getLong("calories").intValue() : 0;
                        double carbs = safeParseDouble(document.get("carbs"));
                        double fats = safeParseDouble(document.get("fats"));
                        double protein = safeParseDouble(document.get("protein"));
                        int weight = document.getLong("weight") != null ? document.getLong("weight").intValue() : 0;
                        String imageUrl = document.getString("imageUrl");
                        ConsumedItem item = new ConsumedItem(name, quantity, calories, carbs, fats, protein, weight, imageUrl);
                        this.itemList.add(item);
                    }

                    this.myAdapter.notifyDataSetChanged();
                    this.calculateAndDisplayTotals();
                } else {
                    Log.w("CaloriesActivity", "Error getting documents.", task.getException());
                }

            });
        }

    }
    private double safeParseDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        } else if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                return 0.0;
            }
        }
        return 0.0;
    }

    private void calculateAndDisplayTotals() {
        this.totalCaloriesValue = 0;
        this.totalCarbsValue = (double)0.0F;
        this.totalFatsValue = (double)0.0F;
        this.totalProteinsValue = (double)0.0F;
        this.totalWeightValue = 0;

        for(ConsumedItem item : this.itemList) {
            int quantity = item.getQuantity();
            this.totalCaloriesValue += item.getCalories() * quantity;
            this.totalCarbsValue += item.getCarbs() * (double)quantity;
            this.totalFatsValue += item.getFats() * (double)quantity;
            this.totalProteinsValue += item.getProtein() * (double)quantity;
            this.totalWeightValue += item.getWeight() * quantity;
        }

        this.totalCalories.setText(this.totalCaloriesValue + " kcal");
        this.totalCaloriesProgress.setText(this.totalCaloriesValue + " kcal");
        this.totalCarbs.setText(String.format("%.2fgr", this.totalCarbsValue));
        this.totalFats.setText(String.format("%.2fgr", this.totalFatsValue));
        this.totalProteins.setText(String.format("%.2fgr", this.totalProteinsValue));
        this.totalGrams.setText(this.totalWeightValue + "gr");
        this.proteinsValue.setText(String.format("%.2f", this.totalProteinsValue));
        this.fatsValue.setText(String.format("%.2f", this.totalFatsValue));
        this.carbsValue.setText(String.format("%.2f", this.totalCarbsValue));
        this.circularProgressIndicator.setProgress(this.totalCaloriesValue);
        this.updateLinearProgressIndicators();
        saveDailyCaloriesToFirestore(totalCaloriesValue);

    }
    private void saveDailyCaloriesToFirestore(int totalCalories) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) return;

        String email = user.getEmail();
        String today = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

        Map<String, Object> data = new HashMap<>();
        data.put("calories", totalCalories);

        db.collection("calories")
                .document(email)
                .collection(today)
                .document("summary")
                .set(data)
                .addOnSuccessListener(aVoid -> Log.d("CaloriesActivity", "Saved total calories: " + totalCalories))
                .addOnFailureListener(e -> Log.e("CaloriesActivity", "Failed to save calories", e));
    }


    public void onConsumedItemChanged() {
        this.calculateAndDisplayTotals();
        this.circularProgressIndicator.setProgress(this.totalCaloriesValue);
    }
}
