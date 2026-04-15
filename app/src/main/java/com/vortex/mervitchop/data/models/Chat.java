package com.vortex.mervitchop.data.models;

import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentId;

public class Chat {
    @DocumentId public String    id;
    public String    clientId;
    public String    clientName;
    public String    clientCity;
    public String    adminId;
    public String    lastMessage;
    public int       unreadCount;
    public Timestamp lastMessageAt;
    public Timestamp createdAt;

    public Chat() {}
}