//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.healthapp;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.healthapp.R.id;

public class MyViewHolder extends RecyclerView.ViewHolder {
    ImageView productImageView;
    TextView nameTextView;
    TextView weightTextView;
    TextView caloriesTextView;
    TextView productQuantity;
    ImageButton minusButton;
    ImageButton plusButton;

    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
        this.productImageView = (ImageView)itemView.findViewById(id.productImageView);
        this.nameTextView = (TextView)itemView.findViewById(id.nameTextView);
        this.weightTextView = (TextView)itemView.findViewById(id.weightTextView);
        this.caloriesTextView = (TextView)itemView.findViewById(id.caloriesTextView);
        this.minusButton = (ImageButton)itemView.findViewById(id.minusButton);
        this.plusButton = (ImageButton)itemView.findViewById(id.plusButton);
        this.productQuantity = (TextView)itemView.findViewById(id.productQuantity);
    }
}
