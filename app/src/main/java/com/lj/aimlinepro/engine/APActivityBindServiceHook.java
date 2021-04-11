package com.lj.aimlinepro.engine;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.text.TextUtils;

import com.aimline.pro.client.stub.DaemonBindActivityService;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.process.service.APGameService;

public class APActivityBindServiceHook {

    private static final String TAG = APActivityBindServiceHook.class.getSimpleName();

    private static final ServiceConnection conn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
        }
    };

    public static void bindEngineService(Activity activity) {
        String activityName = activity.getClass().getCanonicalName();
        APMLog.i(TAG, "hookOnCreate activityName = " + activityName);
        if (!TextUtils.isEmpty(activityName) && activityName.contains("EightBallPoolActivity")) {
            bindService();
        }
    }

    private static void bindService() {
        Intent intent = new Intent(APMainApp.getApp(), DaemonBindActivityService.class);
        APMainApp.getApp().bindService(intent, conn, Context.BIND_AUTO_CREATE);

        Intent intent2 = new Intent(APMainApp.getApp(), APGameService.class);
        APMainApp.getApp().bindService(intent2, conn, Context.BIND_AUTO_CREATE);
    }
}
