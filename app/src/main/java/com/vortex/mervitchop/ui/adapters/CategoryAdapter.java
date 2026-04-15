package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.view.*;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.Category;

import java.util.List;

public class CategoryAdapter
        extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClick {
        void onClick(Category cat);
    }

    private final List<Category> categories;
    private final Context context;
    private final OnCategoryClick listener;
    private int selectedPos = 0;

    public CategoryAdapter(List<Category> cats, Context ctx, OnCategoryClick l) {
        this.categories = cats;
        this.context = ctx;
        this.listener = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_category, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Category cat = categories.get(pos);
        String label = (cat.icon != null && !cat.icon.isEmpty())
                ? cat.icon + " " + cat.name : cat.name;
        h.tvCategory.setText(label);

        boolean selected = pos == selectedPos;
        h.tvCategory.setBackgroundResource(selected
                ? R.drawable.bg_category_selected
                : R.drawable.bg_category_normal);
        h.tvCategory.setTextColor(ContextCompat.getColor(context,
                selected ? android.R.color.white : R.color.colorPrimary));

        h.itemView.setOnClickListener(v -> {
            int prev = selectedPos;
            selectedPos = pos;
            notifyItemChanged(prev);
            notifyItemChanged(selectedPos);
            if (listener != null) listener.onClick(cat);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategory;

        ViewHolder(View v) {
            super(v);
            tvCategory = v.findViewById(R.id.tvCategory);
        }
    }
}
