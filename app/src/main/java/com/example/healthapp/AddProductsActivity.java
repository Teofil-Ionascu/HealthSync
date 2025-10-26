package com.example.healthapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddProductsActivity extends AppCompatActivity {
    private ConstraintLayout backButtonLayout;
    private ImageButton fruitsAndVegetablesButton, milkAndEggsButton, meatAndFishButton, bakeryButton, sweetsAndSnacksButton, drinksButton;
    private Spinner categoriesSpinner;
    private Button addProductButton;
    private EditText productNameInput, caloriesInput, carbsInput, fatsInput, proteinInput, weightInput;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    private Map<String, String> categoryMap;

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

        setContentView(R.layout.activity_add_products);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        categoryMap = new HashMap<>();
        categoryMap.put("Fruits and Vegetables", "fruitsAndVegetables");
        categoryMap.put("Milk and Eggs", "milkAndEggs");
        categoryMap.put("Meat and Fish", "meatAndFish");
        categoryMap.put("Bakery", "bakery");
        categoryMap.put("Sweets and Snacks", "sweetsAndSnacks");
        categoryMap.put("Drinks", "drinks");

        initializeViews();
        setupCategoryButtons();
        setupAddProductButton();
        this.backButtonLayout = this.findViewById(R.id.backButtonLayout);
        this.backButtonLayout.setOnClickListener(v -> finish());

    }

    private void initializeViews() {
        backButtonLayout = findViewById(R.id.backButtonLayout);
        fruitsAndVegetablesButton = findViewById(R.id.fruits_and_vegetables_button);
        milkAndEggsButton = findViewById(R.id.milk_and_eggs_button);
        meatAndFishButton = findViewById(R.id.meat_and_fish_button);
        bakeryButton = findViewById(R.id.bakery_button);
        sweetsAndSnacksButton = findViewById(R.id.sweets_and_snacks_button);
        drinksButton = findViewById(R.id.drinks_button);

        categoriesSpinner = findViewById(R.id.categoriesSpinner);
        productNameInput = findViewById(R.id.productNameInput);
        caloriesInput = findViewById(R.id.caloriesInput);
        carbsInput = findViewById(R.id.carbsInput);
        fatsInput = findViewById(R.id.fatsInput);
        proteinInput = findViewById(R.id.proteinInput);
        weightInput = findViewById(R.id.weightInput);
        addProductButton = findViewById(R.id.addProductButton);
    }

    private void setupCategoryButtons() {
        View.OnClickListener categoryClickListener = view -> {
            String category = "";
            if (view == fruitsAndVegetablesButton) category = "Fruits and Vegetables";
            else if (view == milkAndEggsButton) category = "Milk and Eggs";
            else if (view == meatAndFishButton) category = "Meat and Fish";
            else if (view == bakeryButton) category = "Bakery";
            else if (view == sweetsAndSnacksButton) category = "Sweets and Snacks";
            else if (view == drinksButton) category = "Drinks";

            if (!category.isEmpty()) {
                Intent intent = new Intent(this, CategoriesActivity.class);
                intent.putExtra("category", category);
                startActivity(intent);
            }
        };

        fruitsAndVegetablesButton.setOnClickListener(categoryClickListener);
        milkAndEggsButton.setOnClickListener(categoryClickListener);
        meatAndFishButton.setOnClickListener(categoryClickListener);
        bakeryButton.setOnClickListener(categoryClickListener);
        sweetsAndSnacksButton.setOnClickListener(categoryClickListener);
        drinksButton.setOnClickListener(categoryClickListener);
    }

    private void setupAddProductButton() {
        addProductButton.setOnClickListener(view -> addNewProduct());
    }

    private void addNewProduct() {
        String selectedCategory = categoriesSpinner.getSelectedItem().toString();
        String productName = productNameInput.getText().toString().trim();
        String calories = caloriesInput.getText().toString().trim();
        String carbs = carbsInput.getText().toString().trim();
        String fats = fatsInput.getText().toString().trim();
        String protein = proteinInput.getText().toString().trim();
        String weight = weightInput.getText().toString().trim();

        if (productName.isEmpty() || calories.isEmpty() || carbs.isEmpty() || fats.isEmpty() || protein.isEmpty() || weight.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String firestoreCategory = categoryMap.get(selectedCategory);
        if (firestoreCategory == null) {
            Toast.makeText(this, "Invalid category selected", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("products")
                .document(firestoreCategory)
                .collection("items")
                .document(productName)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult().exists()) {
                        Toast.makeText(this, "Product already exists in this category", Toast.LENGTH_SHORT).show();
                    } else {
                        saveNewProduct(firestoreCategory, productName, calories, carbs, fats, protein, weight);
                    }
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error checking for existing product", Toast.LENGTH_SHORT).show());
    }

    private void saveNewProduct(String category, String name, String calories, String carbs, String fats, String protein, String weight) {
        Map<String, Object> newProduct = new HashMap<>();
        newProduct.put("name", name);
        newProduct.put("calories", calories);
        newProduct.put("carbs", carbs);
        newProduct.put("fats", fats);
        newProduct.put("protein", protein);
        newProduct.put("weight", weight);

        db.collection("products")
                .document(category)
                .collection("items")
                .document(name)
                .set(newProduct)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Product added successfully", Toast.LENGTH_SHORT).show();
                    clearInputFields();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error adding product", Toast.LENGTH_SHORT).show());
    }

    private void clearInputFields() {
        productNameInput.setText("");
        caloriesInput.setText("");
        carbsInput.setText("");
        fatsInput.setText("");
        proteinInput.setText("");
        weightInput.setText("");
    }
}
