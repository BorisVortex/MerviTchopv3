package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.Chat;
import com.vortex.mervitchop.utils.DateUtils;

import java.util.List;

public class ChatListAdapter extends RecyclerView.Adapter<ChatListAdapter.ViewHolder> {

    public interface OnChatClick {
        void onClick(Chat chat);
    }

    private final List<Chat> chats;
    private final Context context;
    private final OnChatClick listener;

    public ChatListAdapter(List<Chat> chats, Context ctx, OnChatClick l) {
        this.chats = chats;
        this.context = ctx;
        this.listener = l;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new ViewHolder(LayoutInflater.from(context)
                .inflate(R.layout.item_chat_list, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        Chat chat = chats.get(pos);

        // Avatar initiale
        String name = chat.clientName != null ? chat.clientName : "Client";
        h.tvAvatar.setText(name.isEmpty() ? "C" :
                String.valueOf(name.charAt(0)).toUpperCase());
        h.tvName.setText(name);
        h.tvCity.setText(chat.clientCity != null ? "📍 " + chat.clientCity : "");
        h.tvLastMsg.setText(chat.lastMessage != null ? chat.lastMessage : "...");

        if (chat.lastMessageAt != null)
            h.tvTime.setText(DateUtils.formatTime(chat.lastMessageAt.toDate()));

        // Badge non lus
        if (chat.unreadCount > 0) {
            h.tvUnread.setVisibility(View.VISIBLE);
            h.tvUnread.setText(String.valueOf(chat.unreadCount));
        } else {
            h.tvUnread.setVisibility(View.GONE);
        }

        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(chat);
        });
    }

    @Override
    public int getItemCount() {
        return chats.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvName, tvCity, tvLastMsg, tvTime, tvUnread;

        ViewHolder(View v) {
            super(v);
            tvAvatar = v.findViewById(R.id.tvAvatar);
            tvName = v.findViewById(R.id.tvName);
            tvCity = v.findViewById(R.id.tvCity);
            tvLastMsg = v.findViewById(R.id.tvLastMsg);
            tvTime = v.findViewById(R.id.tvTime);
            tvUnread = v.findViewById(R.id.tvUnread);
        }
    }
}
