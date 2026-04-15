package com.vortex.mervitchop.ui.admin.chat;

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
import com.vortex.mervitchop.ui.admin.AdminActivity;
import com.vortex.mervitchop.ui.admin.dashboard.DashboardFragment;
import com.vortex.mervitchop.utils.Constants;
import com.vortex.mervitchop.utils.NotificationHelper;

import java.util.*;

public class AdminChatFragment extends Fragment {

    private static final String ARG_CHAT_ID = "chatId";
    private static final String ARG_CLIENT_ID = "clientId";
    private static final String ARG_CLIENT_NAME = "clientName";

    private FragmentChatBinding b;
    private ChatAdapter adapter;
    private final List<ChatMessage> messages = new ArrayList<>();
    private ChatRepository repo;
    private ListenerRegistration reg;

    private String chatId, clientId, clientName;
    private String myUid, myName;
    private boolean sendEnabled = false;

    public static AdminChatFragment newInstance(String chatId,
                                                String clientId,
                                                String clientName) {
        AdminChatFragment f = new AdminChatFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CHAT_ID, chatId);
        args.putString(ARG_CLIENT_ID, clientId);
        args.putString(ARG_CLIENT_NAME, clientName);
        f.setArguments(args);
        return f;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentChatBinding.inflate(inf, c, false);
        repo = new ChatRepository();

        if (getArguments() != null) {
            chatId = getArguments().getString(ARG_CHAT_ID, "");
            clientId = getArguments().getString(ARG_CLIENT_ID, "");
            clientName = getArguments().getString(ARG_CLIENT_NAME, "Client");
        }

        myUid = FirebaseHelper.getInstance().getCurrentUid();
        myName = SessionManager.getInstance(requireContext()).getName();

        setupHeader();
        setupRecycler();
        setupSend();

        if (!chatId.isEmpty()) {
            sendEnabled = true;
            listenMessages();
        } else {
            b.tvEmpty.setText("⚠️ Chat introuvable");
            b.tvEmpty.setVisibility(View.VISIBLE);
        }

        return b.getRoot();
    }

    private void setupHeader() {
        b.tvChatTitle.setText(clientName);
        b.tvChatSubtitle.setText("Conversation en cours");

        // Avatar initiale client
        b.tvChatAvatar.setText(
                (clientName != null && !clientName.isEmpty())
                        ? String.valueOf(clientName.charAt(0)).toUpperCase() : "C");

        // ✅ Bouton retour vers la liste des chats
        b.btnBack.setVisibility(View.VISIBLE);
        b.btnBack.setOnClickListener(v -> {
            if (getActivity() instanceof AdminActivity) {
                ((AdminActivity) getActivity())
                        .loadFragment(new AdminChatListFragment());
            }
        });
    }

    private void setupRecycler() {
        LinearLayoutManager llm = new LinearLayoutManager(getContext());
        llm.setStackFromEnd(true);
        b.rvMessages.setLayoutManager(llm);
        adapter = new ChatAdapter(messages, myUid);
        b.rvMessages.setAdapter(adapter);
    }

    private void listenMessages() {
        if (chatId == null || chatId.isEmpty()) return;

        reg = repo.listenMessages(chatId,
                new ChatRepository.OnResult<List<ChatMessage>>() {
                    @Override
                    public void onSuccess(List<ChatMessage> data) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() -> {
                            messages.clear();
                            messages.addAll(data);
                            adapter.notifyDataSetChanged();
                            b.tvEmpty.setVisibility(
                                    messages.isEmpty() ? View.VISIBLE : View.GONE);
                            if (!messages.isEmpty())
                                b.rvMessages.scrollToPosition(
                                        messages.size() - 1);
                        });
                    }

                    @Override
                    public void onError(String err) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() ->
                                b.tvEmpty.setText("Erreur : " + err));
                    }
                });
        repo.markAsRead(chatId);
    }

    private void setupSend() {
        b.btnSend.setOnClickListener(v -> sendMessage());
        b.etMessage.setOnEditorActionListener((v, actionId, ev) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND) {
                sendMessage();
                return true;
            }
            return false;
        });
    }

    private void sendMessage() {
        if (!sendEnabled || chatId == null || chatId.isEmpty()) return;
        String text = b.etMessage.getText().toString().trim();
        if (text.isEmpty()) return;

        b.etMessage.setText("");
        b.btnSend.setEnabled(false);

        ChatMessage msg = new ChatMessage(
                myUid, myName, Constants.ROLE_ADMIN, text);

        repo.sendMessage(chatId, msg, new ChatRepository.OnResult<Void>() {
            @Override
            public void onSuccess(Void v) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() ->
                        b.btnSend.setEnabled(true));
                // Notifier le client
                if (clientId != null && !clientId.isEmpty()) {
                    NotificationHelper.notifyChatMessage(
                            clientId,
                            myName.isEmpty() ? "Admin" : myName,
                            text, chatId);
                }
            }

            @Override
            public void onError(String err) {
                if (!isAdded()) return;
                requireActivity().runOnUiThread(() -> {
                    b.btnSend.setEnabled(true);
                    Toast.makeText(getContext(),
                            "Erreur envoi", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reg != null) {
            reg.remove();
            reg = null;
        }
        b = null;
    }
}