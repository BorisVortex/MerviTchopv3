package com.vortex.mervitchop.utils;

import com.vortex.mervitchop.data.models.CartItem;
import com.vortex.mervitchop.data.models.MenuItem;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public interface CartChangeListener {
        void onCartChanged(int totalItems);
    }

    private static CartManager instance;
    private final List<CartItem> items = new ArrayList<>();
    private CartChangeListener listener;

    private CartManager() {
    }

    public static CartManager getInstance() {
        if (instance == null) instance = new CartManager();
        return instance;
    }

    public void setListener(CartChangeListener l) {
        this.listener = l;
    }

    private void notify_() {
        if (listener != null) listener.onCartChanged(getTotalItems());
    }

    public void addItem(MenuItem item) {
        for (CartItem ci : items) {
            if (ci.getMenuItem().id != null
                    && ci.getMenuItem().id.equals(item.id)) {
                ci.setQuantity(ci.getQuantity() + 1);
                notify_();
                return;
            }
        }
        items.add(new CartItem(item, 1));
        notify_();
    }

    public void increase(CartItem ci) {
        ci.setQuantity(ci.getQuantity() + 1);
        notify_();
    }

    public void decrease(CartItem ci) {
        if (ci.getQuantity() > 1) ci.setQuantity(ci.getQuantity() - 1);
        else items.remove(ci);
        notify_();
    }

    public void remove(CartItem ci) {
        items.remove(ci);
        notify_();
    }

    public void clear() {
        items.clear();
        notify_();
    }

    public List<CartItem> getItems() {
        return items;
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getTotalItems() {
        int n = 0;
        for (CartItem ci : items) n += ci.getQuantity();
        return n;
    }

    public double getTotalPrice() {
        double t = 0;
        for (CartItem ci : items) t += ci.getSubtotal();
        return t;
    }

    public String getFormattedTotal() {
        return String.format("%,.0f FCFA", getTotalPrice());
    }
}
