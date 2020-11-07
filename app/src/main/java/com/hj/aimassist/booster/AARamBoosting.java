package com.hj.aimassist.booster;


import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.text.TextUtils;

import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.utils.AAMLog;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

public class AARamBoosting {
    private static final String TAG = "AARamBoosting";
    private static volatile AARamBoosting instance;

    public static AARamBoosting getInstance() {
        if (null == instance) {
            synchronized (AARamBoosting.class) {
                if (null == instance) {
                    instance = new AARamBoosting();
                }
            }
        }
        return instance;
    }

    public static void boostRom(List<String> installList, String excludePkgName) {
        try {
            AAMLog.d(TAG, "excludePkg = " + excludePkgName);
            List<String> gameBoostWhiteList = AARemoteConfig.getInstance().getGameBoostWhiteList();
            HashMap hashMap = new HashMap();
            for (String whitePkg : gameBoostWhiteList) {
                AAMLog.d(TAG, "white pkg = " + whitePkg);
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
                        AAMLog.d(TAG, "not kill app = " + pkgname);
                    } else {
                        AAMLog.d(TAG, "kill app = " + pkgname);
                        ((ActivityManager) AAMainApp.getApp().getSystemService(Context.ACTIVITY_SERVICE))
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
            String packageName = AAMainApp.getApp().getPackageName();
            PackageManager packageManager = AAMainApp.getApp().getPackageManager();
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
