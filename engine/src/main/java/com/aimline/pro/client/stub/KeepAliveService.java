package com.aimline.pro.client.stub;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.IBinder;

import com.aimline.pro.client.core.PCore;


/**
 *
 */
public class KeepAliveService extends Service {

    public static final void startService(Context context) {
        Intent intent = new Intent(context, KeepAliveService.class);
        try {
            context.startService(intent);
        }
        catch(Exception e) {
            e.printStackTrace();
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
        if (!PCore.getConfig().isHideForegroundNotification() && (PCore.getConfig().isKeepAlive())) { // 4.0.2
            HiddenForeNotification.bindForeground(this);
        }
        return START_STICKY;
    }
}
