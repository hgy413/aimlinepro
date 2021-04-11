package com.lj.aimlinepro.broadcast;


import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.remote.InstalledAppInfo;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.MLog;
import com.lj.aimlinepro.utils.ReportUtils;

public class NotificationClickReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent0) {
        MLog.e("", "click Notify");
        try {
            long startType = MainApp.getApp().getAppState().miCurrentStartType;
            if (startType == 0) {
                ResolveInfo resoveInfo = CustomUtils.getResoveInfo(Contants.EBALL_PKGNAME);
                if (resoveInfo != null) {
                    String name = resoveInfo.activityInfo.name;
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    intent.setComponent(new ComponentName(Contants.EBALL_PKGNAME, name));
                    try {
                        context.startActivity(intent);
                    } catch (Throwable e) {
                        Bundle bundle = new Bundle();
                        bundle.putString("exception", e.getMessage());
                        ReportUtils.getInstance().report(Contants.main_page_launch_error, bundle);
                    }
                }
            } else if (startType == 1) {
                InstalledAppInfo installedAppInfo = PCore.get().getInstalledAppInfo(Contants.EBALL_PKGNAME, 0);
                if (null != installedAppInfo) {
                    VActivityManager.get().launchApp(0, Contants.EBALL_PKGNAME);
                }
            }
        } catch (Exception e) {
            MLog.e("", e.toString());
        }
    }
}
