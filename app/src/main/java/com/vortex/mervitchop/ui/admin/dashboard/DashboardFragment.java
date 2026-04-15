package com.vortex.mervitchop.ui.admin.dashboard;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.models.Order;
import com.vortex.mervitchop.data.repository.OrderRepository;
import com.vortex.mervitchop.databinding.FragmentDashboardBinding;
import com.vortex.mervitchop.utils.Constants;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding b;
    private ListenerRegistration reg;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c,
                             @Nullable Bundle s) {
        b = FragmentDashboardBinding.inflate(inf, c, false);
        listenStats();
        return b.getRoot();
    }

    private void listenStats() {
        reg = new OrderRepository().listenAllOrders(
                new OrderRepository.OnResult<List<Order>>() {
                    @Override
                    public void onSuccess(List<Order> orders) {
                        requireActivity().runOnUiThread(() -> updateUI(orders));
                    }
                    @Override
                    public void onError(String err) {}
                });
    }

    private void updateUI(List<Order> orders) {
        int total     = orders.size();
        int pending   = 0;
        int preparing = 0;
        int delivered = 0;
        int cancelled = 0;
        double revenue = 0;

        for (Order o : orders) {
            if (o.totalPrice > 0) revenue += o.totalPrice;
            if (o.status == null) continue;
            switch (o.status) {
                case Constants.STATUS_PENDING:   pending++;   break;
                case Constants.STATUS_PREPARING: preparing++; break;
                case Constants.STATUS_DELIVERED: delivered++; revenue += 0; break;
                case Constants.STATUS_CANCELLED: cancelled++; break;
            }
        }

        // ✅ IDs synchronisés avec le layout
        b.tvTotal.setText(String.valueOf(total));
        b.tvRevenue.setText(String.format("%,.0f", revenue));
        b.tvPending.setText(String.valueOf(pending));
        b.tvPreparing.setText(String.valueOf(preparing));
        b.tvDelivered.setText(String.valueOf(delivered));
        b.tvCancelled.setText(String.valueOf(cancelled));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) reg.remove();
        b = null;
    }
}