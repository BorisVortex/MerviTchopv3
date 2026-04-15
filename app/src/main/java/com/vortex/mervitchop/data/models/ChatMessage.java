package com.vortex.mervitchop.data.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

public class ChatMessage {
    @DocumentId
    public String id;
    public String senderId;
    public String senderName;
    public String senderRole;   // "admin" | "client"
    public String text;
    public boolean read;
    public Timestamp createdAt;

    public ChatMessage() {
    }

    public ChatMessage(String senderId, String senderName,
                       String senderRole, String text) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.senderRole = senderRole;
        this.text = text;
        this.read = false;
        this.createdAt = Timestamp.now();
    }

    public boolean isFromAdmin() {
        return "admin".equals(senderRole);
    }
}