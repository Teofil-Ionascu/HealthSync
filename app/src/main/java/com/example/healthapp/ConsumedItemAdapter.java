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
import com.example.healthapp.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ConsumedItemAdapter extends RecyclerView.Adapter<ConsumedItemAdapter.MyViewHolder> {

    private List<ConsumedItem> items;
    private Context context;
    private OnConsumedItemChangeListener listener;

    public ConsumedItemAdapter(Context context, List<ConsumedItem> items, OnConsumedItemChangeListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.consumed_item_layout, parent, false);
        return new MyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        Log.d("ConsumedItemAdapter", "Position: " + position + " Item size: " + this.items.size());
        if (position < this.items.size()) {
            ConsumedItem item = this.items.get(position);
            int quantity = item.getQuantity();
            int totalCalories = item.getCalories() * quantity;
            double totalCarbs = item.getCarbs() * quantity;
            double totalFats = item.getFats() * quantity;
            double totalProteins = item.getProtein() * quantity;
            int totalWeight = item.getWeight() * quantity;

            // Set item data to UI elements
            holder.nameTextView.setText(item.getName());
            holder.quantityTextView.setText(String.valueOf(quantity));
            holder.caloriesTextView.setText(totalCalories + " kcal");
            holder.carbsTextView.setText(String.format("%.2f g", totalCarbs));
            holder.fatsTextView.setText(String.format("%.2f g", totalFats));
            holder.proteinTextView.setText(String.format("%.2f g", totalProteins));
            holder.weightTextView.setText(totalWeight + " gr");

            // Load image with Glide
            Glide.with(holder.imageView.getContext()).load(item.getImageUrl()).into(holder.imageView);

            // Handle minus button click
            holder.minusButton.setOnClickListener(v -> {
                int currentPosition = holder.getAdapterPosition();
                if (currentPosition != -1) {
                    decreaseQuantity(currentPosition);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return this.items.size();
    }

    private void decreaseQuantity(int position) {
        if (position >= 0 && position < this.items.size()) {
            ConsumedItem item = this.items.get(position);
            if (item.getQuantity() > 0) {
                int newQuantity = item.getQuantity() - 1;
                item.setQuantity(newQuantity);
                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                if (currentUser != null) {
                    String userEmail = currentUser.getEmail();
                    String currentDate = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(new Date());
                    FirebaseFirestore db = FirebaseFirestore.getInstance();
                    DocumentReference itemDocRef = db.collection("consumedItems")
                            .document(userEmail)
                            .collection(currentDate)
                            .document(item.getName());

                    if (newQuantity > 0) {
                        itemDocRef.update("quantity", newQuantity)
                                .addOnSuccessListener(aVoid -> {
                                    notifyItemChanged(position);
                                    if (listener != null) {
                                        listener.onConsumedItemChanged();
                                    }
                                })
                                .addOnFailureListener(e -> Log.w("ConsumedItemAdapter", "Error updating document", e));
                    } else {
                        itemDocRef.delete()
                                .addOnSuccessListener(aVoid -> {
                                    items.remove(position);
                                    notifyItemRemoved(position);
                                    if (listener != null) {
                                        listener.onConsumedItemChanged();
                                    }
                                })
                                .addOnFailureListener(e -> Log.w("ConsumedItemAdapter", "Error removing document", e));
                    }
                }
            }
        }
    }

    public interface OnConsumedItemChangeListener {
        void onConsumedItemChanged();
    }

    /**
     * ✅ **FIX: Added this missing ViewHolder class**
     */
    public static class MyViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView, quantityTextView, caloriesTextView, carbsTextView, fatsTextView, proteinTextView, weightTextView;
        ImageView imageView;
        ImageButton minusButton;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.nameTextView);
            quantityTextView = itemView.findViewById(R.id.productQuantity);
            caloriesTextView = itemView.findViewById(R.id.caloriesTextView);
            carbsTextView = itemView.findViewById(R.id.carbsTextView);
            fatsTextView = itemView.findViewById(R.id.fatsTextView);
            proteinTextView = itemView.findViewById(R.id.proteinsTextView);
            weightTextView = itemView.findViewById(R.id.weightTextView);
            imageView = itemView.findViewById(R.id.imageview);
            minusButton = itemView.findViewById(R.id.minusButton);
        }
    }
}
