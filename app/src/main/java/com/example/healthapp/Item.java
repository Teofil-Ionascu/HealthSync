package com.example.healthapp;

public class Item {
    private String name;
    private int calories;
    private double carbs;
    private double fats;
    private double protein;
    private int weight;
    private int quantity;
    private String imageUrl;
    private String category;  // Add category field

    // **Empty Constructor for Firebase**
    public Item() {}

    // **Full Constructor**
    public Item(String name, int calories, double carbs, double fats, double protein, int weight, int quantity, String imageUrl, String category) {
        this.name = name;
        this.calories = calories;
        this.carbs = carbs;
        this.fats = fats;
        this.protein = protein;
        this.weight = weight;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
        this.category = category;  // Initialize category
    }

    // **Getters and Setters**
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getCalories() {
        return calories;
    }

    public void setCalories(int calories) {
        this.calories = calories;
    }

    public double getCarbs() {
        return carbs;
    }

    public void setCarbs(double carbs) {
        this.carbs = carbs;
    }

    public double getFats() {
        return fats;
    }

    public void setFats(double fats) {
        this.fats = fats;
    }

    public double getProtein() {
        return protein;
    }

    public void setProtein(double protein) {
        this.protein = protein;
    }

    public String getCategory() {
        return category;  // Return category
    }

    public void setCategory(String category) {
        this.category = category;  // Set category
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
