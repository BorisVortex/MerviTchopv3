package com.vortex.mervitchop.ui.admin.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.AuthRepository;
import com.vortex.mervitchop.databinding.FragmentAdminProfileBinding;
import com.vortex.mervitchop.ui.auth.LoginActivity;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ThemeManager;

public class AdminProfileFragment extends Fragment {

    private FragmentAdminProfileBinding b;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentAdminProfileBinding.inflate(inf, c, false);

        setupUserInfo();
        setupThemeToggle();
        setupStats();
        setupButtons();

        return b.getRoot();
    }

    private void setupUserInfo() {
        FirebaseUser user = FirebaseHelper.getInstance().getCurrentUser();
        if (user == null) return;

        b.tvEmail.setText(user.getEmail());
        String name = SessionManager.getInstance(requireContext()).getName();
        if (name == null || name.isEmpty()) name = "Administrateur";
        b.tvName.setText(name);
        b.tvRole.setText("👑 Administrateur");
        String initial = String.valueOf(name.charAt(0)).toUpperCase();
        b.tvAvatar.setText(initial);
    }

    private void setupThemeToggle() {
        b.tvThemeLabel.setText(ThemeManager.getLabel(requireContext()));
        b.switchDarkMode.setOnCheckedChangeListener(null);
        b.switchDarkMode.setChecked(ThemeManager.isDark(requireContext()));
        b.switchDarkMode.setOnCheckedChangeListener((btn, checked) -> {
            ThemeManager.setTheme(requireContext(),
                    checked ? ThemeManager.DARK : ThemeManager.LIGHT);
            b.tvThemeLabel.setText(ThemeManager.getLabel(requireContext()));
        });
    }

    private void setupStats() {
        String uid = FirebaseHelper.getInstance().getCurrentUid();
        if (uid == null) return;

        // Nombre total de commandes
        FirebaseFirestore.getInstance()
                .collection(Constants.COL_ORDERS)
                .get()
                .addOnSuccessListener(snap -> {
                    if (b == null) return;
                    requireActivity().runOnUiThread(() -> {
                        b.tvTotalOrders.setText(String.valueOf(snap.size()));
                        double revenue = 0;
                        for (com.google.firebase.firestore.DocumentSnapshot doc : snap.getDocuments()) {
                            Double price = doc.getDouble("totalPrice");
                            if (price != null) revenue += price;
                        }
                        b.tvTotalRevenue.setText(String.format("%,.0f FCFA", revenue));
                    });
                });

        // Nombre de plats dans le menu
        FirebaseFirestore.getInstance()
                .collection(Constants.COL_MENU_ITEMS)
                .get()
                .addOnSuccessListener(snap -> {
                    if (b == null) return;
                    requireActivity().runOnUiThread(() ->
                            b.tvTotalItems.setText(String.valueOf(snap.size())));
                });
    }

    private void setupButtons() {
        b.btnChangePassword.setOnClickListener(v -> {
            FirebaseUser user = FirebaseHelper.getInstance().getCurrentUser();
            if (user == null || user.getEmail() == null) return;
            FirebaseHelper.getInstance().getAuth()
                    .sendPasswordResetEmail(user.getEmail())
                    .addOnSuccessListener(x -> Toast.makeText(getContext(),
                            "📧 Email de réinitialisation envoyé", Toast.LENGTH_LONG).show())
                    .addOnFailureListener(e -> Toast.makeText(getContext(),
                            "Erreur : " + e.getMessage(), Toast.LENGTH_SHORT).show());
        });

        b.btnLogout.setOnClickListener(v -> {
            new AuthRepository(requireContext()).logout();
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}