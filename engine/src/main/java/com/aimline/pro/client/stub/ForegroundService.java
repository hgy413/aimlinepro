package com.aimline.pro.client.stub;

import android.app.Notification;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.os.Build;

import com.aimline.pro.helper.compat.NotificationChannelCompat;
import com.aimline.pro.helper.utils.VLog;

public class ForegroundService extends ShadowService { // 4.1.2
    private static final String TAG = "ForegroundService";

    private static Notification createNotification(Context context) {
        if (Build.VERSION.SDK_INT < 27) {
            return new Notification();
        }

        ApplicationInfo info = context.getApplicationInfo();
        if (info != null && info.targetSdkVersion >= 27) {
            NotificationChannelCompat.checkOrCreateChannel(context, NotificationChannelCompat.DEFAULT_ID, "default");
            return new Notification.Builder(context, NotificationChannelCompat.DEFAULT_ID).build();
        }

        return new Notification();
    }

    @Override
    public void onCreate() {
        super.onCreate();
        VLog.i(TAG, "onCreate");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        VLog.i(TAG, "onDestroy");
        control(true);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            control(intent.getBooleanExtra("_VA_|_stop_foreground_", false));
        }
        return super.onStartCommand(intent, flags, startId);
    }

    private void control(boolean isExit) {
        if (!isExit) {
            startForeground(0x20000000, ForegroundService.createNotification(this.getApplicationContext()));
            return;
        }

        this.stopForeground(true);
        this.stopSelf();
    }
}
