package com.lody.virtual.client.stub;

import android.app.Notification;
import android.app.Notification.Builder;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build.VERSION;
import android.os.IBinder;

import com.lody.virtual.R;
import com.lody.virtual.helper.compat.NotificationChannelCompat;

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
        NotificationChannelCompat.checkOrCreateChannel(service.getApplicationContext(), NotificationChannelCompat.DAEMON_ID, "daemon");
        Notification.Builder builder = NotificationChannelCompat.createBuilder(service.getApplicationContext(), NotificationChannelCompat.DAEMON_ID);
        builder.setSmallIcon(android.R.drawable.ic_dialog_dialer); // ludashi用的是drawable.ic_launcher
        Context context = service.getApplicationContext();
        if (VERSION.SDK_INT > 24) {
            builder.setContentTitle(context.getString(R.string.notify_title));
            builder.setContentText(context.getString(R.string.notify_desc));
        } else {
            builder.setContentTitle(context.getString(R.string.notify_title));
            builder.setContentText(context.getString(R.string.notify_desc));
            builder.setContentIntent(PendingIntent.getService(service, 0, new Intent(service, HiddenForeNotification.class), 0));
        }

        setContentIntent(context, builder);
        builder.setSound(null);
        service.startForeground(ID, builder.getNotification());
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