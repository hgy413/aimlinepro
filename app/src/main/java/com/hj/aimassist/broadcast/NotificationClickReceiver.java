package com.hj.aimassist.broadcast;


import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.Bundle;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.ipc.VActivityManager;
import com.aimexpert.engine.remote.InstalledAppInfo;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AAReportUtils;

public class NotificationClickReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent0) {
        AAMLog.e("", "click Notify");
        try {
            long startType = 1;
            if (AARemoteConfig.getInstance().getBoolean(AAContant.gamestart_choose_isenable)) { // 用户选择，后台直接控制失效
                startType = AAMMKVUtils.getLong(AAContant.startchoose_gametype, 1);
            } else {// gamestart_choose_isenable为false时，允许后台直接控制
                startType = AARemoteConfig.getInstance().getLong(AAContant.gamestart_type);
            }
            if (startType == 0) {
                ResolveInfo resoveInfo = AACustomUtils.getResoveInfo(AAContant.EBALL_PKGNAME);
                if (resoveInfo != null) {
                    String name = resoveInfo.activityInfo.name;
                    Intent intent = new Intent(Intent.ACTION_MAIN);
                    intent.addCategory(Intent.CATEGORY_LAUNCHER);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                    intent.setComponent(new ComponentName(AAContant.EBALL_PKGNAME, name));
                    try {
                        context.startActivity(intent);
                    } catch (Throwable e) {
                        Bundle bundle = new Bundle();
                        bundle.putString("exception", e.getMessage());
                        AAReportUtils.getInstance().report(AAContant.main_page_launch_error, bundle);
                    }
                }
            } else if (startType == 1) {
                InstalledAppInfo installedAppInfo = ACore.get().getInstalledAppInfo(AAContant.EBALL_PKGNAME, 0);
                if (null != installedAppInfo) {
                    VActivityManager.get().launchApp(0, AAContant.EBALL_PKGNAME);
                }
            }
        } catch (Exception e) {
            AAMLog.e("", e.toString());
        }
    }
}
