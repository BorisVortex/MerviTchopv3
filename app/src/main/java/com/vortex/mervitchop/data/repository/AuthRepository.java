package com.vortex.mervitchop.data.repository;

import android.content.Context;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.models.User;
import com.vortex.mervitchop.data.remote.ApiCallback;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.utils.Constants;

public class AuthRepository {

    private static final String TAG = "AuthRepository";

    public interface AuthListener {
        void onSuccess(String role);

        void onError(String message);
    }

    private final FirebaseAuth auth = FirebaseHelper.getInstance().getAuth();
    private final FirebaseFirestore db = FirebaseHelper.getInstance().getDb();
    private final SessionManager session;

    public AuthRepository(Context ctx) {
        session = SessionManager.getInstance(ctx);
    }

    // ── Connexion ─────────────────────────────────────────────────────
    public void login(String email, String password, AuthListener listener) {
        auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    Log.d(TAG, "Auth OK — uid: " + uid);

                    // ✅ Lire le profil Firestore pour obtenir le VRAI rôle
                    db.collection(Constants.COL_USERS)
                            .document(uid)
                            .get()
                            .addOnSuccessListener(doc -> {
                                String role = Constants.ROLE_CLIENT; // défaut sécurisé
                                String name = "";
                                String phone = "";
                                String city = "";

                                if (doc.exists()) {
                                    String r = doc.getString("role");
                                    // ✅ N'accepter que les valeurs connues
                                    if (Constants.ROLE_ADMIN.equals(r)) {
                                        role = Constants.ROLE_ADMIN;
                                    } else {
                                        role = Constants.ROLE_CLIENT;
                                    }
                                    name = safeStr(doc.getString("fullName"), "");
                                    phone = safeStr(doc.getString("phone"), "");
                                    city = safeStr(doc.getString("city"), "");
                                } else {
                                    // Document inexistant → créer le profil client
                                    Log.w(TAG, "Profil Firestore absent → création auto");
                                    createDefaultProfile(uid,
                                            result.getUser().getEmail());
                                }

                                Log.d(TAG, "Rôle lu depuis Firestore : " + role);
                                session.save(role, name, phone, city);
                                listener.onSuccess(role);
                            })
                            .addOnFailureListener(e -> {
                                // Erreur Firestore → rôle client par défaut
                                Log.e(TAG, "Firestore error: " + e.getMessage());
                                session.save(Constants.ROLE_CLIENT, "", "", "");
                                listener.onSuccess(Constants.ROLE_CLIENT);
                            });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Auth error: " + e.getMessage());
                    listener.onError("Email ou mot de passe incorrect");
                });
    }

    // ── Inscription ───────────────────────────────────────────────────
    public void register(String email, String password, String fullName,
                         String phone, String city, AuthListener listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    User user = new User(fullName, email, phone, city,
                            Constants.ROLE_CLIENT);
                    db.collection(Constants.COL_USERS).document(uid).set(user)
                            .addOnSuccessListener(v -> {
                                session.save(Constants.ROLE_CLIENT, fullName, phone, city);
                                listener.onSuccess(Constants.ROLE_CLIENT);
                            })
                            .addOnFailureListener(e -> listener.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> {
                    String msg = e.getMessage();
                    if (msg != null && msg.contains("already in use"))
                        msg = "Cet email est déjà utilisé";
                    else if (msg != null && msg.contains("password"))
                        msg = "Mot de passe trop faible (min. 6 caractères)";
                    listener.onError(msg);
                });
    }

    // ── Déconnexion ───────────────────────────────────────────────────
    public void logout() {
        auth.signOut();
        session.clear();
    }

    // ── Réinitialisation mot de passe ─────────────────────────────────
    public void resetPassword(String email, ApiCallback cb) {
        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(v -> cb.onSuccess(""))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Créer un admin (depuis la console ou un script) ───────────────
    public void createAdmin(String email, String password,
                            String fullName, String city,
                            AuthListener listener) {
        auth.createUserWithEmailAndPassword(email, password)
                .addOnSuccessListener(result -> {
                    String uid = result.getUser().getUid();
                    User user = new User(fullName, email, "", city,
                            Constants.ROLE_ADMIN);
                    db.collection(Constants.COL_USERS).document(uid).set(user)
                            .addOnSuccessListener(v ->
                                    listener.onSuccess(Constants.ROLE_ADMIN))
                            .addOnFailureListener(e ->
                                    listener.onError(e.getMessage()));
                })
                .addOnFailureListener(e -> listener.onError(e.getMessage()));
    }

    // ── Helpers ───────────────────────────────────────────────────────
    private void createDefaultProfile(String uid, String email) {
        User u = new User("", email, "", "", Constants.ROLE_CLIENT);
        db.collection(Constants.COL_USERS).document(uid).set(u);
    }

    private String safeStr(String val, String fallback) {
        return (val != null && !val.isEmpty()) ? val : fallback;
    }
}