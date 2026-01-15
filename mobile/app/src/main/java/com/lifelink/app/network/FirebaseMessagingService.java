package com.lifelink.app.network;

import android.app.NotificationManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;
import android.app.NotificationChannel;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

import com.lifelink.app.data.repository.UserRepository;
import com.lifelink.app.session.SessionManager;


public class FirebaseMessagingService extends com.google.firebase.messaging.FirebaseMessagingService {

    private static final String TAG = "FirebaseMessagingService";
    private static final String PREF_FCM = "fcm_preferences";
    private static final String KEY_PENDING_TOKEN = "pending_fcm_token";

    @Override
    public void onNewToken(@NonNull String token) {
        super.onNewToken(token);
        Log.d(TAG, "New token generated: " + token);

        SessionManager sessionManager = new SessionManager(this);

        if (sessionManager.isLoggedIn()) {
            UserRepository userRepository = new UserRepository(sessionManager);
            userRepository.updateFcmToken(token);
        } else {
            // Store token locally for later sync after login
            savePendingToken(token);
            Log.d(TAG, "User not logged in. Token saved for later sync.");
        }
    }

    @Override
    public void onMessageReceived(@NonNull com.google.firebase.messaging.RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        if (remoteMessage.getNotification() != null) {
            Log.d(TAG, "Notification received: " + remoteMessage.getNotification().getBody());
            showNotification(
                    remoteMessage.getNotification().getTitle(),
                    remoteMessage.getNotification().getBody());
        }
    }

    private void showNotification(String title, String messageBody) {
        NotificationManager manager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = "lifelink_notifications";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    channelId,
                    "LifeLink Notifications",
                    NotificationManager.IMPORTANCE_HIGH);
            manager.createNotificationChannel(channel);
        }

        // Use unique ID based on timestamp to allow multiple notifications
        int notificationId = (int) System.currentTimeMillis();

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, channelId)
                .setSmallIcon(com.lifelink.app.R.drawable.ic_water_drop)
                .setContentTitle(title)
                .setContentText(messageBody)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        manager.notify(notificationId, builder.build());
        Log.d(TAG, "Notification displayed with ID: " + notificationId);
    }

    private void savePendingToken(String token) {
        SharedPreferences prefs = getSharedPreferences(PREF_FCM, MODE_PRIVATE);
        prefs.edit().putString(KEY_PENDING_TOKEN, token).apply();
    }

    public static String getPendingToken(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_FCM, MODE_PRIVATE);
        return prefs.getString(KEY_PENDING_TOKEN, null);
    }

    public static void clearPendingToken(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_FCM, MODE_PRIVATE);
        prefs.edit().remove(KEY_PENDING_TOKEN).apply();
    }
}