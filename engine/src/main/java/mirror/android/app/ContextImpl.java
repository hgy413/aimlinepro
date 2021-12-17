package mirror.android.app;


import android.content.Context;
import android.content.pm.PackageManager;

import java.io.File;

import mirror.MethodParams;
import mirror.MethodReflectParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;
import mirror.RefStaticMethod;

// https://android.googlesource.com/platform/frameworks/base/+/742a67127366c376fdf188ff99ba30b27d3bf90c/core/java/android/app/ContextImpl.java
public class ContextImpl {
    public static Class<?> TYPE = RefClass.load(ContextImpl.class, "android.app.ContextImpl");

    @MethodParams({Context.class})
    public static RefObject<String> mBasePackageName;
    public static RefObject<Object> mPackageInfo;
    public static RefObject<PackageManager> mPackageManager;

    public static RefMethod<Context> getReceiverRestrictedContext;

    @MethodParams({Context.class})
    public static RefMethod<Void> setOuterContext;

    // 4.0.2
    @MethodReflectParams({"android.app.ActivityThread", "android.app.LoadedApk"})
    public static RefStaticMethod<Context> createAppContext;

    private static RefObject<File> mObbDir;
    private static RefObject<File> mExternalFilesDir;
    private static RefObject<File> mExternalCacheDir;
    private static RefObject<File[]> mExternalObbDirs;
    private static RefObject<File[]> mExternalFilesDirs;
    private static RefObject<File[]> mExternalCacheDirs;
    private static RefObject<File[]> mExternalMediaDirs;

    private static RefObject<Object> mDisplayAdjustments;


    public static boolean isInstance(Object obj) {
        if (TYPE != null) {
            return TYPE.isInstance(obj);
        }
        return false;
    }

    public static File mObbDir(Context context) {
        return mObbDir == null ? null : mObbDir.get(context);
    }

    public static File mExternalFilesDir(Context context) {
        return mExternalFilesDir == null ? null : mExternalFilesDir.get(context);
    }

    public static File mExternalCacheDir(Context context) {
        return mExternalCacheDir == null ? null : mExternalCacheDir.get(context);
    }

    public static File[] mExternalObbDirs(Context context) {
        return mExternalObbDirs == null ? null : mExternalObbDirs.get(context);
    }

    public static File[] mExternalFilesDirs(Context context) {
        return mExternalFilesDirs == null ? null : mExternalFilesDirs.get(context);
    }

    public static File[] mExternalCacheDirs(Context context) {
        return mExternalCacheDirs == null ? null : mExternalCacheDirs.get(context);
    }

    public static File[] mExternalMediaDirs(Context context) {
        return mExternalMediaDirs == null ? null : mExternalMediaDirs.get(context);
    }

    public static void mExternalFilesDir(Context context, File obj) {
        if (mExternalFilesDir != null) {
            mExternalFilesDir.set(context, obj);
        }
    }

    public static void mExternalCacheDir(Context context, File obj) {
        if (mExternalCacheDir != null) {
            mExternalCacheDir.set(context, obj);
        }
    }
}
