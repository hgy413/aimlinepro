package com.lj.aimlinelz.broadcast;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.lj.aimlinelz.utils.DlgCtrlUtils;


public class InstallReceiver extends BroadcastReceiver {
    private static final String TAG = "InstallReceiver";
    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent.getAction().equals("android.intent.action.PACKAGE_ADDED")
            || intent.getAction().equals("android.intent.action.PACKAGE_REPLACED")) {
            String packageName = intent.getDataString();
            Log.e(TAG, "packageName:" + packageName);
            DlgCtrlUtils.handleInstallAppReceiver(packageName);
        }
    }


}
