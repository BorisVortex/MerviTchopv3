package com.vortex.mervitchop.utils;

import android.util.Log;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.functions.FirebaseFunctions;

import java.util.HashMap;
import java.util.Map;

/**
 * NotificationHelper v2
 * ─────────────────────
 * Gère les notifications bidirectionnelles :
 * Client → Admin  : nouvelle commande
 * Admin  → Client : changement de statut, message chat
 * Admin  → Client : message chat
 * Client → Admin  : message chat
 */
public class NotificationHelper {

    private static final String TAG = "NotifHelper";

    // ── Client → Admin : nouvelle commande ───────────────────────────
    public static void notifyAdmins(String orderId, String clientName,
                                    String clientPhone, double total) {
        String title = "🛍️ Nouvelle commande !";
        String body = clientName
                + (clientPhone != null && !clientPhone.isEmpty()
                ? " (" + clientPhone + ")" : "")
                + " — " + String.format("%,.0f FCFA", total);

        FirebaseFirestore.getInstance()
                .collection(Constants.COL_USERS)
                .whereEqualTo("role", Constants.ROLE_ADMIN)
                .get()
                .addOnSuccessListener(snap -> {
                    for (com.google.firebase.firestore.DocumentSnapshot doc
                            : snap.getDocuments()) {
                        sendToUser(doc.getId(), title, body,
                                Constants.NOTIF_NEW_ORDER, orderId, "admin");
                    }
                })
                .addOnFailureListener(e ->
                        Log.e(TAG, "notifyAdmins error: " + e.getMessage()));
    }

    // ── Admin → Client : changement de statut ─────────────────────────
    public static void notifyClient(String clientUid, String orderId,
                                    String newStatus) {
        String emoji = emojiForStatus(newStatus);
        String label = labelForStatus(newStatus);
        String title = "📦 Commande mise à jour";
        String body = emoji + " Votre commande est maintenant : " + label;
        sendToUser(clientUid, title, body,
                Constants.NOTIF_STATUS_UPDATE, orderId, "client");
    }

    // ── Notification de message chat ──────────────────────────────────
    public static void notifyChatMessage(String recipientUid,
                                         String senderName,
                                         String messageText,
                                         String chatId) {
        String title = "💬 " + senderName;
        String body = messageText.length() > 60
                ? messageText.substring(0, 57) + "..."
                : messageText;
        sendToUser(recipientUid, title, body,
                Constants.NOTIF_NEW_MESSAGE, chatId, null);
    }

    // ── Envoi générique via token FCM ─────────────────────────────────
    private static void sendToUser(String uid, String title, String body,
                                   String type, String refId, String role) {
        FirebaseFirestore.getInstance()
                .collection(Constants.COL_FCM_TOKENS)
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) return;
                    String token = doc.getString("token");
                    if (token == null || token.isEmpty()) return;
                    sendFCM(token, title, body, type, refId, role);
                })
                .addOnFailureListener(e ->
                        Log.e(TAG, "Token fetch error: " + e.getMessage()));
    }

    // ── Appel Cloud Function ──────────────────────────────────────────
    private static void sendFCM(String token, String title, String body,
                                String type, String refId, String role) {
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("title", title);
        data.put("body", body);
        data.put("type", type != null ? type : "");
        data.put("refId", refId != null ? refId : "");
        data.put("role", role != null ? role : "");

        FirebaseFunctions.getInstance()
                .getHttpsCallable("sendNotification")
                .call(data)
                .addOnSuccessListener(r -> Log.d(TAG, "Notification envoyée ✅"))
                .addOnFailureListener(e -> Log.e(TAG, "FCM error: " + e.getMessage()));
    }

    // ── Helpers statut ────────────────────────────────────────────────
    private static String emojiForStatus(String s) {
        if (s == null) return "❓";
        switch (s) {
            case "confirmed":
                return "✅";
            case "preparing":
                return "👨‍🍳";
            case "ready":
                return "🔔";
            case "delivered":
                return "🎉";
            case "cancelled":
                return "❌";
            default:
                return "⏳";
        }
    }

    private static String labelForStatus(String s) {
        if (s == null) return "Inconnu";
        switch (s) {
            case "pending":
                return "En attente";
            case "confirmed":
                return "Confirmée";
            case "preparing":
                return "En préparation";
            case "ready":
                return "Prête à récupérer";
            case "delivered":
                return "Livrée";
            case "cancelled":
                return "Annulée";
            default:
                return s;
        }
    }
}