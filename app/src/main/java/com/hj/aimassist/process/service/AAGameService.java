package com.hj.aimassist.process.service;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;


import com.aimassist.pro.client.core.AAEngine;
import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.permission.AACaptureHolder;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AANotificationUtils;

public class AAGameService extends Service implements AAGameCaptureHandler.CaptureCallback {

    private static final String TAG = "AAGameService";
    private static final int NOTIFICATION_ID = 10002;

    private HandlerThread mHandlerThread;
    private AAGameCaptureHandler mGameCaptureHandler;
    private Notification mNotification;

    public static void reStart(Context context) {
        try {
            Intent intent = new Intent(context, AAGameService.class);
            context.stopService(intent);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent);
            } else {
                context.startService(intent);
            }
        } catch (Exception e) {
            //
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        showNotify();

        if (mHandlerThread == null) {
            mHandlerThread = new HandlerThread("Game_Core_Thread");
            mHandlerThread.start();
            AAMainApp.getApp().setGameLoopHandler(new Handler(mHandlerThread.getLooper()));

            if (mGameCaptureHandler == null) {
                mGameCaptureHandler = new AAGameCaptureHandler(this.mHandlerThread.getLooper(), this);
                mGameCaptureHandler.init();
            }
        }

        AAGameLogicCenter.getInstance().init();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null && (intent.getAction().equals(AAContant.action_stop))) {
            try {
                showNotify();
                if (mGameCaptureHandler != null) {
                    mGameCaptureHandler.stop();
                }
                AACaptureHolder.INSTANCE.captureIntent = null;
                AANotificationUtils.getNotificationManager().cancel(NOTIFICATION_ID);
                if (Build.VERSION.SDK_INT >= 26) {
                    AANotificationUtils.getNotificationManager().deleteNotificationChannel(AAContant.eballservice_notify);
                }
                if (AAMainApp.getApp().getAppState().miCurrentStartType == 1) { // 虚拟化时，强杀虚拟化进程
                    AAEngine.get().killAllApps();
                }
                stopSelf();
                System.exit(0);
            } catch (Exception e) {
                //
            }
        }
        AAGameLogicCenter.getInstance().init();
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void handleBitmap(Bitmap bitmap, int widthGap) {
        AAGameLogicCenter.getInstance().handleBitmap(bitmap, widthGap);
    }

    private void showNotify() {
        try {
            if (mNotification == null) {
                mNotification = AANotificationUtils.showNotify(getString(R.string.notificaiton_title), getString(R.string.notification_subtitle));
            }
            startForeground(NOTIFICATION_ID, mNotification);
        } catch (Throwable e) {
            AAMLog.e("", e.getMessage());
        }
    }
}
