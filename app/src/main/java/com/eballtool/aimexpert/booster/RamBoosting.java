package com.eballtool.aimexpert.booster;


import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.TextUtils;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.utils.MLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class RamBoosting {
    private static final String TAG = "RamBoosting";
    private static volatile RamBoosting instance;

    public static RamBoosting getInstance() {
        if (null == instance) {
            synchronized (RamBoosting.class) {
                if (null == instance) {
                    instance = new RamBoosting();
                }
            }
        }
        return instance;
    }

    public static void boostRom(List<String> installList, String excludePkgName) {
        try {
            MLog.d(TAG, "excludePkg = " + excludePkgName);
            List<String> gameBoostWhiteList = RemoteConfig.getInstance().getGameBoostWhiteList();
            HashMap hashMap = new HashMap();
            for (String whitePkg : gameBoostWhiteList) {
                MLog.d(TAG, "white pkg = " + whitePkg);
                hashMap.put(whitePkg, whitePkg);
            }

            for (String pkgname : installList) {
                if (pkgname != null) {
                    if (pkgname.contains("com.eballtool.") // 自行加入的保护
                            || pkgname.contains("com.google.") // 自行加入的保护
                            || pkgname.contains("com.android.")
                            || TextUtils.equals( "android", pkgname)
                            || ((!TextUtils.isEmpty(excludePkgName) && pkgname.contains(excludePkgName))
                            || hashMap.containsKey(pkgname))) {
                        MLog.d(TAG, "not kill app = " + pkgname);
                    } else {
                        MLog.d(TAG, "kill app = " + pkgname);
                        ((ActivityManager) MainApp.getApp().getSystemService(Context.ACTIVITY_SERVICE))
                                .killBackgroundProcesses(pkgname);
                    }
                }
            }
        } catch (Exception e) {
            //
        }
    }

    public List<String> getInstalledAppList() {
        try {
            ArrayList arrayList = new ArrayList();
            String packageName = MainApp.getApp().getPackageName();
            PackageManager packageManager = MainApp.getApp().getPackageManager();
            List<PackageInfo> installedPackages = packageManager.getInstalledPackages(0);
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            for (PackageInfo info : installedPackages) {
                if (!packageName.equals(info.packageName) && !isSystemApp(info)) {
                    intent.setPackage(info.packageName);
                    List<ResolveInfo> queryIntentActivities =
                            packageManager.queryIntentActivities(intent, 0);
                    if (queryIntentActivities != null && !queryIntentActivities.isEmpty()) {
                        arrayList.add(info.packageName);
                    }
                }
            }
            return arrayList;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private static boolean isSystemApp(PackageInfo packageInfo) {
        return (packageInfo.applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
    }
}
