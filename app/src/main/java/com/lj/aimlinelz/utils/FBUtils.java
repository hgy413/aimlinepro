package com.lj.aimlinelz.utils;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;
import com.lj.aimlinelz.MainApp;

public class FBUtils {
    private static final String TAG = "FBUtils";
    public static void initFBook() {
        installFBook();
    }

    public static void installFBook() {
        try {
            if (PCore.get().isAppInstalled(Contants.FACEBOOK_PKGNAME)) {
                Log.e(TAG, "facebook already installed");
                return;
            }

            PackageInfo pkgInfo = MainApp.getApp().getPackageManager().getPackageInfo(Contants.FACEBOOK_PKGNAME, 0);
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
