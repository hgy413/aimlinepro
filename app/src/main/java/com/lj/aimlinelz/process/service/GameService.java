package com.lj.aimlinelz.process.service;

import android.app.Notification;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.util.Log;


import com.aimline.pro.client.core.PCore;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.permission.CaptureHolder;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.NotificationUtils;
import com.lj.aimlinelz.R;

public class GameService extends Service implements GameCaptureHandler.CaptureCallback {

    private static final String TAG = "APGameService";
    private static final int NOTIFICATION_ID = 10002;

    private HandlerThread mHandlerThread;
    private GameCaptureHandler mGameCaptureHandler;
    private Notification mNotification;
    private static GameService sInst;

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

    public static void stopForce() {
        if (sInst != null) {
            try {
                Log.e(TAG, "action_stop");
                if (sInst.mGameCaptureHandler != null) {
                    sInst.mGameCaptureHandler.stop();
                }
                CaptureHolder.INSTANCE.captureIntent = null;
                NotificationUtils.getNotificationManager().cancel(NOTIFICATION_ID);
                if (Build.VERSION.SDK_INT >= 26) {
                    NotificationUtils.getNotificationManager().deleteNotificationChannel(Contants.eballservice_notify);
                }
                if (MainApp.getApp().getAppState().miCurrentStartType == 1) { // 虚拟化时，强杀虚拟化进程
                    PCore.get().killAllApps();
                }
                sInst.stopSelf();
            } catch (Exception e) {
                //
            }
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        sInst = this;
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
    public void onDestroy() {
        super.onDestroy();
        sInst = null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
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
