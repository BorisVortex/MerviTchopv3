package com.vortex.mervitchop.ui.admin;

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

import com.google.firebase.messaging.FirebaseMessaging;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.repository.AuthRepository;
import com.vortex.mervitchop.databinding.ActivityAdminBinding;
import com.vortex.mervitchop.service.FCMService;
import com.vortex.mervitchop.ui.admin.chat.AdminChatListFragment;
import com.vortex.mervitchop.ui.admin.dashboard.DashboardFragment;
import com.vortex.mervitchop.ui.admin.menu.AdminMenuFragment;
import com.vortex.mervitchop.ui.admin.orders.AdminOrdersFragment;
import com.vortex.mervitchop.ui.admin.profile.AdminProfileFragment;
import com.vortex.mervitchop.ui.auth.LoginActivity;

public class AdminActivity extends AppCompatActivity {

    private ActivityAdminBinding b;

    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    granted -> refreshFcmToken());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        b = ActivityAdminBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());

        askNotificationPermission();
        loadFragment(new DashboardFragment());

        b.bottomNavAdmin.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_dashboard) {
                loadFragment(new DashboardFragment());
                return true;
            }
            if (id == R.id.nav_orders_admin) {
                loadFragment(new AdminOrdersFragment());
                return true;
            }
            if (id == R.id.nav_menu_admin) {
                loadFragment(new AdminMenuFragment());
                return true;
            }
            if (id == R.id.nav_chat_admin) {
                loadFragment(new AdminChatListFragment());
                return true;
            }
            if (id == R.id.nav_profile_admin) {
                loadFragment(new AdminProfileFragment());
                return true;
            }
            return false;
        });

        b.btnLogout.setOnClickListener(v -> {
            new AuthRepository(this).logout();
            startActivity(new Intent(this, LoginActivity.class)
                    .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        });

        handleNotificationIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleNotificationIntent(intent);
    }

    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            } else {
                refreshFcmToken();
            }
        } else {
            refreshFcmToken();
        }
    }

    private void refreshFcmToken() {
        FirebaseMessaging.getInstance().getToken()
                .addOnSuccessListener(FCMService::saveToken);
    }

    private void handleNotificationIntent(Intent intent) {
        if (intent == null) return;
        String type = intent.getStringExtra("type");
        if ("new_order".equals(type)) {
            loadFragment(new AdminOrdersFragment());
            b.bottomNavAdmin.setSelectedItemId(R.id.nav_orders_admin);
        } else if ("new_message".equals(type)) {
            loadFragment(new AdminChatListFragment());
            b.bottomNavAdmin.setSelectedItemId(R.id.nav_chat_admin);
        }
    }

    // ✅ Méthode publique utilisée par AdminChatListFragment et AdminChatFragment
    public void loadFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
                .setCustomAnimations(R.anim.fade_in, R.anim.fade_out)
                .replace(R.id.fragmentContainerAdmin, f)
                .commit();
    }
}