package com.vortex.mervitchop.data.models;

public class CartItem {
    private MenuItem menuItem;
    private int quantity;
    private String note;

    public CartItem(MenuItem item, int qty) {
        this.menuItem = item;
        this.quantity = qty;
    }

    public MenuItem getMenuItem() {
        return menuItem;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getNote() {
        return note != null ? note : "";
    }

    public void setQuantity(int q) {
        this.quantity = q;
    }

    public void setNote(String n) {
        this.note = n;
    }

    public double getSubtotal() {
        return menuItem.price * quantity;
    }

    public String getFormattedSubtotal() {
        return String.format("%,.0f FCFA", getSubtotal());
    }
}