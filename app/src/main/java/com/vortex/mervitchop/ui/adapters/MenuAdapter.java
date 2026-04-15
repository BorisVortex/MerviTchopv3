package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.MenuItem;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<MenuAdapter.ViewHolder> {

    public interface OnAddClick {
        void onAdd(MenuItem item);
    }

    private final List<MenuItem> items;
    private final Context context;
    private final OnAddClick listener;

    public MenuAdapter(List<MenuItem> items, Context ctx, OnAddClick l) {
        this.items = items;
        this.context = ctx;
        this.listener = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_menu, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        MenuItem item = items.get(pos);

        h.tvName.setText(item.name);
        h.tvDescription.setText(item.description != null ? item.description : "");
        h.tvPrice.setText(item.getFormattedPrice());
        h.tvRating.setText(item.ratingCount > 0
                ? "⭐ " + item.getFormattedRating() : "Nouveau");

        // Badge catégorie
        if (item.categoryName != null && !item.categoryName.isEmpty()) {
            h.tvCategory.setVisibility(View.VISIBLE);
            h.tvCategory.setText(item.categoryName);
        } else {
            h.tvCategory.setVisibility(View.GONE);
        }

        // Image
        if (item.imageUrl != null && !item.imageUrl.isEmpty()) {
            Glide.with(context)
                    .load(item.imageUrl)
                    .placeholder(R.drawable.ic_food_placeholder)
                    .centerCrop()
                    .into(h.imgItem);
        } else {
            h.imgItem.setImageResource(R.drawable.ic_food_placeholder);
        }

        h.btnAdd.setOnClickListener(v -> {
            if (listener != null) listener.onAdd(item);
            // Feedback visuel
            h.btnAdd.setText("✓");
            h.btnAdd.postDelayed(() -> h.btnAdd.setText("+"), 800);
        });

        // Item complet cliquable pour voir les détails
        h.itemView.setOnLongClickListener(v -> {
            android.widget.Toast.makeText(context,
                    item.name + " — " + item.getFormattedPrice(),
                    android.widget.Toast.LENGTH_SHORT).show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView tvName, tvDescription, tvPrice, tvRating, tvCategory;
        Button btnAdd;

        ViewHolder(View v) {
            super(v);
            imgItem = v.findViewById(R.id.imgItem);
            tvName = v.findViewById(R.id.tvName);
            tvDescription = v.findViewById(R.id.tvDescription);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvRating = v.findViewById(R.id.tvRating);
            tvCategory = v.findViewById(R.id.tvCategory);
            btnAdd = v.findViewById(R.id.btnAdd);
        }
    }
}