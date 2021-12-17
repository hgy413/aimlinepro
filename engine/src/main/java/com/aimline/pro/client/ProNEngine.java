package com.aimline.pro.client;

import android.content.Context;
import android.os.Binder;
import android.os.Build;
import android.os.Process;
import android.text.TextUtils;
import android.util.Log;
import android.util.Pair;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.client.natives.NativeMethods;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.feature.Features;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.remote.InstalledAppInfo;

import org.chickenhook.restrictionbypass.Unseal;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

/**
 * VirtualApp Native Project
 */
public class ProNEngine {

    private static final String TAG = ProNEngine.class.getSimpleName();

    private static final List<DexOverride> sDexOverrides = new ArrayList<>();

    private static boolean sFlag = false;
    private static boolean sEnabled = false;
    private static boolean sBypassedP = false;

    static {
        try {
            if (VirtualRuntime.is64bit()) {
                System.loadLibrary(PCore.getConfig().getLibName(true)); // my
            } else {
                System.loadLibrary(PCore.getConfig().getLibName(false));
            }
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }


    public static void startDexOverride() {
        List<InstalledAppInfo> installedApps = PCore.get().getInstalledApps(0);
        for (InstalledAppInfo info : installedApps) {
            if (info.appMode != InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK) {
                String originDexPath = getCanonicalPath(info.getApkPath());
                DexOverride override = new DexOverride(originDexPath, null, null, info.getOdexPath());
                sDexOverrides.add(override);
            }
        }
        for (String framework : StubManifest.REQUIRED_FRAMEWORK) {
            File zipFile = VEnvironment.getFrameworkFile(framework);
            File odexFile = VEnvironment.getOptimizedFrameworkFile(framework);
            if (zipFile.exists() && odexFile.exists()) {
                String systemFilePath = "/system/framework/" + framework + ".jar";
                sDexOverrides.add(new DexOverride(systemFilePath, zipFile.getPath(), null, odexFile.getPath()));
            }
        }
    }

    public static String getRedirectedPath(String origPath) {
        try {
            return nativeGetRedirectedPath(origPath);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
        return origPath;
    }

    public static String reverseRedirectedPath(String origPath) {
        try {
            return nativeReverseRedirectedPath(origPath);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
        return origPath;
    }

    private static final List<Pair<String, String>> REDIRECT_LISTS = new LinkedList<>();


    public static void redirectDirectory(String origPath, String newPath) {
        if (!origPath.endsWith("/")) {
            origPath = origPath + "/";
        }
        if (!newPath.endsWith("/")) {
            newPath = newPath + "/";
        }
        REDIRECT_LISTS.add(new Pair<>(origPath, newPath));
    }

    public static void redirectFile(String origPath, String newPath) {
        if (origPath.endsWith("/")) {
            origPath = origPath.substring(0, origPath.length() - 1);
        }
        if (newPath.endsWith("/")) {
            newPath = newPath.substring(0, newPath.length() - 1);
        }
        REDIRECT_LISTS.add(new Pair<>(origPath, newPath));
    }

    public static void readOnlyFile(String path) {
        try {
            nativeIOReadOnly(path);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }

    public static void readOnly(String path) {
        if (!path.endsWith("/")) {
            path = path + "/";
        }
        try {
            nativeIOReadOnly(path);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }

    public static void whitelistFile(String path) {
        try {
            nativeIOWhitelist(path);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }

    public static void whitelist(String path) {
        if (!path.endsWith("/")) {
            path = path + "/";
        }
        try {
            nativeIOWhitelist(path);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }

    public static void forbid(String path, boolean file) {
        if (!file && !path.endsWith("/")) {
            path = path + "/";
        }
        try {
            nativeIOForbid(path);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
    }

    public static boolean canHookDlopen(InstalledAppInfo appInfo) {
        if (appInfo == null)
            return true;
        File libPath = VEnvironment.getAppLibDirectory(appInfo.packageName);
        if (libPath.exists()) {
            File[] libs = libPath.listFiles();
            if (ArrayUtils.isEmpty(libs))
                return true;
            for (File lib:libs) {
                //邦邦加固
                if (TextUtils.equals(lib.getName(), "libDexHelper.so")) {
                    VLog.w(TAG, "detected bang bang, skip hook dlopen!");
                    return false;
                }
            }
        }
        return true;
    }


    private final static String PKG_NEED_SKIPKILL[] = {"com.imo.android.imoim"};
    public static boolean needSkipKill(InstalledAppInfo appInfo) {
        if (appInfo == null)
            return false;
        for (String pkg:PKG_NEED_SKIPKILL) {
            if (TextUtils.equals(pkg, appInfo.packageName))
                return true;
        }
        return false;
    }

    public static void enableIORedirect(InstalledAppInfo appInfo) {
        if (sEnabled) {
            return;
        }

        // lds
        String nativeLibraryDir  = PCore.get().getHostNativeLibraryDir();
        VLog.v(ProNEngine.TAG, "nativeLibraryDir " + nativeLibraryDir);
        if (nativeLibraryDir == null) {
            VLog.e(ProNEngine.TAG, "nativeLibraryDir is null");
        }

        if (Features.mLogThread) {
            enumerateThread();
        }

        try {
            String soPath = new File(nativeLibraryDir, "lib" + PCore.getConfig().getLibName(false) + ".so").getAbsolutePath();
            String soPath64 = new File(nativeLibraryDir, "lib" + PCore.getConfig().getLibName(true) + ".so").getAbsolutePath();
            String nativePath = VEnvironment.getNativeCacheDir(PCore.get().is32BitEngine()).getPath();
            // todo 最后两个参数为原代码新加
            nativeEnableIORedirect(soPath, soPath64, nativePath, Build.VERSION.SDK_INT,
                    appInfo.packageName,
                    PCore.get().getHostPkg());
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
        sEnabled = true;
    }

    public static void launchEngine(String packageName) {
        if (sFlag) {
            return;
        }
        Object[] methods = {NativeMethods.gNativeMask, NativeMethods.gOpenDexFileNative, NativeMethods.gCameraNativeSetup, NativeMethods.gAudioRecordNativeCheckPermission,
                NativeMethods.gMediaRecorderNativeSetup, NativeMethods.gAudioRecordNativeSetup, NativeMethods.gNativeLoad};
        try {
            nativeLaunchEngine(methods, PCore.get().getContext(), PCore.get().getHostPkg(), packageName, PCore.get().getGoogleToolsState() == GmsSupport.GmsState.ENABLE_GMS_ALLUSER, VirtualRuntime.isArt(), Build.VERSION.SDK_INT, NativeMethods.gCameraMethodType, NativeMethods.gAudioRecordMethodType);
        } catch (Throwable e) {
            VLog.e(TAG, VLog.getStackTraceString(e));
        }
        boolean isNotHook = !BuildCompat.isQ() || (BuildCompat.isS()) || (PCore.get().is32BitEngine());
        if (!isNotHook) { // 4.1.2
            XposedHelpers.findAndHookMethod(Binder.class, "getCallingUid", new XC_MethodHook() {
                @Override
                protected void afterHookedMethod(MethodHookParam param) {
                    param.setResult(onGetCallingUid((int)param.getResult()));
                }
            });
        }
        sFlag = true;
    }

    public static boolean onKillProcess(int pid, int signal) {
        VLog.e(TAG, "killProcess: pid = %d, signal = %d.", pid, signal);
        if (pid == Process.myPid()) {
            VLog.e(TAG, VLog.getStackTraceString(new Throwable()));
        }
        return true;
    }

    public static int onGetCallingUid(int originUid) { // 4.1.2
        if (!PClient.get().isAppRunning()) {
            return originUid;
        }

        int callingPid = Binder.getCallingPid();
        if (callingPid == Process.myUid()) {
            return PClient.get().getVUid();
        }

        if (callingPid == 0 && originUid == PCore.get().myUid()) {
            return PClient.get().getBaseVUid();
        }

        if (originUid != PCore.get().myUid() && callingPid == Process.myPid() && (TextUtils.equals("com.android.vending", PClient.get().getCurrentPackage()))) {
            VLog.d(TAG, "onGetCallingUid originUid " + originUid + ", callingPid " + callingPid);
            return originUid;
        }

        int uid = VActivityManager.get().getAppIdByPid(callingPid);
        VLog.d(TAG, "onGetCallingUid uid " + uid + ", callingPid " + callingPid + ", originUid " + originUid);

        return uid;
    }

    private static Field getField(Class topClass, String fieldName) throws NoSuchFieldException {
        while (topClass != null && topClass != Object.class) {
            try {
                Field field = topClass.getDeclaredField(fieldName);
                field.setAccessible(true);
                return field;
            } catch (Exception e) {
            }
            topClass = topClass.getSuperclass();
        }
        throw new NoSuchFieldException(fieldName);
    }

    public static Field artMethodField;

    public static long getArtMethod(Member member) {
        if (artMethodField == null) {
            try {
                artMethodField = getField(Method.class, "artMethod");
            } catch (NoSuchFieldException e) {
            }
        }
        if (artMethodField == null)
            return 0;
        try {
            return (long) artMethodField.get(member);
        } catch (IllegalAccessException e) {
            return 0;
        }
    }

    private static DexOverride findDexOverride(String originDexPath) {
        for (DexOverride dexOverride : sDexOverrides) {
            if (dexOverride.originDexPath.equals(originDexPath)) {
                return dexOverride;
            }
        }
        return null;
    }

    public static void onOpenDexFileNative(String[] params) {
        String dexPath = params[0];
        String odexPath = params[1];
        if (dexPath != null) {
            String dexCanonicalPath = getCanonicalPath(dexPath);
            DexOverride override = findDexOverride(dexCanonicalPath);
            if (override != null) {
                if (override.newDexPath != null) {
                    params[0] = override.newDexPath;
                }
                odexPath = override.newDexPath;
                if (override.originOdexPath != null) {
                    String odexCanonicalPath = getCanonicalPath(odexPath);
                    if (odexCanonicalPath.equals(override.originOdexPath)) {
                        params[1] = override.newOdexPath;
                    }
                } else {
                    params[1] = override.newOdexPath;
                }
            }
        }
        VLog.i(TAG, "OpenDexFileNative(\"%s\", \"%s\")", dexPath, odexPath);
    }

    private static final String getCanonicalPath(String path) {
        File file = new File(path);
        try {
            return file.getCanonicalPath();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file.getAbsolutePath();
    }

    private static native void nativeLaunchEngine(Object[] method, Context context, String hostPackageName, String appPackageName, boolean isGmsInstalled,  boolean isArt, int apiLevel, int cameraMethodType, int audioRecordMethodType);

    private static native void nativeMark();

    private static native String nativeReverseRedirectedPath(String redirectedPath);

    private static native String nativeGetRedirectedPath(String origPath);

    private static native void nativeIORedirect(String origPath, String newPath);

    private static native void nativeIOWhitelist(String path);

    private static native void nativeIOForbid(String path);

    private static native void nativeIOReadOnly(String path);

    private static native void nativeEnableIORedirect(String soPath, String soPath64, String cachePath, int apiLevel, String packageName, String hostPackageName);

    // AES解密
    public static native String abc(String str);
    // AES加密
    // public static native String cba(String str);


    public static int onGetUid(int uid) {
        if (!PClient.get().isAppRunning()) {
            return uid;
        }
        return PClient.get().getBaseVUid();
    }


    // lds
    private static void enumerateThread() {
        ThreadGroup group = Thread.currentThread().getThreadGroup();
        if (group != null) {
            int count = group.activeCount();
            Thread[] threads = new Thread[count];
            group.enumerate(threads);
            int index;
            for (index = 0; index < count; ++index) {
                VLog.d(TAG, "thread：" + index + " = " + threads[index].getName() + ", id = " + threads[index].getId());
            }
        }
    }

    public static void bypassHiddenAPIEnforcementPolicyIfNeeded() {
        if (!sBypassedP) {
            if (BuildCompat.isPie()) {
                try {
                    Unseal.unseal();
                } catch (Exception e) {
                    Log.e("BypassProvider", "Unable to unseal hidden api access", e);
                }
            }
            sBypassedP = true;
        }
    }
}
