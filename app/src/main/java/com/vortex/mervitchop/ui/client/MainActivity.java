package com.vortex.mervitchop.ui.client;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.badge.BadgeDrawable;
import com.google.firebase.messaging.FirebaseMessaging;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.databinding.ActivityMainBinding;
import com.vortex.mervitchop.service.FCMService;
import com.vortex.mervitchop.ui.auth.LoginActivity;
import com.vortex.mervitchop.ui.client.cart.CartFragment;
import com.vortex.mervitchop.ui.client.chat.ChatFragment;
import com.vortex.mervitchop.ui.client.menu.MenuFragment;
import com.vortex.mervitchop.ui.client.orders.OrdersFragment;
import com.vortex.mervitchop.ui.client.profile.ProfileFragment;
import com.vortex.mervitchop.utils.CartManager;

public class MainActivity extends AppCompatActivity
        implements CartManager.CartChangeListener {

    private ActivityMainBinding b;

    // ✅ Launcher pour la permission POST_NOTIFICATIONS (Android 13+)
    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> {
                        // Qu'elle soit accordée ou non, on rafraîchit le token
                        refreshFcmToken();
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        CartManager.getInstance().setListener(this);

        // ✅ Demander la permission de notification au runtime
        askNotificationPermission();

        // Fragment par défaut
        loadFragment(new MenuFragment());

        b.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_menu) {
                loadFragment(new MenuFragment());
                return true;
            }
            if (id == R.id.nav_cart) {
                loadFragment(new CartFragment());
                return true;
            }
            if (id == R.id.nav_orders) {
                loadFragment(new OrdersFragment());
                return true;
            }
            if (id == R.id.nav_chat) {
                loadFragment(new ChatFragment());
                return true;
            }
            if (id == R.id.nav_profile) {
                loadFragment(new ProfileFragment());
                return true;
            }
            return false;
        });

        // Gérer l'intent de notification (ouverture depuis notification)
        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleNotificationIntent(intent);
    }

    // ── Permission notification ───────────────────────────────────────
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // Demander la permission
                notifPermLauncher.launch(
                        Manifest.permission.POST_NOTIFICATIONS);
            } else {
                // Permission déjà accordée
                refreshFcmToken();
            }
        } else {
            // Android < 13 : pas besoin de permission runtime
            refreshFcmToken();
        }
    }

    private void refreshFcmToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(FCMService::saveToken)
                .addOnFailureListener(e ->
                        android.util.Log.e("FCM", "Token error: " + e.getMessage()));
    }

    // ── Gestion de l'intent de notification ──────────────────────────
    private void handleNotificationIntent(Intent intent) {
        if (intent == null) return;
        String type = intent.getStringExtra("type");
        if ("new_message".equals(type)) {
            // Ouvrir le chat
            loadFragment(new ChatFragment());
            b.bottomNav.setSelectedItemId(R.id.nav_chat);
        } else if ("status_update".equals(type) || "new_order".equals(type)) {
            // Ouvrir les commandes
            loadFragment(new OrdersFragment());
            b.bottomNav.setSelectedItemId(R.id.nav_orders);
        }
    }

    // ── Badge panier ──────────────────────────────────────────────────
    @Override
    public void onCartChanged(int total) {
        BadgeDrawable badge = b.bottomNav.getOrCreateBadge(R.id.nav_cart);
        if (total > 0) {
            badge.setVisible(true);
            badge.setNumber(total);
        } else badge.setVisible(false);
    }

    // ── Déconnexion ───────────────────────────────────────────────────
    public void logout() {
        new com.vortex.mervitchop.data.repository.AuthRepository(this).logout();
        CartManager.getInstance().clear();
        startActivity(new Intent(this, LoginActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }

    // ── Navigation ────────────────────────────────────────────────────
    public void loadFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(R.id.fragmentContainer, f)
                .commit();
    }
}