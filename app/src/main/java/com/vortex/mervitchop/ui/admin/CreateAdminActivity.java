package com.vortex.mervitchop.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.repository.AuthRepository;

/**
 * ⚠️ UTILITAIRE ONE-SHOT — À utiliser UNE SEULE FOIS pour créer l'admin.
 * <p>
 * Comment l'utiliser :
 * 1. Ajouter dans AndroidManifest.xml :
 * <activity android:name=".ui.admin.CreateAdminActivity" android:exported="true"/>
 * <p>
 * 2. Démarrer cette Activity depuis un Intent ou en la définissant
 * temporairement comme LAUNCHER.
 * <p>
 * 3. Remplir les champs et appuyer sur "Créer l'admin".
 * <p>
 * 4. ✅ Une fois l'admin créé, SUPPRIMER cette Activity du projet
 * et retirer son entrée dans le Manifest.
 * <p>
 * Alternative : Aller dans Firebase Console
 * → Authentication → Ajouter un utilisateur
 * → Firestore → Collection "users" → Créer le document avec role = "admin"
 */
public class CreateAdminActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Layout inline simple
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(48, 48, 48, 48);

        TextView title = new TextView(this);
        title.setText("⚙️ Créer un Administrateur");
        title.setTextSize(20);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(0, 0, 0, 32);
        layout.addView(title);

        EditText etName = makeInput("Nom complet", layout);
        EditText etEmail = makeInput("Email", layout);
        EditText etPass = makeInput("Mot de passe (min 6 car.)", layout);
        EditText etCity = makeInput("Ville", layout);

        ProgressBar pb = new ProgressBar(this);
        pb.setVisibility(View.GONE);
        layout.addView(pb);

        Button btn = new Button(this);
        btn.setText("CRÉER L'ADMINISTRATEUR");
        btn.setBackgroundColor(android.graphics.Color.parseColor("#C0392B"));
        btn.setTextColor(android.graphics.Color.WHITE);
        android.widget.LinearLayout.LayoutParams btnParams =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        btnParams.topMargin = 24;
        btn.setLayoutParams(btnParams);
        layout.addView(btn);

        TextView info = new TextView(this);
        info.setText("⚠️ Supprimez cette Activity après usage !");
        info.setTextColor(android.graphics.Color.parseColor("#E74C3C"));
        info.setPadding(0, 24, 0, 0);
        layout.addView(info);

        setContentView(layout);

        btn.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString().trim();
            String city = etCity.getText().toString().trim();

            if (name.isEmpty() || email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Remplissez tous les champs",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            btn.setEnabled(false);
            pb.setVisibility(View.VISIBLE);

            new AuthRepository(this).createAdmin(email, pass, name, city,
                    new AuthRepository.AuthListener() {
                        @Override
                        public void onSuccess(String role) {
                            runOnUiThread(() -> {
                                pb.setVisibility(View.GONE);
                                Toast.makeText(CreateAdminActivity.this,
                                        "✅ Admin créé ! Email : " + email,
                                        Toast.LENGTH_LONG).show();
                                info.setText("✅ Admin créé avec succès !\n"
                                        + "Email : " + email + "\n"
                                        + "Vous pouvez maintenant supprimer "
                                        + "cette Activity.");
                                info.setTextColor(android.graphics.Color
                                        .parseColor("#27AE60"));
                                btn.setEnabled(true);
                            });
                        }

                        @Override
                        public void onError(String msg) {
                            runOnUiThread(() -> {
                                pb.setVisibility(View.GONE);
                                btn.setEnabled(true);
                                Toast.makeText(CreateAdminActivity.this,
                                        "Erreur : " + msg,
                                        Toast.LENGTH_LONG).show();
                            });
                        }
                    });
        });
    }

    private EditText makeInput(String hint,
                               android.widget.LinearLayout parent) {
        EditText et = new EditText(this);
        et.setHint(hint);
        android.widget.LinearLayout.LayoutParams p =
                new android.widget.LinearLayout.LayoutParams(
                        android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
                        android.widget.LinearLayout.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = 16;
        et.setLayoutParams(p);
        parent.addView(et);
        return et;
    }
}