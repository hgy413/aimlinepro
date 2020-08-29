package com.eballtool.aimexpert.utils;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.process.service.GameService;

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
        Intent nfIntent = MainApp.getApp().getPackageManager().getLaunchIntentForPackage(Contant.EBALL_PKGNAME);
        if (nfIntent != null) {
            nfIntent.putExtra("from", "foregroundNotification");
        }
        // 最后一个参数可以为PendingIntent.FLAG_CANCEL_CURRENT 或者 PendingIntent.FLAG_UPDATE_CURRENT
        PendingIntent
                pendingIntent = PendingIntent.getActivity(MainApp.getApp().getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);
        RemoteViews remoteViews = new RemoteViews(MainApp.getApp().getPackageName(), R.layout.ae_notification_custom);
        remoteViews.setTextViewText(R.id.tv_title, title);
        remoteViews.setTextViewText(R.id.tv_content, text);
        remoteViews.setImageViewResource(R.id.iv_close, R.drawable.ae_close_red);

        Intent closeIntent = new Intent(MainApp.getApp(), GameService.class);
        closeIntent.setAction(Contant.action_stop);
        PendingIntent pendingCloseIntent = PendingIntent.getService(MainApp.getApp().getApplicationContext(), 0, closeIntent, PendingIntent.FLAG_CANCEL_CURRENT);
        remoteViews.setOnClickPendingIntent(R.id.iv_close, pendingCloseIntent);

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
                    .setSmallIcon(R.drawable.ae_logo)
                    .setContentIntent(pendingIntent)
                    .setContent(remoteViews)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setStyle(new Notification.DecoratedCustomViewStyle())
                    .setAutoCancel(true)
                    .build();
        }

        return new NotificationCompat.Builder(MainApp.getApp(), Contant.eballservice_notify)
                .setContentTitle(title)
                .setOnlyAlertOnce(true)
                .setColor(0x242424)
                .setContentText(text)
                .setSmallIcon(R.drawable.ae_logo)
                .setContent(remoteViews)
                .setContentIntent(pendingIntent)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setAutoCancel(true)
                .setPriority(PRIORITY_LOW)
                .build();
    }
}

