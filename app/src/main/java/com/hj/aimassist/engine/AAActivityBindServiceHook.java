package com.hj.aimassist.engine;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.text.TextUtils;

import com.aimexpert.engine.client.stub.DaemonBindActivityService;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.process.service.AAGameService;
import com.hj.aimassist.utils.AAMLog;

public class AAActivityBindServiceHook {

    private static final String TAG = AAActivityBindServiceHook.class.getSimpleName();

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
        AAMLog.i(TAG, "hookOnCreate activityName = " + activityName);
        if (!TextUtils.isEmpty(activityName) && activityName.contains("EightBallPoolActivity")) {
            bindService();
        }
    }

    private static void bindService() {
        Intent intent = new Intent(AAMainApp.getApp(), DaemonBindActivityService.class);
        AAMainApp.getApp().bindService(intent, conn, Context.BIND_AUTO_CREATE);

        Intent intent2 = new Intent(AAMainApp.getApp(), AAGameService.class);
        AAMainApp.getApp().bindService(intent2, conn, Context.BIND_AUTO_CREATE);
    }
}
