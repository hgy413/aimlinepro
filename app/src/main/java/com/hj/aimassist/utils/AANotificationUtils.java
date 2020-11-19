package com.hj.aimassist.utils;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;

import androidx.core.app.NotificationCompat;

import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.activity.AAReStartActivity;
import com.hj.aimassist.broadcast.NotificationClickReceiver;
import com.hj.aimassist.process.service.AAGameService;

import static android.app.Notification.PRIORITY_LOW;

// https://blog.csdn.net/z642385985/article/details/78583980
public class AANotificationUtils {
    public static final int NOTIFICATION_RESTART_ID = 10003;
    private static NotificationManager mNotificationManager = null;
    private static boolean mIsCreateChannel = false;
    private static boolean mIsCreateReStartChannel = false;

    public static NotificationManager getNotificationManager() {
        if (mNotificationManager == null) {
            mNotificationManager = (NotificationManager) AAMainApp.getApp().getSystemService(Context.NOTIFICATION_SERVICE);
        }
        return mNotificationManager;
    }

    public static Notification showNotify(String title, String text) {
        Intent nfIntent = new Intent(AAMainApp.getApp(), NotificationClickReceiver.class);
        if (nfIntent != null) {
            nfIntent.putExtra("from", "foregroundNotification");
        }
        // 最后一个参数可以为PendingIntent.FLAG_CANCEL_CURRENT 或者 PendingIntent.FLAG_UPDATE_CURRENT
        PendingIntent
                pendingIntent = PendingIntent.getBroadcast(AAMainApp.getApp().getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);
        RemoteViews remoteViews = new RemoteViews(AAMainApp.getApp().getPackageName(), R.layout.aa_notification_custom);
        remoteViews.setTextViewText(R.id.tv_viptitle, title);
        remoteViews.setTextViewText(R.id.tv_content, text);
        remoteViews.setImageViewResource(R.id.iv_close, R.drawable.aa_close_red);

        Intent closeIntent = new Intent(AAMainApp.getApp(), AAGameService.class);
        closeIntent.setAction(AAContant.action_stop);
        PendingIntent pendingCloseIntent = PendingIntent.getService(AAMainApp.getApp().getApplicationContext(), 0, closeIntent, PendingIntent.FLAG_CANCEL_CURRENT);
        remoteViews.setOnClickPendingIntent(R.id.iv_close, pendingCloseIntent);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                getNotificationManager().createNotificationChannel(
                        new NotificationChannel(AAContant.eballservice_notify, "service_notify_name", NotificationManager.IMPORTANCE_LOW));
            } catch (Throwable e) {
                //
            }
            return new Notification.Builder(AAMainApp.getApp(), AAContant.eballservice_notify)
                    .setContentTitle(title)
                    .setOnlyAlertOnce(true)
                    .setColor(0x242424)
                    .setContentText(text)
                    .setSmallIcon(R.drawable.aa_logo)
                    .setContentIntent(pendingIntent)
                    .setContent(remoteViews)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setStyle(new Notification.DecoratedCustomViewStyle())
                    .setAutoCancel(true)
                    .build();
        }

        return new NotificationCompat.Builder(AAMainApp.getApp(), AAContant.eballservice_notify)
                .setContentTitle(title)
                .setOnlyAlertOnce(true)
                .setColor(0x242424)
                .setContentText(text)
                .setSmallIcon(R.drawable.aa_logo)
                .setContent(remoteViews)
                .setContentIntent(pendingIntent)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setAutoCancel(true)
                .setPriority(PRIORITY_LOW)
                .build();
    }

    public static void showRestartNotify() {
        try {
            Notification notification = AANotificationUtils.getRestartNotify();
            getNotificationManager().notify(NOTIFICATION_RESTART_ID, notification);
        } catch (Throwable e) {
            AAMLog.e("", e.getMessage());
        }
    }

    @SuppressLint("WrongConstant")
    private static Notification getRestartNotify() {
        String title = AAMainApp.getApp().getString(R.string.notificaiton_restart_title);
        String text = AAMainApp.getApp().getString(R.string.notification_restart_subtitle);

        Intent nfIntent = new Intent(AAMainApp.getApp(), AAReStartActivity.class);
        PendingIntent
                pendingIntent = PendingIntent.getActivity(AAMainApp.getApp().getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                getNotificationManager().createNotificationChannel(
                        new NotificationChannel(AAContant.eballservice_restart_notify, "service_restart_name", NotificationManager.IMPORTANCE_MAX));
            } catch (Throwable e) {
                //
            }
        }

        return new NotificationCompat.Builder(AAMainApp.getApp(), AAContant.eballservice_restart_notify)
                .setContentTitle(title)
                .setContentText(text)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .setOngoing(true)
                .setSmallIcon(R.drawable.aa_logo)
                .setContentIntent(pendingIntent)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_CALL)
                .setFullScreenIntent(pendingIntent, false)
                .build();
    }
}

