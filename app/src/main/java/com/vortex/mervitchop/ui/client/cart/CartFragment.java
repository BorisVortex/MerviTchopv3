package com.vortex.mervitchop.ui.client.cart;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.OrderRepository;
import com.vortex.mervitchop.databinding.FragmentCartBinding;
import com.vortex.mervitchop.ui.adapters.CartAdapter;
import com.vortex.mervitchop.utils.CartManager;

public class CartFragment extends Fragment {

    private FragmentCartBinding b;
    private CartAdapter adapter;
    private final CartManager cart = CartManager.getInstance();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentCartBinding.inflate(inf, c, false);

        setupRecycler();
        setupSummary();
        setupButtons();
        refresh();
        return b.getRoot();
    }

    private void setupRecycler() {
        b.rvCart.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new CartAdapter(cart.getItems(), getContext(), this::refresh);
        b.rvCart.setAdapter(adapter);
    }

    private void setupSummary() {
        // Pré-remplir les infos client connues
        SessionManager sm = SessionManager.getInstance(requireContext());
        b.tvClientName.setText(sm.getName());
        b.tvClientPhone.setText(sm.getPhone());
        b.tvClientCity.setText(sm.getCity());
    }

    private void setupButtons() {
        b.btnOrder.setOnClickListener(v -> placeOrder());
        b.btnClear.setOnClickListener(v -> {
            cart.clear();
            refresh();
        });
    }

    private void refresh() {
        boolean empty = cart.isEmpty();
        b.layoutEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        b.layoutContent.setVisibility(empty ? View.GONE : View.VISIBLE);
        b.layoutSuccess.setVisibility(View.GONE);

        b.tvTotal.setText(cart.getFormattedTotal());
        b.tvItemCount.setText(cart.getTotalItems() + " article(s)");
        b.tvSubtotal.setText("Sous-total : " + cart.getFormattedTotal());
        adapter.notifyDataSetChanged();
    }

    private void placeOrder() {
        if (cart.isEmpty()) return;

        // Récupérer les infos saisies
        String name = b.tvClientName.getText().toString().trim();
        String phone = b.tvClientPhone.getText().toString().trim();
        String city = b.tvClientCity.getText().toString().trim();
        String address = b.tvDeliveryAddress.getText().toString().trim();
        String note = b.tvNote.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            b.tilClientName.setError("Nom requis");
            return;
        }
        if (phone.isEmpty()) {
            b.tilClientPhone.setError("Téléphone requis");
            return;
        }
        b.tilClientName.setError(null);
        b.tilClientPhone.setError(null);

        FirebaseUser user = FirebaseHelper.getInstance().getCurrentUser();
        if (user == null) return;

        setLoading(true);

        new OrderRepository().createOrder(
                user.getUid(), name, user.getEmail(),
                phone, city,
                cart.getItems(), cart.getTotalPrice(),
                note, address,
                new OrderRepository.OnResult<String>() {
                    @Override
                    public void onSuccess(String orderId) {
                        requireActivity().runOnUiThread(() -> {
                            // Sauvegarder les infos pour la prochaine fois
                            SessionManager sm =
                                    SessionManager.getInstance(requireContext());
                            sm.saveName(name);
                            sm.savePhone(phone);
                            sm.saveCity(city);

                            cart.clear();
                            setLoading(false);
                            showSuccess();
                        });
                    }

                    @Override
                    public void onError(String err) {
                        requireActivity().runOnUiThread(() -> {
                            setLoading(false);
                            Toast.makeText(getContext(),
                                    "Erreur : " + err, Toast.LENGTH_SHORT).show();
                        });
                    }
                });
    }

    private void showSuccess() {
        b.layoutContent.setVisibility(View.GONE);
        b.layoutEmpty.setVisibility(View.GONE);
        b.layoutSuccess.setVisibility(View.VISIBLE);
        // Retour automatique après 3s
        b.layoutSuccess.postDelayed(() -> {
            if (b != null) refresh();
        }, 3500);
    }

    private void setLoading(boolean on) {
        b.progressOrder.setVisibility(on ? View.VISIBLE : View.GONE);
        b.btnOrder.setEnabled(!on);
        b.btnOrder.setText(on ? "Envoi en cours..." : "CONFIRMER LA COMMANDE");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}