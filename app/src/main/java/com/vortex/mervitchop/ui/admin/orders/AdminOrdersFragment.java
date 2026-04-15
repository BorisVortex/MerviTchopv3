
// ══════════════════════════════════════════════════════════════
// AdminOrdersFragment.java — Admin avec onglets de filtrage
// ══════════════════════════════════════════════════════════════
package com.vortex.mervitchop.ui.admin.orders;

import android.os.Bundle;
import android.view.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.tabs.TabLayout;
import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.models.Order;
import com.vortex.mervitchop.data.repository.OrderRepository;
import com.vortex.mervitchop.databinding.FragmentAdminOrdersBinding;
import com.vortex.mervitchop.ui.adapters.OrderAdapter;

import java.util.*;

public class AdminOrdersFragment extends Fragment {

    private FragmentAdminOrdersBinding b;
    private OrderAdapter adapter;
    private final List<Order> orders = new ArrayList<>();
    private ListenerRegistration reg;
    private OrderRepository repo;

    private static final String[] STATUS_KEYS = {
            null,          // Toutes
            "pending",
            "confirmed",
            "preparing",
            "ready",
            "delivered",
            "cancelled"
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentAdminOrdersBinding.inflate(inf, c, false);
        repo = new OrderRepository();

        b.rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new OrderAdapter(orders, getContext(), true, repo);
        b.rvOrders.setAdapter(adapter);

        setupTabs();
        listen(null); // Toutes par défaut
        return b.getRoot();
    }

    private void setupTabs() {
        String[] labels = {
                "Toutes", "En attente", "Confirmées",
                "Préparation", "Prêtes", "Livrées", "Annulées"
        };
        for (String l : labels)
            b.tabLayout.addTab(b.tabLayout.newTab().setText(l));

        b.tabLayout.addOnTabSelectedListener(
                new TabLayout.OnTabSelectedListener() {
                    @Override
                    public void onTabSelected(TabLayout.Tab tab) {
                        listen(STATUS_KEYS[tab.getPosition()]);
                    }

                    @Override
                    public void onTabUnselected(TabLayout.Tab t) {
                    }

                    @Override
                    public void onTabReselected(TabLayout.Tab t) {
                    }
                });
    }

    private void listen(String status) {
        if (reg != null) reg.remove();

        OrderRepository.OnResult<List<Order>> cb =
                new OrderRepository.OnResult<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> data) {
                        requireActivity().runOnUiThread(() -> {
                            orders.clear();
                            orders.addAll(data);
                            adapter.notifyDataSetChanged();
                            b.tvEmpty.setVisibility(
                                    data.isEmpty() ? View.VISIBLE : View.GONE);
                            b.rvOrders.setVisibility(
                                    data.isEmpty() ? View.GONE : View.VISIBLE);
                        });
                    }

                    @Override
                    public void onError(String err) {
                    }
                };

        reg = status == null
                ? repo.listenAllOrders(cb)
                : repo.listenByStatus(status, cb);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) reg.remove();
        b = null;
    }
}
