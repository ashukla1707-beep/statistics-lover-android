package com.statisticslover.app;

import android.Manifest;
import android.app.Activity;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.messaging.FirebaseMessaging;

import java.util.UUID;

final class MobilePushManager {
    static final String CHANNEL_ID = "statistics_lover_important";
    static final String EXTRA_ACTION_URL = "statisticslover_push_action_url";
    private static final String PREFS = "statistics_lover_mobile_push";
    private static final String TOKEN_KEY = "fcm_token";
    private static final String DEVICE_KEY = "device_key";
    private static final String TOKEN_VERSION_CODE = "fcm_token_version_code";

    private MobilePushManager() {}

    static void requestPermissionAndToken(Activity activity, int requestCode) {
        ensureNotificationChannel(activity);
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            activity.requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, requestCode);
            return;
        }
        fetchToken(activity);
    }

    static void fetchToken(Context context) {
        try {
            FirebaseMessaging messaging = FirebaseMessaging.getInstance();
            SharedPreferences prefs = preferences(context);
            String cachedToken = prefs.getString(TOKEN_KEY, null);
            int cachedVersionCode = prefs.getInt(TOKEN_VERSION_CODE, -1);
            int currentVersionCode = BuildConfig.VERSION_CODE;

            // A token from an older APK may have been invalidated by Firebase
            // after reinstall, signing/config changes, or token rotation. Refresh
            // it once per app version before sending it back to Supabase.
            if (cachedToken != null && cachedVersionCode < currentVersionCode) {
                android.util.Log.i("StatisticsLoverPush", "Refreshing cached FCM token for app version " + currentVersionCode);
                messaging.deleteToken()
                        .addOnSuccessListener(unused -> {
                            prefs.edit()
                                    .remove(TOKEN_KEY)
                                    .remove(TOKEN_VERSION_CODE)
                                    .apply();
                            fetchCurrentToken(context, messaging, currentVersionCode);
                        })
                        .addOnFailureListener(error ->
                                android.util.Log.w("StatisticsLoverPush", "Could not refresh the cached FCM token; retaining the previous version marker so refresh can retry.", error));
                return;
            }

            fetchCurrentToken(context, messaging, currentVersionCode);
        } catch (IllegalStateException notConfigured) {
            android.util.Log.w("StatisticsLoverPush", "Firebase is not configured for this build.", notConfigured);
        }
    }

    private static void fetchCurrentToken(Context context, FirebaseMessaging messaging, int versionCode) {
        messaging.getToken()
                .addOnSuccessListener(token -> {
                    if (token == null || token.isEmpty()) return;
                    saveToken(context, token);
                    preferences(context).edit().putInt(TOKEN_VERSION_CODE, versionCode).apply();
                })
                .addOnFailureListener(error ->
                        android.util.Log.w("StatisticsLoverPush", "FCM token unavailable", error));
    }

    static void saveToken(Context context, String token) {
        preferences(context).edit()
                .putString(TOKEN_KEY, token)
                .putInt(TOKEN_VERSION_CODE, BuildConfig.VERSION_CODE)
                .apply();
        NativeMainActivity.dispatchPushToken(token);
    }

    static String getToken(Context context) {
        return preferences(context).getString(TOKEN_KEY, null);
    }

    static String getDeviceKey(Context context) {
        SharedPreferences prefs = preferences(context);
        String deviceKey = prefs.getString(DEVICE_KEY, null);
        if (deviceKey != null) return deviceKey;
        deviceKey = UUID.randomUUID().toString();
        prefs.edit().putString(DEVICE_KEY, deviceKey).apply();
        return deviceKey;
    }

    static void ensureNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager manager = context.getSystemService(NotificationManager.class);
        if (manager == null || manager.getNotificationChannel(CHANNEL_ID) != null) return;
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Important Statistics Lover updates",
                NotificationManager.IMPORTANCE_HIGH
        );
        channel.setDescription("Urgent announcements, live classes, new study content and test reminders.");
        channel.enableVibration(true);
        manager.createNotificationChannel(channel);
    }

    static void showNotification(Context context, String title, String body, String actionUrl, String notificationId) {
        ensureNotificationChannel(context);
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) return;

        Intent intent = new Intent(context, NativeMainActivity.class);
        intent.setAction("OPEN_STATISTICS_LOVER_NOTIFICATION");
        intent.putExtra(EXTRA_ACTION_URL, safeRoute(actionUrl));
        intent.putExtra("statisticslover_notification_id", notificationId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        int requestCode = notificationId == null ? (int) System.currentTimeMillis() : notificationId.hashCode();
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder notification = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title == null || title.isEmpty() ? "Statistics Lover" : title)
                .setContentText(body == null ? "" : body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body == null ? "" : body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_MESSAGE)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        try {
            NotificationManagerCompat.from(context).notify(requestCode, notification.build());
        } catch (SecurityException ignored) {
            android.util.Log.i("StatisticsLoverPush", "Notification permission is not granted.");
        }
    }

    private static String safeRoute(String route) {
        if (route == null || !route.startsWith("/") || route.startsWith("//") || route.length() > 500) {
            return "/notifications";
        }
        android.net.Uri uri = android.net.Uri.parse(route);
        if (uri.getScheme() != null || uri.getAuthority() != null || route.contains("\\")) {
            return "/notifications";
        }
        return route;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
