package com.vortex.mervitchop.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.messaging.FirebaseMessaging;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.repository.AuthRepository;
import com.vortex.mervitchop.databinding.ActivityRegisterBinding;
import com.vortex.mervitchop.service.FCMService;
import com.vortex.mervitchop.ui.client.MainActivity;
import com.vortex.mervitchop.utils.ThemeManager;

public class RegisterActivity extends AppCompatActivity {

    private ActivityRegisterBinding b;
    private AuthRepository          repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(ThemeManager.getStoredTheme(this));

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        b    = ActivityRegisterBinding.inflate(getLayoutInflater());
        repo = new AuthRepository(this);
        setContentView(b.getRoot());

        b.cardRegister.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_up));

        b.btnRegister.setOnClickListener(v -> register());
        b.tvLogin.setOnClickListener(v     -> finish());
    }

    private void register() {
        String name    = b.etFullName.getText().toString().trim();
        String email   = b.etEmail.getText().toString().trim();
        String phone   = b.etPhone.getText().toString().trim();
        String city    = b.etCity.getText().toString().trim();
        String pass    = b.etPassword.getText().toString().trim();
        String confirm = b.etConfirm.getText().toString().trim();

        // Reset errors
        b.tilFullName.setError(null);
        b.tilEmail.setError(null);
        b.tilPhone.setError(null);
        b.tilPassword.setError(null);
        b.tilConfirm.setError(null);

        // Validation
        if (name.isEmpty())        { b.tilFullName.setError("Nom requis");              return; }
        if (email.isEmpty())       { b.tilEmail.setError("Email requis");               return; }
        if (phone.isEmpty())       { b.tilPhone.setError("Téléphone requis");           return; }
        if (pass.length() < 6)    { b.tilPassword.setError("Min. 6 caractères");       return; }
        if (!pass.equals(confirm)) { b.tilConfirm.setError("Mots de passe différents"); return; }

        setLoading(true);

        repo.register(email, pass, name, phone, city,
                new AuthRepository.AuthListener() {
                    @Override public void onSuccess(String role) {
                        FirebaseMessaging.getInstance().getToken()
                                .addOnSuccessListener(FCMService::saveToken);
                        runOnUiThread(() -> {
                            setLoading(false);
                            Intent i = new Intent(RegisterActivity.this,
                                    MainActivity.class);
                            i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                                    | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(i);
                        });
                    }
                    @Override public void onError(String msg) {
                        runOnUiThread(() -> {
                            setLoading(false);
                            b.tilEmail.setError(msg);
                        });
                    }
                });
    }

    private void setLoading(boolean on) {
        b.progressBar.setVisibility(on ? View.VISIBLE : View.GONE);
        b.btnRegister.setEnabled(!on);
        b.btnRegister.setText(on ? "Création..." : "CRÉER MON COMPTE");
    }
}