package com.eballtool.aimexpert.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;

import static android.app.Notification.PRIORITY_LOW;

// https://blog.csdn.net/z642385985/article/details/78583980
public class NotificationUtils {
    private static NotificationManager mNotificationManager = null;
    private static boolean mIsCreateChannel = false;

    public static NotificationManager getNotificationManager() {
        if (mNotificationManager == null) {
            mNotificationManager = (NotificationManager) MainApp.getApp().getSystemService(Context.NOTIFICATION_SERVICE);
        }
        return mNotificationManager;
    }

    public static Notification showNotify(String title, String text) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!mIsCreateChannel) {
                mIsCreateChannel = true;
                getNotificationManager().createNotificationChannel(
                        new NotificationChannel(Contant.eballservice_notify, "service_notify_name", NotificationManager.IMPORTANCE_LOW));
            }
            return new Notification.Builder(MainApp.getApp(), Contant.eballservice_notify)
                    .setContentTitle(title)
                    .setOnlyAlertOnce(true)
                    .setColor(0x242424)
                    .setContentText(text)
                    .setSmallIcon(R.drawable.logo)
                    .setStyle(new Notification.DecoratedCustomViewStyle())
                    .setAutoCancel(true)
                    .build();
        }

        return new NotificationCompat.Builder(MainApp.getApp())
                .setContentTitle(title)
                .setOnlyAlertOnce(true)
                .setColor(0x242424)
                .setContentText(text)
                .setSmallIcon(R.drawable.logo)
                .setAutoCancel(true)
                .setPriority(PRIORITY_LOW)
                .build();
    }
}
