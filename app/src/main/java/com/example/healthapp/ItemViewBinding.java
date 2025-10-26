//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.healthapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.viewbinding.ViewBinding;
import androidx.viewbinding.ViewBindings;
import com.example.healthapp.R.id;
import com.example.healthapp.R.layout;

public final class ItemViewBinding implements ViewBinding {
    @NonNull
    private final ConstraintLayout rootView;
    @NonNull
    public final TextView caloriesTextView;
    @NonNull
    public final TextView carbsLetter;
    @NonNull
    public final TextView carbsTextView;
    @NonNull
    public final TextView fatsLetter;
    @NonNull
    public final TextView fatsTextView;
    @NonNull
    public final ImageButton minusButton;
    @NonNull
    public final TextView nameTextView;
    @NonNull
    public final ImageButton plusButton;
    @NonNull
    public final ConstraintLayout productImageLayout;
    @NonNull
    public final ImageView productImageView;
    @NonNull
    public final TextView productQuantity;
    @NonNull
    public final TextView proteinsLetter;
    @NonNull
    public final TextView proteinsTextView;
    @NonNull
    public final TextView weightTextView;

    private ItemViewBinding(@NonNull ConstraintLayout rootView, @NonNull TextView caloriesTextView, @NonNull TextView carbsLetter, @NonNull TextView carbsTextView, @NonNull TextView fatsLetter, @NonNull TextView fatsTextView, @NonNull ImageButton minusButton, @NonNull TextView nameTextView, @NonNull ImageButton plusButton, @NonNull ConstraintLayout productImageLayout, @NonNull ImageView productImageView, @NonNull TextView productQuantity, @NonNull TextView proteinsLetter, @NonNull TextView proteinsTextView, @NonNull TextView weightTextView) {
        this.rootView = rootView;
        this.caloriesTextView = caloriesTextView;
        this.carbsLetter = carbsLetter;
        this.carbsTextView = carbsTextView;
        this.fatsLetter = fatsLetter;
        this.fatsTextView = fatsTextView;
        this.minusButton = minusButton;
        this.nameTextView = nameTextView;
        this.plusButton = plusButton;
        this.productImageLayout = productImageLayout;
        this.productImageView = productImageView;
        this.productQuantity = productQuantity;
        this.proteinsLetter = proteinsLetter;
        this.proteinsTextView = proteinsTextView;
        this.weightTextView = weightTextView;
    }

    @NonNull
    public ConstraintLayout getRoot() {
        return this.rootView;
    }

    @NonNull
    public static ItemViewBinding inflate(@NonNull LayoutInflater inflater) {
        return inflate(inflater, (ViewGroup)null, false);
    }

    @NonNull
    public static ItemViewBinding inflate(@NonNull LayoutInflater inflater, @Nullable ViewGroup parent, boolean attachToParent) {
        View root = inflater.inflate(layout.item_view, parent, false);
        if (attachToParent) {
            parent.addView(root);
        }

        return bind(root);
    }

    @NonNull
    public static ItemViewBinding bind(@NonNull View rootView) {
        int id = R.id.caloriesTextView;
        TextView caloriesTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
        if (caloriesTextView != null) {
            id = R.id.carbsLetter;
            TextView carbsLetter = (TextView)ViewBindings.findChildViewById(rootView, id);
            if (carbsLetter != null) {
                id = R.id.carbsTextView;
                TextView carbsTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
                if (carbsTextView != null) {
                    id = R.id.fatsLetter;
                    TextView fatsLetter = (TextView)ViewBindings.findChildViewById(rootView, id);
                    if (fatsLetter != null) {
                        id = R.id.fatsTextView;
                        TextView fatsTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
                        if (fatsTextView != null) {
                            id = R.id.minusButton;
                            ImageButton minusButton = (ImageButton)ViewBindings.findChildViewById(rootView, id);
                            if (minusButton != null) {
                                id = R.id.nameTextView;
                                TextView nameTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
                                if (nameTextView != null) {
                                    id = R.id.plusButton;
                                    ImageButton plusButton = (ImageButton)ViewBindings.findChildViewById(rootView, id);
                                    if (plusButton != null) {
                                        id = R.id.productImageLayout;
                                        ConstraintLayout productImageLayout = (ConstraintLayout)ViewBindings.findChildViewById(rootView, id);
                                        if (productImageLayout != null) {
                                            id = R.id.productImageView;
                                            ImageView productImageView = (ImageView)ViewBindings.findChildViewById(rootView, id);
                                            if (productImageView != null) {
                                                id = R.id.productQuantity;
                                                TextView productQuantity = (TextView)ViewBindings.findChildViewById(rootView, id);
                                                if (productQuantity != null) {
                                                    id = R.id.proteinsLetter;
                                                    TextView proteinsLetter = (TextView)ViewBindings.findChildViewById(rootView, id);
                                                    if (proteinsLetter != null) {
                                                        id = R.id.proteinsTextView;
                                                        TextView proteinsTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
                                                        if (proteinsTextView != null) {
                                                            id = R.id.weightTextView;
                                                            TextView weightTextView = (TextView)ViewBindings.findChildViewById(rootView, id);
                                                            if (weightTextView != null) {
                                                                return new ItemViewBinding((ConstraintLayout)rootView, caloriesTextView, carbsLetter, carbsTextView, fatsLetter, fatsTextView, minusButton, nameTextView, plusButton, productImageLayout, productImageView, productQuantity, proteinsLetter, proteinsTextView, weightTextView);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        String missingId = rootView.getResources().getResourceName(id);
        throw new NullPointerException("Missing required view with ID: ".concat(missingId));
    }
}
