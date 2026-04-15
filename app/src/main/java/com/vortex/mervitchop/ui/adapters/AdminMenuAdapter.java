package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.MenuItem;
import com.vortex.mervitchop.data.repository.MenuRepository;
import java.util.List;

public class AdminMenuAdapter
        extends RecyclerView.Adapter<AdminMenuAdapter.ViewHolder> {

    public interface OnMenuAction {
        void onEdit(MenuItem item);
        void onDelete(MenuItem item);
    }

    private final List<MenuItem> items;
    private final Context        context;
    private final MenuRepository repo;
    private final OnMenuAction   actionListener;

    public AdminMenuAdapter(List<MenuItem> items, Context context,
                            MenuRepository repo, OnMenuAction listener) {
        this.items          = items;
        this.context        = context;
        this.repo           = repo;
        this.actionListener = listener;
    }

    @NonNull @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_admin_menu, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        MenuItem item = items.get(position);

        h.tvName.setText(item.name);
        h.tvPrice.setText(item.getFormattedPrice());
        h.tvDescription.setText(
                item.description != null ? item.description : "");

        // Badge disponibilité
        h.tvAvailability.setText(item.available ? "✅ Disponible" : "❌ Indisponible");
        h.tvAvailability.setTextColor(item.available
                ? android.graphics.Color.parseColor("#27AE60")
                : android.graphics.Color.parseColor("#E74C3C"));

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

        // Switch disponibilité
        h.switchAvailable.setOnCheckedChangeListener(null);
        h.switchAvailable.setChecked(item.available);
        h.switchAvailable.setOnCheckedChangeListener((btn, checked) -> {
            repo.toggleAvailability(item.id, checked,
                    new MenuRepository.OnResult<Void>() {
                        @Override public void onSuccess(Void v) {
                            item.available = checked;
                            h.tvAvailability.setText(
                                    checked ? "✅ Disponible" : "❌ Indisponible");
                            h.tvAvailability.setTextColor(checked
                                    ? android.graphics.Color.parseColor("#27AE60")
                                    : android.graphics.Color.parseColor("#E74C3C"));
                        }
                        @Override public void onError(String err) {
                            btn.setChecked(!checked); // Annuler
                            Toast.makeText(context,
                                    "Erreur : " + err, Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // Bouton Modifier
        h.btnEdit.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEdit(item);
        });

        // Bouton Supprimer
        h.btnDelete.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDelete(item);
        });
    }

    @Override public int getItemCount() { return items.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView  imgItem;
        TextView   tvName, tvPrice, tvDescription, tvAvailability;
        Switch     switchAvailable;
        ImageButton btnEdit, btnDelete;

        ViewHolder(View v) {
            super(v);
            imgItem         = v.findViewById(R.id.imgItem);
            tvName          = v.findViewById(R.id.tvName);
            tvPrice         = v.findViewById(R.id.tvPrice);
            tvDescription   = v.findViewById(R.id.tvDescription);
            tvAvailability  = v.findViewById(R.id.tvAvailability);
            switchAvailable = v.findViewById(R.id.switchAvailable);
            btnEdit         = v.findViewById(R.id.btnEdit);
            btnDelete       = v.findViewById(R.id.btnDelete);
        }
    }
}
