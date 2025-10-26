package com.example.healthapp;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.healthapp.databinding.ItemViewBinding;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

    private Context context;
    private List<Item> itemList;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    public MyAdapter(Context context, List<Item> itemList) {
        this.context = context;
        this.itemList = itemList;
        this.db = FirebaseFirestore.getInstance();
        this.mAuth = FirebaseAuth.getInstance();
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemViewBinding binding = ItemViewBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new MyViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Item item = itemList.get(position);
        Log.d("MyAdapter", "Binding item: " + item.toString());

        holder.binding.nameTextView.setText(item.getName());
        holder.binding.weightTextView.setText(String.valueOf(item.getWeight()));
        holder.binding.caloriesTextView.setText(String.valueOf(item.getCalories()));
        holder.binding.productQuantity.setText(String.valueOf(item.getQuantity()));
        holder.binding.proteinsTextView.setText(String.valueOf(item.getProtein()));
        holder.binding.fatsTextView.setText(String.valueOf(item.getFats()));
        holder.binding.carbsTextView.setText(String.valueOf(item.getCarbs()));

        // Load image using Glide
        String imageUrl = item.getImageUrl();
        Log.d("MyAdapter", "Loading image from URL: " + imageUrl);
        if (imageUrl != null && !imageUrl.isEmpty()) {
            Glide.with(context).load(imageUrl).into(holder.binding.productImageView);
        } else {
            holder.binding.productImageView.setImageResource(R.drawable.placeholder); // fallback image
        }


        // Plus button click listener
        holder.binding.plusButton.setOnClickListener(v -> {
            int currentQuantity = item.getQuantity();
            item.setQuantity(currentQuantity + 1);
            holder.binding.productQuantity.setText(String.valueOf(item.getQuantity()));
            fetchProductData(item.getCategory(), item.getName(), currentQuantity + 1);
        });

        // Minus button click listener
        holder.binding.minusButton.setOnClickListener(v -> {
            int currentQuantity = item.getQuantity();
            if (currentQuantity > 0) {
                item.setQuantity(currentQuantity - 1);
                holder.binding.productQuantity.setText(String.valueOf(item.getQuantity()));
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    private void fetchProductData(String category, String itemName, int quantity) {
        String camelCaseCategory = toCamelCase(category);
        DocumentReference productRef = db.collection("products")
                .document(camelCaseCategory)
                .collection("items")
                .document(itemName);

        productRef.get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    String name = document.getString("name");
                    float weight = Float.parseFloat(document.getString("weight"));
                    float calories = Float.parseFloat(document.getString("calories"));
                    float protein = Float.parseFloat(document.getString("protein"));
                    float fats = Float.parseFloat(document.getString("fats"));
                    float carbs = Float.parseFloat(document.getString("carbs"));
                    String imageUrl = document.getString("imageUrl");

                    Log.d("MyAdapter", "Fetched Image URL: " + imageUrl);
                    addItemToFirestore(name, quantity, calories, carbs, fats, protein, weight, imageUrl);
                }
            }
        });
    }

    private void addItemToFirestore(String itemName, int quantity, float calories, float carbs, float fats, float protein, float weight, String imageUrl) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userEmail = currentUser.getEmail();
            String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());

            DocumentReference userDocRef = db.collection("consumedItems").document(userEmail);
            DocumentReference itemDocRef = userDocRef.collection(currentDate).document(itemName);

            itemDocRef.get().addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DocumentSnapshot document = task.getResult();
                    if (document.exists()) {
                        int currentQuantity = document.getLong("quantity").intValue();
                        int newQuantity = currentQuantity + 1;

                        Log.d("CaloriesActivity", "quantity " + quantity + " currentQuantity: " + currentQuantity + " new quantity: " + newQuantity);
                        itemDocRef.update("quantity", newQuantity)
                                .addOnSuccessListener(aVoid -> Log.d("CaloriesActivity", "Item quantity updated"))
                                .addOnFailureListener(e -> Log.w("CaloriesActivity", "Error updating document", e));
                    } else {
                        Map<String, Object> itemData = new HashMap<>();
                        itemData.put("name", itemName);
                        itemData.put("quantity", 1);
                        itemData.put("calories", calories);
                        itemData.put("carbs", carbs);
                        itemData.put("fats", fats);
                        itemData.put("protein", protein);
                        itemData.put("weight", weight);
                        itemData.put("imageUrl", imageUrl);

                        itemDocRef.set(itemData)
                                .addOnSuccessListener(aVoid -> Log.d("CaloriesActivity", "Item added"))
                                .addOnFailureListener(e -> Log.w("CaloriesActivity", "Error adding document", e));
                    }
                } else {
                    Log.w("CaloriesActivity", "Failed to get item document", task.getException());
                }
            });
        } else {
            Log.d("CaloriesActivity", "No user is signed in");
        }
    }

    private String toCamelCase(String s) {
        String[] parts = s.split(" ");
        StringBuilder camelCaseString = new StringBuilder(parts[0].toLowerCase());

        for (int i = 1; i < parts.length; i++) {
            camelCaseString.append(toProperCase(parts[i]));
        }
        return camelCaseString.toString();
    }

    private String toProperCase(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1).toLowerCase();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {
        private final ItemViewBinding binding;

        public MyViewHolder(ItemViewBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
