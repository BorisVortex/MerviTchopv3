package com.vortex.mervitchop.ui.client.chat;

import android.os.Bundle;
import android.view.*;
import android.view.inputmethod.EditorInfo;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.data.local.SessionManager;
import com.vortex.mervitchop.data.models.ChatMessage;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.ChatRepository;
import com.vortex.mervitchop.databinding.FragmentChatBinding;
import com.vortex.mervitchop.ui.adapters.ChatAdapter;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.NotificationHelper;

import java.util.*;

public class ChatFragment extends Fragment {

    private FragmentChatBinding b;
    private ChatAdapter adapter;
    private final List<ChatMessage> messages = new ArrayList<>();
    private ChatRepository repo;
    private ListenerRegistration msgReg;

    // État
    private String chatId = null;
    private String myUid = null;
    private String myName = "";
    private String adminId = "";
    private boolean chatReady = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentChatBinding.inflate(inf, c, false);
        repo = new ChatRepository();

        myUid = FirebaseHelper.getInstance().getCurrentUid();
        SessionManager sm = SessionManager.getInstance(requireContext());
        myName = sm.getName();
        String city = sm.getCity();

        setupRecycler();
        setupHeader(myName, city);
        setupSend(); // ✅ Désactivé jusqu'à ce que le chat soit prêt
        initChat(myName, city);

        return b.getRoot();
    }

    // ── Recycler ─────────────────────────────────────────────────────
    private void setupRecycler() {
        LinearLayoutManager llm = new LinearLayoutManager(getContext());
        llm.setStackFromEnd(true);
        b.rvMessages.setLayoutManager(llm);
        adapter = new ChatAdapter(messages, myUid);
        b.rvMessages.setAdapter(adapter);
    }

    // ── Header ───────────────────────────────────────────────────────
    private void setupHeader(String name, String city) {
        b.tvChatTitle.setText("Support MerviTchop");
        b.tvChatSubtitle.setText(
                (city != null && !city.isEmpty()) ? "Admin de " + city : "Service client");
        b.btnBack.setVisibility(View.GONE);

        // Avatar initiale
        if (name != null && !name.isEmpty())
            b.tvChatAvatar.setText(String.valueOf(name.charAt(0)).toUpperCase());
        else
            b.tvChatAvatar.setText("M");
    }

    // ── Initialiser ou retrouver le chat ─────────────────────────────
    private void initChat(String name, String city) {
        if (myUid == null) {
            showError("Utilisateur non connecté");
            return;
        }

        // Désactiver la saisie pendant le chargement
        setSendEnabled(false);
        b.tvEmpty.setVisibility(View.VISIBLE);
        b.tvEmpty.setText("Connexion au support...");

        repo.getOrCreateChat(myUid, name, city,
                new ChatRepository.OnResult<String>() {
                    @Override
                    public void onSuccess(String id) {
                        if (!isAdded() || b == null) return;
                        chatId = id;
                        chatReady = true;

                        // Récupérer l'adminId depuis Firestore
                        FirebaseHelper.getInstance().getDb()
                                .collection(Constants.COL_CHATS)
                                .document(chatId)
                                .get()
                                .addOnSuccessListener(doc -> {
                                    if (doc.exists()) {
                                        String aid = doc.getString("adminId");
                                        adminId = (aid != null) ? aid : "";
                                    }
                                    requireActivity().runOnUiThread(() -> {
                                        setSendEnabled(true);
                                        listenMessages();
                                    });
                                })
                                .addOnFailureListener(e -> {
                                    // Continuer sans adminId
                                    if (!isAdded()) return;
                                    requireActivity().runOnUiThread(() -> {
                                        setSendEnabled(true);
                                        listenMessages();
                                    });
                                });
                    }

                    @Override
                    public void onError(String err) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() ->
                                showError("Impossible d'ouvrir le chat : " + err));
                    }
                });
    }

    // ── Écouter les messages ──────────────────────────────────────────
    private void listenMessages() {
        if (chatId == null || !isAdded()) return;

        msgReg = repo.listenMessages(chatId,
                new ChatRepository.OnResult<List<ChatMessage>>() {
                    @Override
                    public void onSuccess(List<ChatMessage> data) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() -> {
                            messages.clear();
                            messages.addAll(data);
                            adapter.notifyDataSetChanged();
                            boolean empty = messages.isEmpty();
                            b.tvEmpty.setVisibility(
                                    empty ? View.VISIBLE : View.GONE);
                            if (!empty)
                                b.tvEmpty.setText("");
                            if (!empty)
                                b.rvMessages.scrollToPosition(
                                        messages.size() - 1);
                        });
                    }

                    @Override
                    public void onError(String err) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() ->
                                showError("Erreur chargement : " + err));
                    }
                });
        repo.markAsRead(chatId);
    }

    // ── Configurer l'envoi ────────────────────────────────────────────
    private void setupSend() {
        b.btnSend.setOnClickListener(v -> sendMessage());
        b.etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    // ── Envoyer un message ────────────────────────────────────────────
    private void sendMessage() {
        if (!chatReady || chatId == null) {
            Toast.makeText(getContext(),
                    "Chat en cours de chargement...", Toast.LENGTH_SHORT).show();
            return;
        }

        String text = b.etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        b.etMessage.setText("");
        setSendEnabled(false);

        ChatMessage msg = new ChatMessage(
                myUid, myName, Constants.ROLE_CLIENT, text);

        repo.sendMessage(chatId, msg, new ChatRepository.OnResult<Void>() {
            @Override
            public void onSuccess(Void v) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> setSendEnabled(true));
                // Notifier l'admin
                if (!adminId.isEmpty()) {
                    NotificationHelper.notifyChatMessage(
                            adminId, myName, text, chatId);
                }
            }

            @Override
            public void onError(String err) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    setSendEnabled(true);
                    Toast.makeText(getContext(),
                            "Erreur envoi", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void setSendEnabled(boolean enabled) {
        if (b == null) return;
        b.btnSend.setEnabled(enabled);
        b.etMessage.setEnabled(enabled);
    }

    private void showError(String msg) {
        if (b == null) return;
        b.tvEmpty.setVisibility(View.VISIBLE);
        b.tvEmpty.setText("⚠️ " + msg);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (msgReg != null) {
            msgReg.remove();
            msgReg = null;
        }
        b = null;
    }
}