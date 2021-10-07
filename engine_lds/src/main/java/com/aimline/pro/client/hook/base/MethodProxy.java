package com.aimline.pro.client.hook.base;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.ad.AdProxyManager;
import com.aimline.pro.client.core.SettingConfig;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.hook.annotations.LogInvocation;
import com.aimline.pro.client.ipc.VirtualLocationManager;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.VDeviceConfig;
import com.aimline.pro.server.pm.PackageSetting;

import java.lang.reflect.Method;

/**
 *
 */
public abstract class MethodProxy {

    private boolean enable = true;
    private LogInvocation.Condition mInvocationLoggingCondition = LogInvocation.Condition.NEVER; // Inherit

    public MethodProxy() {
        LogInvocation loggingAnnotation = getClass().getAnnotation(LogInvocation.class);
        if (loggingAnnotation != null) {
            this.mInvocationLoggingCondition = loggingAnnotation.value();
        }
    }

    public static String getHostPkg() {
        return PCore.get().getHostPkg();
    }

    public static String getAppPkg() {
        return PClient.get().getCurrentPackage();
    }

    protected static Context getHostContext() {
        return PCore.get().getContext();
    }

    protected static boolean isAppProcess() {
        return PCore.get().isVAppProcess();
    }

    protected static boolean isServerProcess() {
        return PCore.get().isServerProcess();
    }

    protected static boolean isMainProcess() {
        return PCore.get().isMainProcess();
    }

    protected static int getVUid() {
        return PClient.get().getVUid();
    }

    public static int getAppUserId() {
        return VUserHandle.getUserId(getVUid());
    }

    public static int getRealUserId() { // lds
        return VUserHandle.realUserId();
    }

    protected static int getBaseVUid() {
        return PClient.get().getBaseVUid();
    }

    protected static int getRealUid() {
        return PCore.get().myUid();
    }

    protected static SettingConfig getConfig() {
        return PCore.getConfig();
    }

    protected static VDeviceConfig getDeviceConfig() {
        return PClient.get().getDeviceConfig();
    }

    protected static boolean isFakeLocationEnable() {
        return VirtualLocationManager.get().getMode(VUserHandle.myUserId(), PClient.get().getCurrentPackage()) != 0;
    }

    public static boolean isVisiblePackage(ApplicationInfo info) { // lds
        return AdProxyManager.get().isInited() ? true :
                (getHostPkg().equals(info.packageName))
                        || (ComponentUtils.isSystemApp(info))
                        || (PCore.get().isOutsidePackageVisible(info.packageName))
                        || (info.packageName.startsWith("com.android."));
    }

    public static boolean isVisiblePackage(String packageName) {
        try {
            ApplicationInfo info = PCore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
            return isVisiblePackage(info);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static void replacUserId(Object[] args) { // lds
        if (args == null) {
            return;
        }
        int realId = getRealUserId();
        for (int i = 0;i < args.length; i++) {
            Object o = args[i];
            if (o instanceof Integer) {
                if(((Integer)args[i]) != realId) {
                    args[i] = realId;
                }
                return;
            }
        }
    }

    public static void replaceUidAndPackage(Object[] args, int pkgIndex) { // lds
        args[pkgIndex] = PCore.get().getHostPkg();
        int uidIndex = pkgIndex - 1;
        if (args[pkgIndex - 1] instanceof Integer) {
            args[uidIndex] = PCore.get().myUid();
        }
    }

    public static boolean isHostIntent(Intent intent) {
        ComponentName component = intent.getComponent();
        if (component != null) {
            String pkg = component.getPackageName();
            SettingConfig config = PCore.getConfig();
            return pkg.equals(config.getHostPackageName())
                    || pkg.equals(config.get32bitEnginePackageName()); // lds
        }
        return false;
    }

    public abstract String getMethodName();

    public boolean beforeCall(Object who, Method method, Object... args) {
        return true;
    }

    public Object call(Object who, Method method, Object... args) throws Throwable {
        return method.invoke(who, args);
    }

    public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
        return result;
    }

    public boolean isEnable() {
        return enable;
    }

    public void setEnable(boolean enable) {
        this.enable = enable;
    }

    public LogInvocation.Condition getInvocationLoggingCondition() {
        return mInvocationLoggingCondition;
    }

    public void setInvocationloggingCondition(LogInvocation.Condition invocationLoggingCondition) {
        mInvocationLoggingCondition = invocationLoggingCondition;
    }

    public boolean isAppPkg(String pkg) {
        return PCore.get().isAppInstalled(pkg);
    }

    protected PackageManager getPM() {
        return PCore.getPM();
    }

    @Override
    public String toString() {
        return "Method : " + getMethodName();
    }

    // lds
    public static boolean isFaceBookFilter(String packageName) {
        if (("com.facebook.katana".equals(packageName))
                || ("com.facebook.lite".equals(packageName))
                || ("com.facebook.orca".equals(packageName))
                || ("com.facebook.mlite".equals(packageName))) {
            PackageSetting setting = PCore.get().getPkgSetting(packageName);
            if (setting != null && (setting.is32Bit) && !PCore.get().is32BitEngineInstalled()) {
                return false;
            }

            if (setting != null
                    && (VirtualRuntime.is64bit())
                    && setting.flag == PackageSetting.FLAG_RUN_32BIT && !setting.is32Bit) {
                return false;
            }

            if (!VirtualRuntime.is64bit()) { // 4.0.2
                return PCore.get().isVPkgEnable(packageName);
            }
        }

        // 4.0.2
        String appName = PClient.get().getCurrentPackage();
        if ((TextUtils.equals(appName, "com.whatsapp.w4b"))
                && (TextUtils.equals(packageName, GmsSupport.GMS_PKG))) {
            PackageSetting ps = PCore.get().getPkgSetting(appName);
            return ps == null || !ps.is32Bit ? true : false;
        }

        return true;
    }

    // lds
    public static boolean isHostOrOutSideVisiblePackage(String packageName) {
        return getHostPkg().equals(packageName)
                || PCore.get().isOutsidePackageVisible(packageName);
    }
}
