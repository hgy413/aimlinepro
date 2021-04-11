package com.lj.aimlinepro.process.service;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;


import com.aimline.pro.client.core.PCore;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.permission.CaptureHolder;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.MLog;
import com.lj.aimlinepro.utils.NotificationUtils;
import com.lj.aimlinepro.R;

public class GameService extends Service implements GameCaptureHandler.CaptureCallback {

    private static final String TAG = "APGameService";
    private static final int NOTIFICATION_ID = 10002;

    private HandlerThread mHandlerThread;
    private GameCaptureHandler mGameCaptureHandler;
    private Notification mNotification;

    public static void reStart(Context context) {
        try {
            Intent intent = new Intent(context, GameService.class);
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
            MainApp.getApp().setGameLoopHandler(new Handler(mHandlerThread.getLooper()));

            if (mGameCaptureHandler == null) {
                mGameCaptureHandler = new GameCaptureHandler(this.mHandlerThread.getLooper(), this);
                mGameCaptureHandler.init();
            }
        }

        GameLogicCenter.getInstance().init();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && intent.getAction() != null && (intent.getAction().equals(Contants.action_stop))) {
            try {
                showNotify();
                if (mGameCaptureHandler != null) {
                    mGameCaptureHandler.stop();
                }
                CaptureHolder.INSTANCE.captureIntent = null;
                NotificationUtils.getNotificationManager().cancel(NOTIFICATION_ID);
                if (Build.VERSION.SDK_INT >= 26) {
                    NotificationUtils.getNotificationManager().deleteNotificationChannel(Contants.eballservice_notify);
                }
                if (MainApp.getApp().getAppState().miCurrentStartType == 1) { // 虚拟化时，强杀虚拟化进程
                    PCore.get().killAllApps();
                }
                stopSelf();
                System.exit(0);
            } catch (Exception e) {
                //
            }
        }
        GameLogicCenter.getInstance().init();
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public void handleBitmap(Bitmap bitmap, int widthGap) {
        GameLogicCenter.getInstance().handleBitmap(bitmap, widthGap);
    }

    private void showNotify() {
        try {
            if (mNotification == null) {
                mNotification = NotificationUtils.showNotify(getString(R.string.notificaiton_title), getString(R.string.notification_subtitle));
            }
            if (mNotification != null) {
                startForeground(NOTIFICATION_ID, mNotification);
            }
        } catch (Throwable e) {
            MLog.e("", e.getMessage());
        }
    }
}
