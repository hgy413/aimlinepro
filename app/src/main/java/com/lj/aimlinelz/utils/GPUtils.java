package com.lj.aimlinelz.utils;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;
import com.lj.aimlinelz.MainApp;

public class GPUtils {
    private static final String TAG = "GPUtils";
    private static boolean mIsInitGPlay = false;
    public static void initGPlay() {
        if (mIsInitGPlay == false) {
            mIsInitGPlay = true;
            installGPlay();
            ThreadUtil.execute(() -> {
                GmsSupport.installGApps(0);
            });
        }
    }

    public static void installGPlay() {
        try {
            String strGPlay = "com.google.android.play.games";
            if (PCore.get().isAppInstalled(strGPlay)) {
                Log.e(TAG, "GPlay already installed");
                return;
            }

            PackageInfo pkgInfo = MainApp.getApp().getPackageManager().getPackageInfo(strGPlay, 0);
            if (pkgInfo == null) {
                return;
            }
            ThreadUtil.execute(() -> {
                InstallResult result = PCore.get().installPackageSync(getSourceDir(pkgInfo.packageName), InstallOptions.USE_SOURCE_LOCATIONAPK);
                if (result != null && (result.isSuccess)) {
                    Log.e(TAG,"install " + pkgInfo.packageName + " userId " + 0 + " success ");
                } else {
                    Log.e(TAG, "install " + pkgInfo.packageName + " userId " + 0 + " fail " + result == null ? "unknown" : result.error);
                }
            });
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static String getSourceDir(String pkgName) {
        try {
            return MainApp.getApp().getPackageManager().getPackageInfo(pkgName, 0).applicationInfo.sourceDir;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }
}
