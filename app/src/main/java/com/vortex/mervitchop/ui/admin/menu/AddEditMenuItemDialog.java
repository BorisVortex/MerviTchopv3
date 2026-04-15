package com.vortex.mervitchop.ui.admin.menu;

import android.app.Dialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.*;
import androidx.fragment.app.DialogFragment;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.Category;
import com.vortex.mervitchop.data.models.MenuItem;
import com.vortex.mervitchop.data.repository.MenuRepository;

import java.util.ArrayList;
import java.util.List;

public class AddEditMenuItemDialog extends DialogFragment {

    public interface OnSaved {
        void onSaved();
    }

    private MenuItem editItem;
    private OnSaved savedListener;
    private MenuRepository repo;

    // Données chargées
    private final List<Category> categories = new ArrayList<>();
    private final List<String> categoryNames = new ArrayList<>();
    private int selectedCatPos = 0;

    // Vues conservées
    private Spinner spCategory;
    private ProgressBar progressDialog;
    private AlertDialog alertDialog;

    // ── Factories ────────────────────────────────────────────────────
    public static AddEditMenuItemDialog newInstance() {
        return new AddEditMenuItemDialog();
    }

    public static AddEditMenuItemDialog newInstance(MenuItem item) {
        AddEditMenuItemDialog d = new AddEditMenuItemDialog();
        d.editItem = item;
        return d;
    }

    public void setOnSaved(OnSaved l) {
        this.savedListener = l;
    }

    // ── Création du Dialog ───────────────────────────────────────────
    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        repo = new MenuRepository();

        // Inflater le layout
        View view = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_edit_menu_item, null);

        // Récupérer les vues
        TextInputLayout tilName = view.findViewById(R.id.tilName);
        TextInputEditText etName = view.findViewById(R.id.etName);
        TextInputLayout tilDesc = view.findViewById(R.id.tilDescription);
        TextInputEditText etDesc = view.findViewById(R.id.etDescription);
        TextInputLayout tilPrice = view.findViewById(R.id.tilPrice);
        TextInputEditText etPrice = view.findViewById(R.id.etPrice);
        TextInputLayout tilImg = view.findViewById(R.id.tilImageUrl);
        TextInputEditText etImg = view.findViewById(R.id.etImageUrl);
        spCategory = view.findViewById(R.id.spCategory);
        progressDialog = view.findViewById(R.id.progressDialog);

        // Pré-remplir si modification
        boolean isEdit = editItem != null;
        if (isEdit) {
            etName.setText(editItem.name);
            etDesc.setText(editItem.description != null ? editItem.description : "");
            etPrice.setText(String.valueOf((long) editItem.price));
            etImg.setText(editItem.imageUrl != null ? editItem.imageUrl : "");
        }

        // Initialiser le Spinner avec un message d'attente
        ArrayAdapter<String> waitAdapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_spinner_item,
                new String[]{"Chargement des catégories..."});
        waitAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(waitAdapter);
        spCategory.setEnabled(false);

        // Charger les catégories de façon asynchrone
        loadCategories(isEdit ? editItem.categoryId : null);

        // Construire le dialog
        String title = isEdit ? "✏️ Modifier le plat" : "➕ Ajouter un plat";
        alertDialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(title)
                .setView(view)
                .setNegativeButton("Annuler", null)
                .setPositiveButton(isEdit ? "Modifier" : "Ajouter", null)
                .create();

        // ✅ Gérer le bouton positif manuellement (évite la fermeture auto)
        alertDialog.setOnShowListener(d -> {
            Button btnPos = alertDialog.getButton(Dialog.BUTTON_POSITIVE);
            if (btnPos != null) {
                btnPos.setOnClickListener(v ->
                        saveItem(etName, etDesc, etPrice, etImg, isEdit));
            }
        });

        return alertDialog;
    }

    // ── Chargement des catégories ────────────────────────────────────
    private void loadCategories(String selectedCatId) {
        repo.listenCategories(new MenuRepository.OnResult<List<Category>>() {
            @Override
            public void onSuccess(List<Category> data) {
                // ✅ Vérifier isAdded() avant toute interaction UI
                if (!isAdded() || getContext() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded() || spCategory == null) return;

                    categories.clear();
                    categoryNames.clear();
                    selectedCatPos = 0;

                    for (int i = 0; i < data.size(); i++) {
                        Category c = data.get(i);
                        categories.add(c);
                        String label = (c.icon != null && !c.icon.isEmpty())
                                ? c.icon + " " + c.name : c.name;
                        categoryNames.add(label);
                        if (c.id != null && c.id.equals(selectedCatId))
                            selectedCatPos = i;
                    }

                    if (categoryNames.isEmpty())
                        categoryNames.add("Aucune catégorie");

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            categoryNames);
                    adapter.setDropDownViewResource(
                            android.R.layout.simple_spinner_dropdown_item);
                    spCategory.setAdapter(adapter);
                    spCategory.setSelection(selectedCatPos);
                    spCategory.setEnabled(true);
                });
            }

            @Override
            public void onError(String err) {
                if (!isAdded() || getContext() == null) return;
                requireActivity().runOnUiThread(() -> {
                    if (!isAdded() || spCategory == null) return;
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            requireContext(),
                            android.R.layout.simple_spinner_item,
                            new String[]{"Erreur de chargement"});
                    spCategory.setAdapter(adapter);
                });
            }
        });
    }

    // ── Sauvegarde ───────────────────────────────────────────────────
    private void saveItem(TextInputEditText etName,
                          TextInputEditText etDesc,
                          TextInputEditText etPrice,
                          TextInputEditText etImg,
                          boolean isEdit) {
        // ✅ Vérifier que le Fragment est encore attaché
        if (!isAdded() || getContext() == null) return;

        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String imgUrl = etImg.getText().toString().trim();

        // Validation
        if (name.isEmpty()) {
            etName.setError("Nom requis");
            etName.requestFocus();
            return;
        }
        if (priceStr.isEmpty()) {
            etPrice.setError("Prix requis");
            etPrice.requestFocus();
            return;
        }

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price <= 0) {
                etPrice.setError("Prix invalide");
                return;
            }
        } catch (NumberFormatException e) {
            etPrice.setError("Nombre invalide");
            return;
        }

        // Catégorie sélectionnée
        String catId = "";
        int pos = spCategory.getSelectedItemPosition();
        if (!categories.isEmpty() && pos >= 0 && pos < categories.size()) {
            catId = categories.get(pos).id != null ? categories.get(pos).id : "";
        }

        // Afficher le progress
        if (progressDialog != null) progressDialog.setVisibility(View.VISIBLE);
        Button btnPos = alertDialog.getButton(Dialog.BUTTON_POSITIVE);
        if (btnPos != null) btnPos.setEnabled(false);

        final String finalCatId = catId;

        if (!isEdit) {
            // ── AJOUT ──────────────────────────────────────────────
            repo.addMenuItem(name, desc, price, finalCatId, imgUrl,
                    new MenuRepository.OnResult<String>() {
                        @Override
                        public void onSuccess(String id) {
                            handleSuccess("Plat ajouté ✅");
                        }

                        @Override
                        public void onError(String err) {
                            handleError(err, btnPos);
                        }
                    });
        } else {
            // ── MODIFICATION ────────────────────────────────────────
            repo.updateMenuItem(editItem.id, name, desc, price,
                    finalCatId, imgUrl,
                    new MenuRepository.OnResult<Void>() {
                        @Override
                        public void onSuccess(Void v) {
                            handleSuccess("Plat modifié ✅");
                        }

                        @Override
                        public void onError(String err) {
                            handleError(err, btnPos);
                        }
                    });
        }
    }

    private void handleSuccess(String msg) {
        if (!isAdded() || getActivity() == null) return;
        requireActivity().runOnUiThread(() -> {
            Toast.makeText(getContext(), msg, Toast.LENGTH_SHORT).show();
            if (savedListener != null) savedListener.onSaved();
            if (isAdded()) dismiss();
        });
    }

    private void handleError(String err, Button btnPos) {
        if (!isAdded() || getActivity() == null) return;
        requireActivity().runOnUiThread(() -> {
            if (progressDialog != null) progressDialog.setVisibility(View.GONE);
            if (btnPos != null) btnPos.setEnabled(true);
            Toast.makeText(getContext(),
                    "Erreur : " + err, Toast.LENGTH_SHORT).show();
        });
    }
}