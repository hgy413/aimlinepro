package com.aimexpert.engine.client.core;

import android.content.Intent;

import java.util.HashSet;

public abstract class SettingConfig {
    private final HashSet<String> mNeedGmsList = new HashSet<>();
    private final HashSet<String> mNeedFBList = new HashSet<>();

    protected SettingConfig() {
        mNeedGmsList.add("com.snapchat.android");
        mNeedGmsList.add("com.google.android.youtube");
        mNeedGmsList.add("com.google.android.gm");
        mNeedGmsList.add("com.google.android.apps.plus");
        mNeedGmsList.add("com.riseup.game");
        mNeedGmsList.add("com.supercell.clashofclans");
        mNeedGmsList.add("com.supercell.clashroyale");

        //
        mNeedFBList.add("com.facebook.orca");
    }

    public enum AppLibConfig {
        UseRealLib,
        UseOwnLib,
    }

    public static class FakeWifiStatus {
        static String DEFAULT_BSSID = "66:55:44:33:22:11";
        static String DEFAULT_MAC = "11:22:33:44:55:66";
        static String DEFAULT_SSID = "VA_SSID";

        public String getSSID() {
            return DEFAULT_SSID;
        }
        public String getBSSID() {
            return DEFAULT_BSSID;
        }
        public String getMAC() {
            return DEFAULT_MAC;
        }
    }

    public abstract String getHostPackageName();

    public abstract String getLibName(boolean bit64);

    public abstract int getNotificationIconResId();

    public abstract int getNotificationTitleResId();

    public abstract int getNotificationContentResId();

    public String getBinderProviderAuthority() {
        return getHostPackageName() + ".virtual.service.BinderProvider";
    }

    public String get32bitHelperAuthority() {
        return getHostPackageName() + ".virtual.service.32bit_helper";
    }

    public String getProxyFileContentProviderAuthority() {
        return getHostPackageName() + ".virtual.fileprovider";
    }

    public boolean isEnableIORedirect() {
        return true;
    }

    public boolean isAllowCreateShortcut() {
        return true;
    }

    public boolean isRestartForCrash(String packageName) {
        return false;
    }

    public boolean isUseRealDataDir(String packageName) {
        return false;
    }

    public boolean isUseRealLibDir(String packageName) {
        return false;
    }

    // 当app请求回到桌面时调用此方法
    public Intent onHandleLauncherIntent(Intent originIntent) {
        return null;
    }

    public AppLibConfig getAppLibConfig(String packageName) {
        return AppLibConfig.UseRealLib;
    }

    public boolean isAllowServiceStartForeground() {
        return false;
    }

    public boolean isAllowServiceStartKeepAlive() {
        return false;
    }

    public boolean isEnableAppFileSystemIsolation() {
        return false;
    }

    public boolean isHideForegroundNotification() {
        return false;
    }

    public FakeWifiStatus getFakeWifiStatus() {
        return null;
    }

    public boolean isHostIntent(Intent intent) {
        return false;
    }

    // 是否禁止悬浮窗
    public boolean isDisableDrawOverlays(String packageName){
        return false;
    }

    public boolean isGmsEnable(String pkg) {
        boolean isEnable =  mNeedGmsList.contains(pkg);
        return isEnable;
    }

    public void addGmsEnablePackage(String pkg) {
        mNeedGmsList.add(pkg);
    }

    public boolean isFBEnable(String pkg) {
        boolean isEnable =  mNeedFBList.contains(pkg);
        return isEnable;
    }

    public void addFBEnablePackage(String pkg) {
        mNeedFBList.add(pkg);
    }
}
