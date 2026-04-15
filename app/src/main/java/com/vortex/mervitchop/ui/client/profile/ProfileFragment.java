package com.vortex.mervitchop.ui.client.profile;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.databinding.FragmentProfileBinding;
import com.vortex.mervitchop.ui.client.MainActivity;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ThemeManager;

import java.util.HashMap;
import java.util.Map;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentProfileBinding.inflate(inf, c, false);
        setupInfo();
        setupTheme();
        setupButtons();
        loadOrderStats();
        return b.getRoot();
    }

    private void setupInfo() {
        FirebaseUser user = FirebaseHelper.getInstance().getCurrentUser();
        if (user == null) return;

        SessionManager sm = SessionManager.getInstance(requireContext());
        String name = sm.getName();
        String phone = sm.getPhone();
        String city = sm.getCity();

        if (name.isEmpty()) name = "Client";
        b.tvName.setText(name);
        b.tvEmail.setText(user.getEmail());
        b.tvPhone.setText(phone.isEmpty() ? "—" : phone);
        b.tvCity.setText(city.isEmpty() ? "—" : city);
        b.tvAvatar.setText(String.valueOf(name.charAt(0)).toUpperCase());
    }

    private void setupTheme() {
        b.tvThemeLabel.setText(ThemeManager.getLabel(requireContext()));
        b.switchDarkMode.setOnCheckedChangeListener(null);
        b.switchDarkMode.setChecked(ThemeManager.isDark(requireContext()));
        b.switchDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            ThemeManager.setTheme(requireContext(),
                    checked ? ThemeManager.DARK : ThemeManager.LIGHT);
            b.tvThemeLabel.setText(ThemeManager.getLabel(requireContext()));
        });
    }

    private void setupButtons() {
        b.btnChangePassword.setOnClickListener(v -> {
            FirebaseUser user = FirebaseHelper.getInstance().getCurrentUser();
            if (user == null || user.getEmail() == null) return;
            FirebaseHelper.getInstance().getAuth()
                    .sendPasswordResetEmail(user.getEmail())
                    .addOnSuccessListener(x -> Toast.makeText(getContext(),
                            "📧 Email de réinitialisation envoyé",
                            Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(),
                            "Erreur : " + e.getMessage(),
                            Toast.LENGTH_SHORT).show());
        });

        b.btnLogout.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity)
                ((MainActivity) getActivity()).logout();
        });
    }

    private void loadOrderStats() {
        String uid = FirebaseHelper.getInstance().getCurrentUid();
        if (uid == null) return;

        FirebaseFirestore.getInstance()
                .collection(Constants.COL_ORDERS)
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(snap -> {
                    if (b == null) return;
                    requireActivity().runOnUiThread(() -> {
                        int total = snap.size();
                        int delivered = 0;
                        double spent = 0;
                        for (com.google.firebase.firestore.DocumentSnapshot doc
                                : snap.getDocuments()) {
                            String status = doc.getString("status");
                            if (Constants.STATUS_DELIVERED.equals(status))
                                delivered++;
                            Double price = doc.getDouble("totalPrice");
                            if (price != null) spent += price;
                        }
                        b.tvTotalOrders.setText(String.valueOf(total));
                        b.tvDelivered.setText(String.valueOf(delivered));
                        b.tvTotalSpent.setText(String.format("%,.0f FCFA", spent));
                    });
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}