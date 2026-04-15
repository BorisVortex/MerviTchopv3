package com.vortex.mervitchop.utils;

public final class Constants {

    private Constants() {
    }

    // ── Firestore Collections ─────────────────────────────────────────
    public static final String COL_USERS = "users";
    public static final String COL_CATEGORIES = "categories";
    public static final String COL_MENU_ITEMS = "menuItems";
    public static final String COL_ORDERS = "orders";
    public static final String COL_FCM_TOKENS = "fcm_tokens";
    public static final String COL_CHATS = "chats";
    public static final String COL_MESSAGES = "messages";

    // ── Order Statuses ────────────────────────────────────────────────
    public static final String STATUS_PENDING = "pending";
    public static final String STATUS_CONFIRMED = "confirmed";
    public static final String STATUS_PREPARING = "preparing";
    public static final String STATUS_READY = "ready";
    public static final String STATUS_DELIVERED = "delivered";
    public static final String STATUS_CANCELLED = "cancelled";

    // ── Roles ─────────────────────────────────────────────────────────
    public static final String ROLE_ADMIN = "admin";
    public static final String ROLE_CLIENT = "client";

    // ── SharedPrefs ───────────────────────────────────────────────────
    public static final String PREF_NAME = "mervitchop_prefs";
    public static final String KEY_ROLE = "user_role";
    public static final String KEY_NAME = "user_name";
    public static final String KEY_PHONE = "user_phone";
    public static final String KEY_CITY = "user_city";

    // ── Notification Types ────────────────────────────────────────────
    public static final String NOTIF_NEW_ORDER = "new_order";
    public static final String NOTIF_STATUS_UPDATE = "status_update";
    public static final String NOTIF_NEW_MESSAGE = "new_message";

    // ── Intent Extras ─────────────────────────────────────────────────
    public static final String EXTRA_ORDER_ID = "orderId";
    public static final String EXTRA_CHAT_ID = "chatId";
    public static final String EXTRA_CLIENT_ID = "clientId";
    public static final String EXTRA_TYPE = "type";
}