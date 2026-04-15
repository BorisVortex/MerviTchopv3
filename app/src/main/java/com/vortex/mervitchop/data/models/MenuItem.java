package com.vortex.mervitchop.data.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

public class MenuItem {
    @DocumentId
    public String id;
    public String categoryId;
    public String categoryName;
    public String name;
    public String description;
    public double price;
    public String imageUrl;
    public boolean available = true;
    public double rating = 0.0;
    public int ratingCount = 0;
    public int sortOrder = 0;
    public Timestamp createdAt;

    public MenuItem() {
    }

    public String getFormattedPrice() {
        return String.format("%,.0f FCFA", price);
    }

    public String getFormattedRating() {
        return ratingCount > 0 ? String.format("%.1f (%d)", rating, ratingCount) : "Nouveau";
    }
}