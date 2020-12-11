package com.aimassist.pro.client.hook.base;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import com.aimassist.pro.client.AAProcess;
import com.aimassist.pro.client.core.SettingConfig;
import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.hook.annotations.LogInvocation;
import com.aimassist.pro.client.ipc.VirtualLocationManager;
import com.aimassist.pro.helper.utils.ComponentUtils;
import com.aimassist.pro.os.VUserHandle;
import com.aimassist.pro.remote.VDeviceConfig;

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
        return AAEngine.get().getHostPkg();
    }

    public static String getAppPkg() {
        return AAProcess.get().getCurrentPackage();
    }

    protected static Context getHostContext() {
        return AAEngine.get().getContext();
    }

    protected static boolean isAppProcess() {
        return AAEngine.get().isVAppProcess();
    }

    protected static boolean isServerProcess() {
        return AAEngine.get().isServerProcess();
    }

    protected static boolean isMainProcess() {
        return AAEngine.get().isMainProcess();
    }

    protected static int getVUid() {
        return AAProcess.get().getVUid();
    }

    public static int getAppUserId() {
        return VUserHandle.getUserId(getVUid());
    }

    protected static int getBaseVUid() {
        return AAProcess.get().getBaseVUid();
    }

    protected static int getRealUid() {
        return AAEngine.get().myUid();
    }

    protected static SettingConfig getConfig() {
        return AAEngine.getConfig();
    }

    protected static VDeviceConfig getDeviceConfig() {
        return AAProcess.get().getDeviceConfig();
    }

    protected static boolean isFakeLocationEnable() {
        return VirtualLocationManager.get().getMode(VUserHandle.myUserId(), AAProcess.get().getCurrentPackage()) != 0;
    }

    public static boolean isVisiblePackage(ApplicationInfo info) {
        return getHostPkg().equals(info.packageName)
                || AAEngine.getConfig().getHostPackageName().equals(info.packageName)
                || ComponentUtils.isSystemApp(info)
                || AAEngine.get().isOutsidePackageVisible(info.packageName);
    }

    public static boolean isVisiblePackage(String packageName) {
        try {
            ApplicationInfo info = AAEngine.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
            return isVisiblePackage(info);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean isHostIntent(Intent intent) {
        ComponentName component = intent.getComponent();
        if (component != null) {
            String pkg = component.getPackageName();
            SettingConfig config = AAEngine.getConfig();
            return pkg.equals(config.getHostPackageName())
                    || config.isHostIntent(intent);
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
        return AAEngine.get().isAppInstalled(pkg);
    }

    protected PackageManager getPM() {
        return AAEngine.getPM();
    }

    @Override
    public String toString() {
        return "Method : " + getMethodName();
    }
}
