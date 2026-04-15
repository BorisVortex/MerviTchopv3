package com.vortex.mervitchop.ui.admin.chat;

import android.os.Bundle;
import android.view.*;
import android.widget.Toast;

import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.Chat;
import com.vortex.mervitchop.data.remote.FirebaseHelper;
import com.vortex.mervitchop.data.repository.ChatRepository;
import com.vortex.mervitchop.databinding.FragmentAdminChatListBinding;
import com.vortex.mervitchop.ui.adapters.ChatListAdapter;
import com.vortex.mervitchop.ui.admin.AdminActivity;

import java.util.*;

public class AdminChatListFragment extends Fragment {

    private FragmentAdminChatListBinding b;
    private ChatListAdapter adapter;
    private final List<Chat> chats = new ArrayList<>();
    private ListenerRegistration reg;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf,
                             @Nullable ViewGroup c, @Nullable Bundle s) {
        b = FragmentAdminChatListBinding.inflate(inf, c, false);

        b.rvChats.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChatListAdapter(chats, getContext(), this::openChat);
        b.rvChats.setAdapter(adapter);

        loadChats();
        return b.getRoot();
    }

    private void loadChats() {
        String adminId = FirebaseHelper.getInstance().getCurrentUid();
        if (adminId == null) return;

        // ✅ Utiliser listenAllChats car l'admin peut ne pas avoir d'adminId
        // dans les chats créés avant son association
        reg = new ChatRepository().listenAllChats(
                new ChatRepository.OnResult<List<Chat>>() {
                    @Override
                    public void onSuccess(List<Chat> data) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() -> {
                            chats.clear();
                            chats.addAll(data);
                            adapter.notifyDataSetChanged();
                            b.tvEmpty.setVisibility(
                                    data.isEmpty() ? View.VISIBLE : View.GONE);
                            b.rvChats.setVisibility(
                                    data.isEmpty() ? View.GONE : View.VISIBLE);
                        });
                    }

                    @Override
                    public void onError(String err) {
                        if (!isAdded() || b == null) return;
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(getContext(),
                                        "Erreur chat : " + err,
                                        Toast.LENGTH_SHORT).show());
                    }
                });
    }

    private void openChat(Chat chat) {
        if (getActivity() == null) return;
        AdminChatFragment frag = AdminChatFragment.newInstance(
                chat.id,
                chat.clientId != null ? chat.clientId : "",
                chat.clientName != null ? chat.clientName : "Client");

        // ✅ Utiliser AdminActivity.loadFragment pour rester dans le même container
        if (getActivity() instanceof AdminActivity) {
            ((AdminActivity) getActivity()).loadFragment(frag);
        }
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
