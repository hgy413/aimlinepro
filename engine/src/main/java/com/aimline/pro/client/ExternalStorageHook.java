package com.aimline.pro.client;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;

import com.aimline.pro.os.VUserHandle;

import java.io.File;

import mirror.android.app.ContextImpl;

// 4.0.2
public class ExternalStorageHook {
    private static final String TAG = "ExternalStorageHook";

    public static void hook(Context mainContext, Context appContext) {
        try {
            ExternalStorageHook.hookInline(mainContext, appContext);
        } catch (Exception unused_ex) {
        }
    }

    private static final void hookInline(Context mainContext, Context appContext) throws ClassNotFoundException {
        if (appContext == null) {
            return;
        }

        if ((appContext instanceof ContextWrapper)) {
            appContext = ((ContextWrapper) appContext).getBaseContext();
        }

        if (!ContextImpl.isInstance(appContext)) {
            return;
        }

        if (Build.VERSION.SDK_INT > 10) {
            appContext.getObbDir();
        }

        appContext.getExternalCacheDir();
        appContext.getExternalFilesDir(null);
        if (Build.VERSION.SDK_INT >= 21) {
            appContext.getExternalMediaDirs();
        }

        ContextImpl.mObbDir(appContext);
        File externalFilesDir = ContextImpl.mExternalFilesDir(appContext);

        File externalCacheDir = ContextImpl.mExternalCacheDir(appContext);
        ContextImpl.mExternalObbDirs(appContext);
        File[] externalFilesDirs = ContextImpl.mExternalFilesDirs(appContext);
        File[] externalCacheDirs = ContextImpl.mExternalCacheDirs(appContext);
        File[] externalMediaDirs = ContextImpl.mExternalMediaDirs(appContext);
        int userId = VUserHandle.myUserId();
        String strTag = mainContext.getPackageName() + File.separator + ExternalStorageHook.combinTag(userId, appContext.getPackageName());
        String appPkgName = appContext.getPackageName();
        if (externalFilesDir != null) {
            ContextImpl.mExternalFilesDir(appContext, ExternalStorageHook.getFileByTag(externalFilesDir, appPkgName, strTag));
        }

        if (externalCacheDir != null) {
            ContextImpl.mExternalCacheDir(appContext, ExternalStorageHook.getFileByTag(externalCacheDir, appPkgName, strTag));
        }

        int index = 0;
        if (externalFilesDirs != null) {
            int i;
            for (i = 0; i < externalFilesDirs.length; ++i) {
                externalFilesDirs[i] = ExternalStorageHook.getFileByTag(externalFilesDirs[i], appPkgName, strTag);
            }
        }

        if (externalCacheDirs != null) {
            int v4_2;
            for (v4_2 = 0; v4_2 < externalCacheDirs.length; ++v4_2) {
                externalCacheDirs[v4_2] = ExternalStorageHook.getFileByTag(externalCacheDirs[v4_2], appPkgName, strTag);
            }
        }

        if (externalMediaDirs != null) {
            while (index < externalMediaDirs.length) {
                externalMediaDirs[index] = ExternalStorageHook.getFileByTag(externalMediaDirs[index], appPkgName, strTag);
                ++index;
            }
        }

        if (Build.VERSION.SDK_INT > 10) {
            appContext.getObbDir();
        }

        appContext.getExternalCacheDir();
        appContext.getExternalFilesDir(null);
        if (Build.VERSION.SDK_INT >= 21) {
            appContext.getExternalMediaDirs();
        }
    }

    public static String combinTag(int userId, String pkgName) {
        return "virtual" + File.separator + userId + File.separator + pkgName + File.separator;
    }

    private static File getFileByTag(File fileDir, String pkgName, String tag) {
        String v0 = fileDir.getAbsolutePath();
        return v0.indexOf(tag) <= 0 ? new File(v0.replace(pkgName, tag)) : fileDir;
    }
}
