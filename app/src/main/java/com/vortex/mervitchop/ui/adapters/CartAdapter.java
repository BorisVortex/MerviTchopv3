package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.CartItem;
import com.vortex.mervitchop.utils.CartManager;

import java.util.List;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {

    private final List<CartItem> items;
    private final Context context;
    private final Runnable onChanged;

    public CartAdapter(List<CartItem> items, Context ctx, Runnable onChanged) {
        this.items = items;
        this.context = ctx;
        this.onChanged = onChanged;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_cart, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        CartItem ci = items.get(pos);

        h.tvName.setText(ci.getMenuItem().name);
        h.tvPrice.setText(ci.getMenuItem().getFormattedPrice());
        h.tvSubtotal.setText(ci.getFormattedSubtotal());
        h.tvQty.setText(String.valueOf(ci.getQuantity()));

        if (ci.getMenuItem().imageUrl != null
                && !ci.getMenuItem().imageUrl.isEmpty()) {
            Glide.with(context).load(ci.getMenuItem().imageUrl)
                    .placeholder(R.drawable.ic_food_placeholder)
                    .centerCrop().into(h.imgItem);
        }

        h.btnPlus.setOnClickListener(v -> {
            CartManager.getInstance().increase(ci);
            onChanged.run();
        });
        h.btnMinus.setOnClickListener(v -> {
            CartManager.getInstance().decrease(ci);
            onChanged.run();
        });
        h.btnDelete.setOnClickListener(v -> {
            CartManager.getInstance().remove(ci);
            onChanged.run();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView tvName, tvPrice, tvSubtotal, tvQty;
        ImageButton btnPlus, btnMinus, btnDelete;

        ViewHolder(View v) {
            super(v);
            imgItem = v.findViewById(R.id.imgItem);
            tvName = v.findViewById(R.id.tvName);
            tvPrice = v.findViewById(R.id.tvPrice);
            tvSubtotal = v.findViewById(R.id.tvSubtotal);
            tvQty = v.findViewById(R.id.tvQty);
            btnPlus = v.findViewById(R.id.btnPlus);
            btnMinus = v.findViewById(R.id.btnMinus);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
}