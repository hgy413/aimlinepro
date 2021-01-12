package com.hj.assistpro.process.service;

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
import com.hj.assistpro.APMainApp;
import com.gy.assistpro.R;
import com.hj.assistpro.permission.APCaptureHolder;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APMLog;
import com.hj.assistpro.utils.APNotificationUtils;

public class APGameService extends Service implements APGameCaptureHandler.CaptureCallback {

    private static final String TAG = "APGameService";
    private static final int NOTIFICATION_ID = 10002;

    private HandlerThread mHandlerThread;
    private APGameCaptureHandler mGameCaptureHandler;
    private Notification mNotification;

    public static void reStart(Context context) {
        try {
            Intent intent = new Intent(context, APGameService.class);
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
            APMainApp.getApp().setGameLoopHandler(new Handler(mHandlerThread.getLooper()));

            if (mGameCaptureHandler == null) {
                mGameCaptureHandler = new APGameCaptureHandler(this.mHandlerThread.getLooper(), this);
                mGameCaptureHandler.init();
            }
        }

        APGameLogicCenter.getInstance().init();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null && (intent.getAction().equals(APContant.action_stop))) {
            try {
                showNotify();
                if (mGameCaptureHandler != null) {
                    mGameCaptureHandler.stop();
                }
                APCaptureHolder.INSTANCE.captureIntent = null;
                APNotificationUtils.getNotificationManager().cancel(NOTIFICATION_ID);
                if (Build.VERSION.SDK_INT >= 26) {
                    APNotificationUtils.getNotificationManager().deleteNotificationChannel(APContant.eballservice_notify);
                }
                if (APMainApp.getApp().getAppState().miCurrentStartType == 1) { // 虚拟化时，强杀虚拟化进程
                    AAEngine.get().killAllApps();
                }
                stopSelf();
                System.exit(0);
            } catch (Exception e) {
                //
            }
        }
        APGameLogicCenter.getInstance().init();
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void handleBitmap(Bitmap bitmap, int widthGap) {
        APGameLogicCenter.getInstance().handleBitmap(bitmap, widthGap);
    }

    private void showNotify() {
        try {
            if (mNotification == null) {
                mNotification = APNotificationUtils.showNotify(getString(R.string.notificaiton_title), getString(R.string.notification_subtitle));
            }
            if (mNotification != null) {
                startForeground(NOTIFICATION_ID, mNotification);
            }
        } catch (Throwable e) {
            APMLog.e("", e.getMessage());
        }
    }
}
