package com.aimline.pro.client.stub;

import android.app.Notification;
import android.app.Notification.Builder;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Build.VERSION;
import android.os.IBinder;
import android.widget.RemoteViews;

import com.aimline.pro.R;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.helper.compat.NotificationChannelCompat;

public class HiddenForeNotification extends Service {
    private static final int ID = 2781;

    public static void bindForeground(Service service) {
        startForeground(service);
        if (VERSION.SDK_INT <= 24) {
            service.startService(new Intent(service, HiddenForeNotification.class));
        }
    }

    // lds
    public static void startForeground(Service service) {
        try {
            NotificationChannelCompat.checkOrCreateChannel(service.getApplicationContext(), NotificationChannelCompat.DAEMON_ID, "daemon");
            Builder builder = NotificationChannelCompat.createBuilder(service.getApplicationContext(), NotificationChannelCompat.DAEMON_ID);
            Context context = service.getApplicationContext();

            RemoteViews remoteViews = new RemoteViews(context.getPackageName(), R.layout.notification_custom);
            remoteViews.setTextViewText(R.id.tv_viptitle, context.getString(PCore.getConfig().getNotificationTitleResId()));
            remoteViews.setTextViewText(R.id.tv_content, context.getString(PCore.getConfig().getNotificationContentResId()));
            remoteViews.setImageViewResource(R.id.iv_close, PCore.getConfig().getNotificationExitResId());

            Intent closeIntent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
            closeIntent.setAction("action_stop");
            PendingIntent pendingCloseIntent = PendingIntent.getActivity(context, 0, closeIntent, PendingIntent.FLAG_CANCEL_CURRENT);
            remoteViews.setOnClickPendingIntent(R.id.iv_close, pendingCloseIntent);

            if (VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                builder.setStyle(new Notification.DecoratedCustomViewStyle());
            }
            builder.setSound(null)
                    .setContent(remoteViews)
                    .setSmallIcon(android.R.drawable.ic_dialog_dialer);
            setContentIntent(context, builder);
            builder.setSound(null);
            service.startForeground(ID, builder.getNotification());
        } catch (Exception e) {
            //
        }
    }

    // lds
    public static void setContentIntent(Context context, Notification.Builder builder) {
        Intent intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
        if (intent == null) {
            return;
        }

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("main_from", "main_from_resident_push");
        builder.setContentIntent(PendingIntent.getActivity(context, 1001, intent, 0));
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            Builder builder = NotificationChannelCompat.createBuilder(getBaseContext(),
                    NotificationChannelCompat.DAEMON_ID);
            builder.setSmallIcon(android.R.drawable.ic_dialog_dialer);
            builder.setContentTitle(getString(R.string.keep_service_noti_title));
            builder.setContentText(getString(R.string.keep_service_noti_text));
            builder.setSound(null);
            startForeground(ID, builder.getNotification());
            stopForeground(true);
            stopSelf();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return START_NOT_STICKY;
    }

    public IBinder onBind(Intent intent) {
        return null;
    }
}