package com.vortex.mervitchop.data.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

public class User {
    @DocumentId
    public String id;
    public String fullName;
    public String email;
    public String phone;
    public String city;
    public String role;
    public String avatarUrl;
    public String fcmToken;
    public Timestamp createdAt;

    public User() {
    }

    public User(String fullName, String email, String phone,
                String city, String role) {
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.city = city;
        this.role = role;
        this.createdAt = Timestamp.now();
    }

    public String getInitial() {
        if (fullName != null && !fullName.isEmpty())
            return String.valueOf(fullName.charAt(0)).toUpperCase();
        return "U";
    }
}