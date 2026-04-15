package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.Order;
import com.vortex.mervitchop.data.repository.OrderRepository;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.DateUtils;

import java.util.List;
import java.util.Map;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private final List<Order> orders;
    private final Context context;
    private final boolean isAdmin;
    private final OrderRepository repo;

    public OrderAdapter(List<Order> orders, Context ctx,
                        boolean isAdmin, OrderRepository repo) {
        this.orders = orders;
        this.context = ctx;
        this.isAdmin = isAdmin;
        this.repo = repo;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_order, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Order order = orders.get(pos);

        // En-tête
        h.tvOrderId.setText("#" + (order.id != null
                ? order.id.substring(0, Math.min(8, order.id.length())).toUpperCase()
                : "——"));
        h.tvDate.setText(order.createdAt != null
                ? DateUtils.formatDate(order.createdAt.toDate()) : "");

        // Statut
        h.tvStatus.setText(order.getStatusEmoji() + " " + order.getStatusLabel());
        h.tvStatus.setTextColor(order.getStatusColor());
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(order.getStatusBgColor());
        bg.setCornerRadius(20f);
        h.tvStatus.setBackground(bg);

        // Prix
        h.tvTotal.setText(order.getFormattedPrice());
        h.tvItemCount.setText(order.itemCount + " article(s)");

        // Infos client (admin uniquement)
        if (isAdmin) {
            h.layoutClientInfo.setVisibility(View.VISIBLE);
            h.tvClientName.setText("👤 " + safeStr(order.userName, "—"));
            h.tvClientPhone.setText("📞 " + safeStr(order.userPhone, "—"));
            h.tvClientEmail.setText("✉️ " + safeStr(order.userEmail, "—"));
            h.tvClientCity.setText("📍 " + safeStr(order.userCity, "—"));
            if (order.deliveryAddress != null && !order.deliveryAddress.isEmpty()) {
                h.tvDeliveryAddress.setVisibility(View.VISIBLE);
                h.tvDeliveryAddress.setText("🏠 " + order.deliveryAddress);
            } else {
                h.tvDeliveryAddress.setVisibility(View.GONE);
            }
        } else {
            h.layoutClientInfo.setVisibility(View.GONE);
        }

        // Note
        if (order.note != null && !order.note.isEmpty()) {
            h.tvNote.setVisibility(View.VISIBLE);
            h.tvNote.setText("📝 " + order.note);
        } else {
            h.tvNote.setVisibility(View.GONE);
        }

        // Détail des items (expandable)
        h.layoutItems.removeAllViews();
        if (order.items != null && !order.items.isEmpty()) {
            h.layoutItems.setVisibility(View.VISIBLE);
            for (Map<String, Object> item : order.items) {
                View row = LayoutInflater.from(context)
                        .inflate(R.layout.item_order_detail_row, h.layoutItems, false);
                TextView tvItem = row.findViewById(R.id.tvItemName);
                TextView tvSub = row.findViewById(R.id.tvItemSubtotal);
                String name = (String) item.get("name");
                Object qty = item.get("quantity");
                Object sub = item.get("subtotal");
                tvItem.setText((name != null ? name : "?") + " x" + qty);
                tvSub.setText(sub != null
                        ? String.format("%,.0f FCFA", ((Number) sub).doubleValue()) : "");
                h.layoutItems.addView(row);
            }
        } else {
            h.layoutItems.setVisibility(View.GONE);
        }

        // Contrôles admin
        h.layoutAdmin.setVisibility(isAdmin ? View.VISIBLE : View.GONE);
        if (isAdmin && repo != null) setupAdminSpinner(h, order, pos);
    }

    private void setupAdminSpinner(ViewHolder h, Order order, int pos) {
        String[] statuses = {
                Constants.STATUS_PENDING, Constants.STATUS_CONFIRMED,
                Constants.STATUS_PREPARING, Constants.STATUS_READY,
                Constants.STATUS_DELIVERED, Constants.STATUS_CANCELLED
        };
        String[] labels = {
                "⏳ En attente", "✅ Confirmée",
                "👨‍🍳 En préparation", "🔔 Prête",
                "🎉 Livrée", "❌ Annulée"
        };

        ArrayAdapter<String> sa = new ArrayAdapter<>(context,
                android.R.layout.simple_spinner_item, labels);
        sa.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        h.spinnerStatus.setAdapter(sa);

        for (int i = 0; i < statuses.length; i++)
            if (statuses[i].equals(order.status)) {
                h.spinnerStatus.setSelection(i);
                break;
            }

        h.btnUpdate.setOnClickListener(v -> {
            int sel = h.spinnerStatus.getSelectedItemPosition();
            String newStatus = statuses[sel];
            if (newStatus.equals(order.status)) {
                Toast.makeText(context, "Statut inchangé", Toast.LENGTH_SHORT).show();
                return;
            }
            h.btnUpdate.setEnabled(false);
            repo.updateStatus(order.id, newStatus, order.userId,
                    new OrderRepository.OnResult<Void>() {
                        @Override
                        public void onSuccess(Void d) {
                            ((android.app.Activity) context).runOnUiThread(() -> {
                                order.status = newStatus;
                                notifyItemChanged(pos);
                                Toast.makeText(context,
                                        "Statut mis à jour ✅",
                                        Toast.LENGTH_SHORT).show();
                            });
                        }

                        @Override
                        public void onError(String e) {
                            ((android.app.Activity) context).runOnUiThread(() -> {
                                h.btnUpdate.setEnabled(true);
                                Toast.makeText(context,
                                        "Erreur : " + e,
                                        Toast.LENGTH_SHORT).show();
                            });
                        }
                    });
        });
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    private String safeStr(String v, String fb) {
        return (v != null && !v.isEmpty()) ? v : fb;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvDate, tvStatus, tvTotal, tvItemCount;
        TextView tvClientName, tvClientPhone, tvClientEmail,
                tvClientCity, tvDeliveryAddress, tvNote;
        LinearLayout layoutClientInfo, layoutItems, layoutAdmin;
        Spinner spinnerStatus;
        Button btnUpdate;

        ViewHolder(View v) {
            super(v);
            tvOrderId = v.findViewById(R.id.tvOrderId);
            tvDate = v.findViewById(R.id.tvDate);
            tvStatus = v.findViewById(R.id.tvStatus);
            tvTotal = v.findViewById(R.id.tvTotal);
            tvItemCount = v.findViewById(R.id.tvItemCount);
            tvClientName = v.findViewById(R.id.tvClientName);
            tvClientPhone = v.findViewById(R.id.tvClientPhone);
            tvClientEmail = v.findViewById(R.id.tvClientEmail);
            tvClientCity = v.findViewById(R.id.tvClientCity);
            tvDeliveryAddress = v.findViewById(R.id.tvDeliveryAddress);
            tvNote = v.findViewById(R.id.tvNote);
            layoutClientInfo = v.findViewById(R.id.layoutClientInfo);
            layoutItems = v.findViewById(R.id.layoutItems);
            layoutAdmin = v.findViewById(R.id.layoutAdmin);
            spinnerStatus = v.findViewById(R.id.spinnerStatus);
            btnUpdate = v.findViewById(R.id.btnUpdateStatus);
        }
    }
}
