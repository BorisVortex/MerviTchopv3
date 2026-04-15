package com.vortex.mervitchop.data.repository;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.*;
import com.vortex.mervitchop.data.models.Category;
import com.vortex.mervitchop.data.models.MenuItem;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.utils.Constants;

import java.util.*;

public class MenuRepository {

    private final FirebaseFirestore db = FirebaseHelper.getInstance().getDb();

    public interface OnResult<T> {
        void onSuccess(T data);

        void onError(String error);
    }

    // ── Catégories en temps réel ──────────────────────────────────────
    public ListenerRegistration listenCategories(OnResult<List<Category>> cb) {
        return db.collection(Constants.COL_CATEGORIES)
                .whereEqualTo("active", true)
                .orderBy("sortOrder")
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        cb.onError(e.getMessage());
                        return;
                    }
                    List<Category> list = new ArrayList<>();
                    if (snap != null)
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            Category c = doc.toObject(Category.class);
                            if (c != null) list.add(c);
                        }
                    cb.onSuccess(list);
                });
    }

    // ── Menu items en temps réel ──────────────────────────────────────
    public ListenerRegistration listenMenuItems(String categoryId,
                                                OnResult<List<MenuItem>> cb) {
        Query q = db.collection(Constants.COL_MENU_ITEMS)
                .orderBy("sortOrder");
        if (categoryId != null && !categoryId.equals("all"))
            q = q.whereEqualTo("categoryId", categoryId);

        return q.addSnapshotListener((snap, e) -> {
            if (e != null) {
                cb.onError(e.getMessage());
                return;
            }
            List<MenuItem> list = new ArrayList<>();
            if (snap != null)
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    MenuItem item = doc.toObject(MenuItem.class);
                    if (item != null) list.add(item);
                }
            cb.onSuccess(list);
        });
    }

    // ── Menu items disponibles (client) ───────────────────────────────
    public ListenerRegistration listenAvailableItems(String categoryId,
                                                     OnResult<List<MenuItem>> cb) {
        Query q = db.collection(Constants.COL_MENU_ITEMS)
                .whereEqualTo("available", true)
                .orderBy("sortOrder");
        if (categoryId != null && !categoryId.equals("all"))
            q = q.whereEqualTo("categoryId", categoryId);

        return q.addSnapshotListener((snap, e) -> {
            if (e != null) {
                cb.onError(e.getMessage());
                return;
            }
            List<MenuItem> list = new ArrayList<>();
            if (snap != null)
                for (DocumentSnapshot doc : snap.getDocuments()) {
                    MenuItem item = doc.toObject(MenuItem.class);
                    if (item != null) list.add(item);
                }
            cb.onSuccess(list);
        });
    }

    // ── Ajouter un plat ───────────────────────────────────────────────
    public void addMenuItem(String name, String description, double price,
                            String categoryId, String imageUrl,
                            OnResult<String> cb) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("description", description);
        data.put("price", price);
        data.put("categoryId", categoryId);
        data.put("imageUrl", imageUrl != null ? imageUrl : "");
        data.put("available", true);
        data.put("rating", 0.0);
        data.put("ratingCount", 0);
        data.put("sortOrder", 0);
        data.put("createdAt", Timestamp.now());

        db.collection(Constants.COL_MENU_ITEMS).add(data)
                .addOnSuccessListener(ref -> cb.onSuccess(ref.getId()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Modifier un plat ──────────────────────────────────────────────
    public void updateMenuItem(String id, String name, String description,
                               double price, String categoryId,
                               String imageUrl, OnResult<Void> cb) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("description", description);
        data.put("price", price);
        data.put("categoryId", categoryId);
        if (imageUrl != null && !imageUrl.isEmpty())
            data.put("imageUrl", imageUrl);
        data.put("updatedAt", Timestamp.now());

        db.collection(Constants.COL_MENU_ITEMS).document(id).update(data)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Changer la disponibilité ──────────────────────────────────────
    public void toggleAvailability(String id, boolean available,
                                   OnResult<Void> cb) {
        db.collection(Constants.COL_MENU_ITEMS).document(id)
                .update("available", available)
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Supprimer un plat ─────────────────────────────────────────────
    public void deleteMenuItem(String id, OnResult<Void> cb) {
        db.collection(Constants.COL_MENU_ITEMS).document(id).delete()
                .addOnSuccessListener(v -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Ajouter une catégorie ─────────────────────────────────────────
    public void addCategory(String name, String icon, OnResult<String> cb) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("icon", icon);
        data.put("sortOrder", 0);
        data.put("active", true);
        data.put("createdAt", Timestamp.now());
        db.collection(Constants.COL_CATEGORIES).add(data)
                .addOnSuccessListener(ref -> cb.onSuccess(ref.getId()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}