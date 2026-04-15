package com.vortex.mervitchop.data.models;

import android.graphics.Color;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

import java.util.List;
import java.util.Map;

public class Order {
    @DocumentId
    public String id;
    public String userId;
    public String userName;
    public String userEmail;
    public String userPhone;
    public String userCity;
    public String status;
    public double totalPrice;
    public int itemCount;
    public String note;
    public Integer tableNumber;
    public String deliveryAddress;
    public List<Map<String, Object>> items;
    public Timestamp createdAt;
    public Timestamp updatedAt;

    public Order() {
    }

    public String getStatusLabel() {
        if (status == null) return "—";
        switch (status) {
            case "pending":
                return "En attente";
            case "confirmed":
                return "Confirmée";
            case "preparing":
                return "En préparation";
            case "ready":
                return "Prête";
            case "delivered":
                return "Livrée";
            case "cancelled":
                return "Annulée";
            default:
                return status;
        }
    }

    public String getStatusEmoji() {
        if (status == null) return "❓";
        switch (status) {
            case "pending":
                return "⏳";
            case "confirmed":
                return "✅";
            case "preparing":
                return "👨‍🍳";
            case "ready":
                return "🔔";
            case "delivered":
                return "🎉";
            case "cancelled":
                return "❌";
            default:
                return "❓";
        }
    }

    public int getStatusColor() {
        if (status == null) return Color.GRAY;
        switch (status) {
            case "pending":
                return Color.parseColor("#F39C12");
            case "confirmed":
                return Color.parseColor("#3498DB");
            case "preparing":
                return Color.parseColor("#9B59B6");
            case "ready":
                return Color.parseColor("#1ABC9C");
            case "delivered":
                return Color.parseColor("#2ECC71");
            case "cancelled":
                return Color.parseColor("#E74C3C");
            default:
                return Color.GRAY;
        }
    }

    public int getStatusBgColor() {
        if (status == null) return Color.parseColor("#F5F5F5");
        switch (status) {
            case "pending":
                return Color.parseColor("#FEF9E7");
            case "confirmed":
                return Color.parseColor("#EBF5FB");
            case "preparing":
                return Color.parseColor("#F5EEF8");
            case "ready":
                return Color.parseColor("#E8F8F5");
            case "delivered":
                return Color.parseColor("#EAFAF1");
            case "cancelled":
                return Color.parseColor("#FDEDEC");
            default:
                return Color.parseColor("#F5F5F5");
        }
    }

    public String getFormattedPrice() {
        return String.format("%,.0f FCFA", totalPrice);
    }
    public int getItemCount(){
        return this.itemCount;
    }
}