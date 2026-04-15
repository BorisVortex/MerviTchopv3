package com.vortex.mervitchop.data.repository;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.*;
import com.vortex.mervitchop.data.models.CartItem;
import com.vortex.mervitchop.data.models.Order;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.NotificationHelper;

import java.util.*;

public class OrderRepository {

    private final FirebaseFirestore db = FirebaseHelper.getInstance().getDb();

    public interface OnResult<T> {
        void onSuccess(T data);

        void onError(String error);
    }

    // ── Créer une commande complète avec toutes les infos client ──────
    public void createOrder(String uid,
                            String userName,
                            String userEmail,
                            String userPhone,
                            String userCity,
                            List<CartItem> cartItems,
                            double total,
                            String note,
                            String deliveryAddress,
                            OnResult<String> cb) {

        // Construire la liste des items
        List<Map<String, Object>> itemsList = new ArrayList<>();
        int itemCount = 0;
        for (CartItem ci : cartItems) {
            Map<String, Object> m = new HashMap<>();
            m.put("itemId", ci.getMenuItem().id);
            m.put("name", ci.getMenuItem().name);
            m.put("description", ci.getMenuItem().description);
            m.put("price", ci.getMenuItem().price);
            m.put("quantity", ci.getQuantity());
            m.put("subtotal", ci.getSubtotal());
            m.put("imageUrl", ci.getMenuItem().imageUrl != null
                    ? ci.getMenuItem().imageUrl : "");
            m.put("note", ci.getNote());
            itemsList.add(m);
            itemCount += ci.getQuantity();
        }

        Map<String, Object> order = new HashMap<>();
        // Infos commande
        order.put("status", Constants.STATUS_PENDING);
        order.put("totalPrice", total);
        order.put("itemCount", itemCount);
        order.put("items", itemsList);
        order.put("note", note != null ? note : "");
        order.put("deliveryAddress", deliveryAddress != null ? deliveryAddress : "");
        order.put("createdAt", Timestamp.now());
        order.put("updatedAt", Timestamp.now());
        // Infos client complètes
        order.put("userId", uid);
        order.put("userName", userName);
        order.put("userEmail", userEmail);
        order.put("userPhone", userPhone != null ? userPhone : "");
        order.put("userCity", userCity != null ? userCity : "");

        db.collection(Constants.COL_ORDERS).add(order)
                .addOnSuccessListener(ref -> {
                    String orderId = ref.getId();
                    // ✅ Notifier les admins
                    NotificationHelper.notifyAdmins(orderId, userName, userPhone, total);
                    cb.onSuccess(orderId);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Mettre à jour le statut + notifier le client ──────────────────
    public void updateStatus(String orderId, String newStatus,
                             String clientUid, OnResult<Void> cb) {
        Map<String, Object> upd = new HashMap<>();
        upd.put("status", newStatus);
        upd.put("updatedAt", Timestamp.now());

        db.collection(Constants.COL_ORDERS).document(orderId).update(upd)
                .addOnSuccessListener(v -> {
                    if (clientUid != null && !clientUid.isEmpty()) {
                        NotificationHelper.notifyClient(
                                clientUid, orderId, newStatus);
                    }
                    cb.onSuccess(null);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Commandes du client ───────────────────────────────────────────
    public ListenerRegistration listenMyOrders(String uid,
                                               OnResult<List<Order>> cb) {
        return db.collection(Constants.COL_ORDERS)
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        cb.onError(e.getMessage());
                        return;
                    }
                    cb.onSuccess(parseDocs(snap));
                });
    }

    // ── Toutes les commandes admin ────────────────────────────────────
    public ListenerRegistration listenAllOrders(OnResult<List<Order>> cb) {
        return db.collection(Constants.COL_ORDERS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        cb.onError(e.getMessage());
                        return;
                    }
                    cb.onSuccess(parseDocs(snap));
                });
    }

    // ── Par statut ────────────────────────────────────────────────────
    public ListenerRegistration listenByStatus(String status,
                                               OnResult<List<Order>> cb) {
        return db.collection(Constants.COL_ORDERS)
                .whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        cb.onError(e.getMessage());
                        return;
                    }
                    cb.onSuccess(parseDocs(snap));
                });
    }

    // ── Parser ────────────────────────────────────────────────────────
    private List<Order> parseDocs(QuerySnapshot snap) {
        List<Order> list = new ArrayList<>();
        if (snap == null) return list;
        for (DocumentSnapshot doc : snap.getDocuments()) {
            Order o = doc.toObject(Order.class);
            if (o != null) list.add(o);
        }
        return list;
    }
}