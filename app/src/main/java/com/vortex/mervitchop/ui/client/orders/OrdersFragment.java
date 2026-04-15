package com.vortex.mervitchop.ui.client.orders;

import android.os.Bundle;
import android.view.*;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.models.Order;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.OrderRepository;
import com.vortex.mervitchop.databinding.FragmentOrdersBinding;
import com.vortex.mervitchop.ui.adapters.OrderAdapter;

import java.util.*;

public class OrdersFragment extends Fragment {

    private FragmentOrdersBinding b;
    private OrderAdapter adapter;
    private final List<Order> orders = new ArrayList<>();
    private ListenerRegistration reg;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentOrdersBinding.inflate(inf, c, false);

        b.rvOrders.setLayoutManager(new LinearLayoutManager(getContext()));
        // client = pas d'admin → isAdmin = false, repo = null
        adapter = new OrderAdapter(orders, getContext(), false, null);
        b.rvOrders.setAdapter(adapter);

        loadOrders();
        return b.getRoot();
    }

    private void loadOrders() {
        String uid = FirebaseHelper.getInstance().getCurrentUid();
        if (uid == null) return;

        b.shimmerOrders.startShimmer();
        b.shimmerOrders.setVisibility(View.VISIBLE);
        b.rvOrders.setVisibility(View.GONE);

        reg = new OrderRepository().listenMyOrders(uid,
                new OrderRepository.OnResult<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> data) {
                        requireActivity().runOnUiThread(() -> {
                            b.shimmerOrders.stopShimmer();
                            b.shimmerOrders.setVisibility(View.GONE);
                            orders.clear();
                            orders.addAll(data);
                            adapter.notifyDataSetChanged();
                            boolean empty = data.isEmpty();
                            b.tvEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
                            b.rvOrders.setVisibility(empty ? View.GONE : View.VISIBLE);
                        });
                    }

                    @Override
                    public void onError(String err) {
                        requireActivity().runOnUiThread(() -> {
                            b.shimmerOrders.stopShimmer();
                            b.shimmerOrders.setVisibility(View.GONE);
                        });
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) reg.remove();
        b = null;
    }
}
