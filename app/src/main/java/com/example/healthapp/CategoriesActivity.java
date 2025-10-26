package com.example.healthapp;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CategoriesActivity extends AppCompatActivity {
    private ConstraintLayout backButtonLayout;
    private RecyclerView recyclerView;
    private MyAdapter myAdapter;
    private List<Item> itemList;
    private TextView categoryText;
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

        setContentView(R.layout.activity_categories);

        categoryText = findViewById(R.id.categoryText);
        String category = getIntent().getStringExtra("category");

        if (category != null) {
            categoryText.setText(category);
        }

        db = FirebaseFirestore.getInstance();
        recyclerView = findViewById(R.id.recyclerViewAddProducts);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        itemList = new ArrayList<>();
        myAdapter = new MyAdapter(this, itemList);
        recyclerView.setAdapter(myAdapter);

        fetchItemsFromFirestore(category);

        backButtonLayout = findViewById(R.id.backButtonLayout);
        backButtonLayout.setOnClickListener(view -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void fetchItemsFromFirestore(String category) {
        if (category == null || category.isEmpty()) return;
        String camelCaseCategory = toCamelCase(category);

        db.collection("products")
                .document(camelCaseCategory)
                .collection("items")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        itemList.clear();
                        task.getResult().forEach(document -> {
                            try {
                                String name = (String) document.get("name");
                                int calories = parseInt(document.get("calories"));
                                double carbs = parseDouble(document.get("carbs"));
                                double fats = parseDouble(document.get("fats"));
                                double protein = parseDouble(document.get("protein"));
                                int weight = parseInt(document.get("weight"));
                                int quantity = document.get("quantity") != null ? parseInt(document.get("quantity")) : 0;
                                String imageUrl = document.get("imageUrl") != null ? (String) document.get("imageUrl") : "";
                                String itemCategory = document.get("category") != null ? (String) document.get("category") : category;

                                Item item = new Item(name, calories, carbs, fats, protein, weight, quantity, imageUrl, itemCategory);
                                itemList.add(item);

                                Log.d("FirestoreDebug", "Loaded item: " + name);
                            } catch (Exception e) {
                                Log.e("FirestoreDebug", "Error parsing item manually: ", e);
                            }
                        });
                        myAdapter.notifyDataSetChanged();
                    } else {
                        Log.e("FirestoreDebug", "Firestore query failed: ", task.getException());
                    }
                });
    }



    private String toCamelCase(String input) {
        input = input.trim();
        String[] parts = input.split("\\s+");
        StringBuilder camelCaseString = new StringBuilder(parts[0].toLowerCase());

        for (int i = 1; i < parts.length; i++) {
            camelCaseString.append(parts[i].substring(0, 1).toUpperCase());
            camelCaseString.append(parts[i].substring(1).toLowerCase());
        }

        return camelCaseString.toString();
    }

    private double parseDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        } else if (value instanceof String) {
            try {
                return Double.parseDouble((String) value);
            } catch (NumberFormatException e) {
                Log.e("FirestoreDebug", "Invalid double: " + value);
            }
        }
        return 0.0;
    }

    private int parseInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        } else if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                Log.e("FirestoreDebug", "Invalid int: " + value);
            }
        }
        return 0;
    }

}
