package com.vortex.mervitchop.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.messaging.FirebaseMessaging;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.AuthRepository;
import com.vortex.mervitchop.databinding.ActivityLoginBinding;
import com.vortex.mervitchop.service.FCMService;
import com.vortex.mervitchop.ui.admin.AdminActivity;
import com.vortex.mervitchop.ui.client.MainActivity;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.ThemeManager;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";

    private ActivityLoginBinding b;
    private AuthRepository repo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ThemeManager.applyTheme(ThemeManager.getStoredTheme(this));

        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS);

        b = ActivityLoginBinding.inflate(getLayoutInflater());
        repo = new AuthRepository(this);
        setContentView(b.getRoot());

        // ✅ Si déjà connecté, lire le rôle depuis Firestore (pas depuis le cache)
        if (FirebaseHelper.getInstance().isLoggedIn()) {
            String uid = FirebaseHelper.getInstance().getCurrentUid();
            if (uid != null) {
                // Recharger le rôle depuis Firestore pour s'assurer de sa validité
                FirebaseHelper.getInstance().getDb()
                        .collection(Constants.COL_USERS)
                        .document(uid)
                        .get()
                        .addOnSuccessListener(doc -> {
                            String role = Constants.ROLE_CLIENT;
                            if (doc.exists() && doc.getString("role") != null) {
                                role = doc.getString("role");
                            }
                            // Mettre à jour la session avec le rôle réel
                            SessionManager sm = SessionManager.getInstance(this);
                            sm.saveRole(role);
                            Log.d(TAG, "Auto-login: rôle = " + role);
                            redirect(role);
                        })
                        .addOnFailureListener(e -> {
                            // En cas d'erreur réseau, utiliser le cache local
                            String cachedRole = SessionManager.getInstance(this).getRole();
                            Log.w(TAG, "Firestore error, using cached role: " + cachedRole);
                            redirect(cachedRole);
                        });
                return;
            }
        }

        b.cardLogin.startAnimation(
                AnimationUtils.loadAnimation(this, R.anim.slide_up));

        b.btnLogin.setOnClickListener(v -> login());
        b.tvRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
        b.tvForgotPassword.setOnClickListener(v -> forgotPassword());
    }

    private void login() {
        String email = b.etEmail.getText().toString().trim();
        String pass = b.etPassword.getText().toString().trim();

        b.tilEmail.setError(null);
        b.tilPassword.setError(null);

        if (email.isEmpty()) {
            b.tilEmail.setError("Email requis");
            return;
        }
        if (pass.isEmpty()) {
            b.tilPassword.setError("Mot de passe requis");
            return;
        }

        setLoading(true);

        repo.login(email, pass, new AuthRepository.AuthListener() {
            @Override
            public void onSuccess(String role) {
                Log.d(TAG, "Login réussi — rôle reçu : " + role);
                // Sauvegarder le token FCM
                FirebaseMessaging.getInstance().getToken()
                        .addOnSuccessListener(FCMService::saveToken);
                runOnUiThread(() -> {
                    setLoading(false);
                    redirect(role);
                });
            }

            @Override
            public void onError(String msg) {
                runOnUiThread(() -> {
                    setLoading(false);
                    b.tilPassword.setError(msg);
                });
            }
        });
    }

    // ✅ La redirection utilise le rôle passé en paramètre, pas le cache
    private void redirect(String role) {
        Log.d(TAG, "Redirection vers : " + role);
        Intent i;
        if (Constants.ROLE_ADMIN.equals(role)) {
            i = new Intent(this, AdminActivity.class);
            Log.d(TAG, "→ AdminActivity");
        } else {
            i = new Intent(this, MainActivity.class);
            Log.d(TAG, "→ MainActivity");
        }
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    private void forgotPassword() {
        String email = b.etEmail.getText().toString().trim();
        if (email.isEmpty()) {
            b.tilEmail.setError("Entrez votre email");
            return;
        }

        FirebaseHelper.getInstance().getAuth()
                .sendPasswordResetEmail(email)
                .addOnSuccessListener(v ->
                        android.widget.Toast.makeText(this,
                                "📧 Email de réinitialisation envoyé",
                                android.widget.Toast.LENGTH_LONG).show())
                .addOnFailureListener(e ->
                        b.tilEmail.setError(e.getMessage()));
    }

    private void setLoading(boolean on) {
        b.progressBar.setVisibility(on ? View.VISIBLE : View.GONE);
        b.btnLogin.setEnabled(!on);
        b.btnLogin.setText(on ? "Connexion en cours..." : "SE CONNECTER");
    }
}