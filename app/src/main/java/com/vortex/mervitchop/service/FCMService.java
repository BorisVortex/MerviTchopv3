package com.vortex.mervitchop.service;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.vortex.mervitchop.R;
import com.vortex.mervitchop.ui.admin.AdminActivity;
import com.vortex.mervitchop.ui.client.MainActivity;
import com.vortex.mervitchop.utils.Constants;

import java.util.HashMap;
import java.util.Map;

public class FCMService extends FirebaseMessagingService {

    private static final String CHANNEL_ORDERS = "orders_channel";
    private static final String CHANNEL_CHAT = "chat_channel";
    private static final String CHANNEL_UPDATES = "updates_channel";

    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        saveToken(token);
    }

    @Override
    public void onMessageReceived(RemoteMessage msg) {
        super.onMessageReceived(msg);

        Map<String, String> data = msg.getData();
        String type = data.getOrDefault("type", "");
        String refId = data.getOrDefault("refId", "");
        String role = data.getOrDefault("role", "client");
        String title = "MerviTchop";
        String body = "";

        if (msg.getNotification() != null) {
            title = safeStr(msg.getNotification().getTitle(), title);
            body = safeStr(msg.getNotification().getBody(), "");
        } else {
            title = data.getOrDefault("title", title);
            body = data.getOrDefault("body", "");
        }

        String channelId = channelFor(type);
        showNotification(title, body, channelId, type, refId, role);
    }

    private void showNotification(String title, String body,
                                  String channelId, String type,
                                  String refId, String role) {
        createChannels();

        Intent intent = "admin".equals(role)
                ? new Intent(this, AdminActivity.class)
                : new Intent(this, MainActivity.class);

        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra(Constants.EXTRA_TYPE, type);
        intent.putExtra(Constants.EXTRA_ORDER_ID, refId);
        intent.putExtra(Constants.EXTRA_CHAT_ID, refId);

        PendingIntent pi = PendingIntent.getActivity(this, notifId(),
                intent, PendingIntent.FLAG_ONE_SHOT
                        | PendingIntent.FLAG_IMMUTABLE);

        Uri sound = RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION);

        int icon = Constants.NOTIF_NEW_MESSAGE.equals(type)
                ? R.drawable.ic_chat_
                : R.drawable.ic_notification;

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, channelId)
                        .setSmallIcon(icon)
                        .setContentTitle(title)
                        .setContentText(body)
                        .setStyle(new NotificationCompat.BigTextStyle()
                                .bigText(body))
                        .setAutoCancel(true)
                        .setSound(sound)
                        .setVibrate(new long[]{0, 250, 100, 250})
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setContentIntent(pi);

        NotificationManager mgr =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (mgr != null) mgr.notify(notifId(), builder.build());
    }

    private void createChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        NotificationManager mgr =
                (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (mgr == null) return;

        Uri sound = RingtoneManager.getDefaultUri(
                RingtoneManager.TYPE_NOTIFICATION);
        AudioAttributes aa = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build();

        // Canal commandes
        NotificationChannel orders = new NotificationChannel(
                CHANNEL_ORDERS, "Commandes",
                NotificationManager.IMPORTANCE_HIGH);
        orders.setSound(sound, aa);
        orders.enableVibration(true);
        mgr.createNotificationChannel(orders);

        // Canal chat
        NotificationChannel chat = new NotificationChannel(
                CHANNEL_CHAT, "Messages",
                NotificationManager.IMPORTANCE_HIGH);
        chat.setSound(sound, aa);
        chat.enableVibration(true);
        mgr.createNotificationChannel(chat);

        // Canal mises à jour
        NotificationChannel updates = new NotificationChannel(
                CHANNEL_UPDATES, "Mises à jour",
                NotificationManager.IMPORTANCE_DEFAULT);
        mgr.createNotificationChannel(updates);
    }

    private String channelFor(String type) {
        if (Constants.NOTIF_NEW_MESSAGE.equals(type)) return CHANNEL_CHAT;
        if (Constants.NOTIF_NEW_ORDER.equals(type)) return CHANNEL_ORDERS;
        return CHANNEL_UPDATES;
    }

    public static void saveToken(String token) {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null || token == null) return;
        Map<String, Object> d = new HashMap<>();
        d.put("token", token);
        d.put("updatedAt", com.google.firebase.Timestamp.now());
        FirebaseFirestore.getInstance()
                .collection(Constants.COL_FCM_TOKENS)
                .document(uid)
                .set(d);
    }

    private int notifId() {
        return (int) (System.currentTimeMillis() % Integer.MAX_VALUE);
    }

    private String safeStr(String val, String fallback) {
        return (val != null && !val.isEmpty()) ? val : fallback;
    }
}