package com.statisticslover.app;

import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;

public final class StatisticsLoverFirebaseMessagingService extends FirebaseMessagingService {
    @Override
    public void onNewToken(String token) {
        super.onNewToken(token);
        MobilePushManager.saveToken(getApplicationContext(), token);
    }

    @Override
    public void onMessageReceived(RemoteMessage message) {
        super.onMessageReceived(message);
        String title = message.getNotification() == null
                ? message.getData().get("title")
                : message.getNotification().getTitle();
        String body = message.getNotification() == null
                ? message.getData().get("body")
                : message.getNotification().getBody();
        String actionUrl = message.getData().get("action_url");
        String notificationId = message.getData().get("notification_id");
        MobilePushManager.showNotification(
                getApplicationContext(), title, body, actionUrl, notificationId
        );
    }
}
