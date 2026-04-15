package com.vortex.mervitchop.ui.admin.menu;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.models.MenuItem;
import com.vortex.mervitchop.data.repository.MenuRepository;
import com.vortex.mervitchop.databinding.FragmentAdminMenuBinding;
import com.vortex.mervitchop.ui.adapters.AdminMenuAdapter;

import java.util.*;

public class AdminMenuFragment extends Fragment
        implements AdminMenuAdapter.OnMenuAction {

    private FragmentAdminMenuBinding b;
    private AdminMenuAdapter adapter;
    private final List<MenuItem> items = new ArrayList<>();
    private ListenerRegistration reg;
    private MenuRepository repo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentAdminMenuBinding.inflate(inf, container, false);
        repo = new MenuRepository();

        setupRecycler();
        setupFab();       // ✅ Appel explicite après inflate
        loadItems();

        return b.getRoot();
    }

    // ── RecyclerView ──────────────────────────────────────────────────
    private void setupRecycler() {
        b.rvAdminMenu.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new AdminMenuAdapter(items, getContext(), repo, this);
        b.rvAdminMenu.setAdapter(adapter);
    }

    // ── FAB — Ajouter un plat ─────────────────────────────────────────
    private void setupFab() {
        // ✅ Vérifier que le FAB n'est pas null avant de cliquer
        if (b.fabAddItem == null) {
            Toast.makeText(getContext(),
                    "FAB introuvable dans le layout", Toast.LENGTH_LONG).show();
            return;
        }

        b.fabAddItem.setOnClickListener(v -> {
            // ✅ Utiliser getChildFragmentManager() du Fragment (pas getSupportFragmentManager)
            AddEditMenuItemDialog dialog = AddEditMenuItemDialog.newInstance();
            dialog.setOnSaved(() ->
                    Toast.makeText(getContext(),
                            "Plat ajouté avec succès ✅",
                            Toast.LENGTH_SHORT).show());
            dialog.show(getChildFragmentManager(), "dialog_add_item");
        });
    }

    // ── Charger les plats ─────────────────────────────────────────────
    private void loadItems() {
        showShimmer(true);
        reg = repo.listenMenuItems(null,
                new MenuRepository.OnResult<List<MenuItem>>() {
                    @Override
                    public void onSuccess(List<MenuItem> data) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() -> {
                            showShimmer(false);
                            items.clear();
                            items.addAll(data);
                            adapter.notifyDataSetChanged();
                            boolean empty = data.isEmpty();
                            b.tvEmpty.setVisibility(
                                    empty ? View.VISIBLE : View.GONE);
                            b.rvAdminMenu.setVisibility(
                                    empty ? View.GONE : View.VISIBLE);
                            b.tvItemCount.setText(data.size() + " plat(s)");
                        });
                    }

                    @Override
                    public void onError(String err) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() -> {
                            showShimmer(false);
                            Toast.makeText(getContext(),
                                    "Erreur : " + err,
                                    Toast.LENGTH_SHORT).show();
                        });
                    }
                });
    }

    // ── Callback édition ─────────────────────────────────────────────
    @Override
    public void onEdit(MenuItem item) {
        AddEditMenuItemDialog dialog = AddEditMenuItemDialog.newInstance(item);
        dialog.setOnSaved(() ->
                Toast.makeText(getContext(),
                        "Plat modifié ✅", Toast.LENGTH_SHORT).show());
        dialog.show(getChildFragmentManager(), "dialog_edit_item");
    }

    // ── Callback suppression ─────────────────────────────────────────
    @Override
    public void onDelete(MenuItem item) {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(
                requireContext())
                .setTitle("Supprimer « " + item.name + " » ?")
                .setMessage("Cette action est irréversible.")
                .setNegativeButton("Annuler", null)
                .setPositiveButton("Supprimer", (d, w) ->
                        repo.deleteMenuItem(item.id,
                                new MenuRepository.OnResult<Void>() {
                                    @Override
                                    public void onSuccess(Void v) {
                                        if (!isAdded()) return;
                                        requireActivity().runOnUiThread(() ->
                                                Toast.makeText(getContext(),
                                                        "Plat supprimé",
                                                        Toast.LENGTH_SHORT).show());
                                    }

                                    @Override
                                    public void onError(String err) {
                                        if (!isAdded()) return;
                                        requireActivity().runOnUiThread(() ->
                                                Toast.makeText(getContext(),
                                                        "Erreur : " + err,
                                                        Toast.LENGTH_SHORT).show());
                                    }
                                }))
                .show();
    }

    private void showShimmer(boolean show) {
        if (b == null) return;
        b.shimmerMenu.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) b.shimmerMenu.startShimmer();
        else b.shimmerMenu.stopShimmer();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) reg.remove();
        b = null;
    }
}