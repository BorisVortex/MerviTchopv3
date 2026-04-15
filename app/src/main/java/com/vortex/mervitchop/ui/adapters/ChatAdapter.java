package com.vortex.mervitchop.ui.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.vortex.mervitchop.R;
import com.vortex.mervitchop.data.models.ChatMessage;
import com.vortex.mervitchop.utils.DateUtils;

import java.util.List;

public class ChatAdapter extends RecyclerView.Adapter<ChatAdapter.ViewHolder> {

    private static final int TYPE_SENT = 0;
    private static final int TYPE_RECEIVED = 1;

    private final List<ChatMessage> messages;
    private final String myUid;

    public ChatAdapter(List<ChatMessage> messages, String myUid) {
        this.messages = messages;
        this.myUid = myUid;
    }

    @Override
    public int getItemViewType(int position) {
        ChatMessage m = messages.get(position);
        return (m.senderId != null && m.senderId.equals(myUid))
                ? TYPE_SENT : TYPE_RECEIVED;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == TYPE_SENT
                ? R.layout.item_message_sent
                : R.layout.item_message_received;
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int pos) {
        ChatMessage m = messages.get(pos);
        h.tvMessage.setText(m.text);
        if (m.createdAt != null)
            h.tvTime.setText(DateUtils.formatTime(m.createdAt.toDate()));

        // Afficher le nom seulement pour les messages reçus
        if (h.tvSenderName != null)
            h.tvSenderName.setText(m.senderName != null ? m.senderName : "");
    }

    @Override
    public int getItemCount() {
        return messages.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime, tvSenderName;

        ViewHolder(View v) {
            super(v);
            tvMessage = v.findViewById(R.id.tvMessage);
            tvTime = v.findViewById(R.id.tvTime);
            tvSenderName = v.findViewById(R.id.tvSenderName);
        }
    }
}