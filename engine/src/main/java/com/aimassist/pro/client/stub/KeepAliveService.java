package com.aimassist.pro.client.stub;

import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.IBinder;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.helper.utils.VLog;

public class KeepAliveService extends Service {

    private static final String TAG = "DaemonService";
    private static final int NOTIFY_ID = 1001;

    // forceShowNotifacation： 8.0以上，是否强制显示通知栏通知
    public static void startup(Context context, boolean forceShowNotifacation) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!forceShowNotifacation) {
                return;
            }
            if (AAEngine.get().getVirtualEngineCallback().isShowForegroundNotification()) {
                // 8.0以上一定要显示通知，才能保活
                try {
                    context.startForegroundService(new Intent(context, KeepAliveService.class));
                } catch (Exception e) {
                    context.startService(new Intent(context, KeepAliveService.class));
                    VLog.e(TAG, String.format("  startForegroundService Failed msg = %s", e.getMessage()));
                    e.printStackTrace();
                }
            }
        } else {
            context.startService(new Intent(context, KeepAliveService.class));
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        try {
            startup(this, true);
        } catch (Exception e) {
            VLog.e(TAG, "exception onDestroy", e);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        try {
            if (intent != null && intent.getAction() != null) {
                String action = intent.getAction();
                if (action.equals("stopForeground")) {
                    stopForeground(true);
                    return START_STICKY;
                }
            }
            if (AAEngine.get().getVirtualEngineCallback().isShowForegroundNotification()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    ForegroundNotificationUtil.startNotificationForService(this, NOTIFY_ID);
                } else {
                    Intent nfIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                    // 最后一个参数可以为PendingIntent.FLAG_CANCEL_CURRENT 或者 PendingIntent.FLAG_UPDATE_CURRENT
                    PendingIntent
                            pendingIntent = PendingIntent
                            .getActivity(getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);
                    //fix bug: android 6.0 will check small icon value, and then throw runtime exception
                    Notification notification = new Notification.Builder(getApplicationContext())
                            .setSmallIcon(AAEngine.getConfig().getNotificationIconResId())
                            .setContentTitle(getString(AAEngine.getConfig().getNotificationTitleResId()))
                            .setContentText(getString(AAEngine.getConfig().getNotificationContentResId()))
                            .setContentIntent(pendingIntent)
                            .build();
                    startForeground(NOTIFY_ID, notification);
                    startService(new Intent(this, InnerService.class));
                }
            }
        } catch (Exception e) {
            VLog.e(TAG, "", e);
        }
        return START_STICKY;
    }

    public static final class InnerService extends Service {

        @Override
        public int onStartCommand(Intent intent, int flags, int startId) {
            try {
                Intent nfIntent = getPackageManager().getLaunchIntentForPackage(getPackageName());
                // 最后一个参数可以为PendingIntent.FLAG_CANCEL_CURRENT 或者 PendingIntent.FLAG_UPDATE_CURRENT
                PendingIntent
                        pendingIntent = PendingIntent
                        .getActivity(getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);
                //fix bug: android 6.0 will check small icon value, and then throw runtime exception
                Notification notification = new Notification.Builder(getApplicationContext())
                        .setSmallIcon(AAEngine.getConfig().getNotificationIconResId())
                        .setContentIntent(pendingIntent)
                        .setContentTitle(getString(AAEngine.getConfig().getNotificationTitleResId()))
                        .setContentText(getString(AAEngine.getConfig().getNotificationContentResId()))
                        .build();
                startForeground(NOTIFY_ID, notification);
                stopForeground(true);
                stopSelf();
            } catch (Exception e) {
                VLog.e(TAG, "", e);
            }
            return super.onStartCommand(intent, flags, startId);
        }

        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }
    }


}
