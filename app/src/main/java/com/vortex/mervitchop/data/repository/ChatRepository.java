package com.vortex.mervitchop.data.repository;

import android.util.Log;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.vortex.mervitchop.data.models.Chat;
import com.vortex.mervitchop.data.models.ChatMessage;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatRepository {

    private static final String TAG = "ChatRepo";
    private final FirebaseFirestore db = FirebaseHelper.getInstance().getDb();

    public interface OnResult<T> {
        void onSuccess(T data);

        void onError(String error);
    }

    // ── Obtenir ou créer un chat ──────────────────────────────────────
    public void getOrCreateChat(String clientId, String clientName,
                                String clientCity, OnResult<String> cb) {
        if (clientId == null || clientId.isEmpty()) {
            cb.onError("clientId invalide");
            return;
        }

        final String chatId = "chat_" + clientId;
        DocumentReference chatRef =
                db.collection(Constants.COL_CHATS).document(chatId);

        // 1. Vérifier si le chat existe
        chatRef.get()
                .addOnSuccessListener(doc -> {
                    if (doc.exists()) {
                        Log.d(TAG, "Chat existant trouvé : " + chatId);
                        cb.onSuccess(chatId);
                        return;
                    }

                    // 2. Chat inexistant → chercher un admin
                    findAdminForCity(clientCity, adminId -> {
                        // 3. Créer le document chat
                        Map<String, Object> data = new HashMap<>();
                        data.put("clientId", clientId);
                        data.put("clientName", safe(clientName));
                        data.put("clientCity", safe(clientCity));
                        data.put("adminId", safe(adminId));
                        data.put("lastMessage", "");
                        data.put("unreadCount", 0);
                        data.put("lastMessageAt", Timestamp.now());
                        data.put("createdAt", Timestamp.now());

                        // ✅ SetOptions.merge() évite les conflits de permission
                        chatRef.set(data, SetOptions.merge())
                                .addOnSuccessListener(v -> {
                                    Log.d(TAG, "Chat créé : " + chatId);
                                    cb.onSuccess(chatId);
                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Création chat échouée : " + e.getMessage());
                                    cb.onError(e.getMessage());
                                });
                    });
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "get chat échoué : " + e.getMessage());
                    cb.onError(e.getMessage());
                });
    }

    // ── Trouver un admin (par ville ou le premier disponible) ─────────
    private void findAdminForCity(String clientCity,
                                  OnAdminFound callback) {
        db.collection(Constants.COL_USERS)
                .whereEqualTo("role", Constants.ROLE_ADMIN)
                .get()
                .addOnSuccessListener(snap -> {
                    String adminId = "";
                    // Priorité : admin de la même ville
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        String admCity = d.getString("city");
                        if (clientCity != null && !clientCity.isEmpty()
                                && clientCity.equalsIgnoreCase(admCity)) {
                            adminId = d.getId();
                            break;
                        }
                    }
                    // Fallback : premier admin disponible
                    if (adminId.isEmpty() && !snap.isEmpty()) {
                        adminId = snap.getDocuments().get(0).getId();
                    }
                    Log.d(TAG, "Admin trouvé : " + adminId);
                    callback.found(adminId);
                })
                .addOnFailureListener(e -> {
                    Log.w(TAG, "findAdmin échoué : " + e.getMessage());
                    callback.found(""); // continuer sans admin
                });
    }

    @FunctionalInterface
    interface OnAdminFound {
        void found(String adminId);
    }

    // ── Envoyer un message ────────────────────────────────────────────
    public void sendMessage(String chatId, ChatMessage message,
                            OnResult<Void> cb) {
        if (chatId == null || chatId.isEmpty()) {
            cb.onError("chatId vide");
            return;
        }
        if (message == null || message.text == null
                || message.text.trim().isEmpty()) {
            cb.onError("message vide");
            return;
        }

        db.collection(Constants.COL_CHATS)
                .document(chatId)
                .collection(Constants.COL_MESSAGES)
                .add(message)
                .addOnSuccessListener(ref -> {
                    Log.d(TAG, "Message envoyé : " + ref.getId());
                    // Mise à jour du résumé du chat
                    Map<String, Object> upd = new HashMap<>();
                    upd.put("lastMessage", message.text);
                    upd.put("lastMessageAt", Timestamp.now());
                    upd.put("unreadCount", FieldValue.increment(1));
                    db.collection(Constants.COL_CHATS)
                            .document(chatId).update(upd)
                            .addOnFailureListener(e ->
                                    Log.w(TAG, "update lastMessage : " + e));
                    cb.onSuccess(null);
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "sendMessage échoué : " + e.getMessage());
                    cb.onError(e.getMessage());
                });
    }

    // ── Écouter les messages ──────────────────────────────────────────
    public ListenerRegistration listenMessages(String chatId,
                                               OnResult<List<ChatMessage>> cb) {
        if (chatId == null || chatId.isEmpty()) {
            cb.onError("chatId vide");
            return null;
        }
        return db.collection(Constants.COL_CHATS)
                .document(chatId)
                .collection(Constants.COL_MESSAGES)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "listenMessages : " + e.getMessage());
                        cb.onError(e.getMessage());
                        return;
                    }
                    List<ChatMessage> list = new ArrayList<>();
                    if (snap != null)
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            ChatMessage m = doc.toObject(ChatMessage.class);
                            if (m != null) list.add(m);
                        }
                    cb.onSuccess(list);
                });
    }

    // ── Tous les chats (admin) ────────────────────────────────────────
    public ListenerRegistration listenAllChats(OnResult<List<Chat>> cb) {
        return db.collection(Constants.COL_CHATS)
                .orderBy("lastMessageAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (e != null) {
                        Log.e(TAG, "listenAllChats : " + e.getMessage());
                        // Fallback sans tri
                        fetchAllChatsNoSort(cb);
                        return;
                    }
                    List<Chat> list = new ArrayList<>();
                    if (snap != null)
                        for (DocumentSnapshot doc : snap.getDocuments()) {
                            Chat c = doc.toObject(Chat.class);
                            if (c != null) list.add(c);
                        }
                    cb.onSuccess(list);
                });
    }

    private void fetchAllChatsNoSort(OnResult<List<Chat>> cb) {
        db.collection(Constants.COL_CHATS).get()
                .addOnSuccessListener(snap -> {
                    List<Chat> list = new ArrayList<>();
                    for (DocumentSnapshot doc : snap.getDocuments()) {
                        Chat c = doc.toObject(Chat.class);
                        if (c != null) list.add(c);
                    }
                    list.sort((a, b) -> {
                        if (a.lastMessageAt == null) return 1;
                        if (b.lastMessageAt == null) return -1;
                        return b.lastMessageAt.compareTo(a.lastMessageAt);
                    });
                    cb.onSuccess(list);
                })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    // ── Marquer comme lu ─────────────────────────────────────────────
    public void markAsRead(String chatId) {
        if (chatId == null || chatId.isEmpty()) return;
        Map<String, Object> upd = new HashMap<>();
        upd.put("unreadCount", 0);
        db.collection(Constants.COL_CHATS).document(chatId)
                .update(upd)
                .addOnFailureListener(e -> Log.w(TAG, "markAsRead : " + e));
    }

    // ── Helper ────────────────────────────────────────────────────────
    private String safe(String v) {
        return v != null ? v : "";
    }
}