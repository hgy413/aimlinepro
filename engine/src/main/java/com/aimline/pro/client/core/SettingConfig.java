package com.aimline.pro.client.core;

import android.content.Intent;

import com.aimline.pro.R;

/**
 *
 */
public abstract class SettingConfig {

    public abstract String getHostPackageName();

    public abstract String getLibName(boolean bit64); // my

    public abstract String get32bitEnginePackageName();

    public String getBinderProviderAuthority() {
        return getHostPackageName() + ".virtual.service.BinderProvider";
    }

    public String get32bitHelperAuthority() {
        return get32bitEnginePackageName() + ".virtual.service.32bitplugin_helper";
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

    public boolean isUseRealDataDir(String packageName) {
        return false;
    }

    /**
     *
     * 当app请求回到桌面时调用此方法
     *
     * @return intent or null
     */
    public Intent onHandleLauncherIntent(Intent originIntent) {
        return null;
    }

    public enum AppLibConfig {
        UseRealLib,
        UseOwnLib,
    }

    public AppLibConfig getAppLibConfig(String packageName) {
        return AppLibConfig.UseRealLib;
    }

    public boolean isAllowServiceStartForeground() {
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

    public boolean isHostIntent() {
        return false;
    }

    public int getNotificationTitleResId() {
        return R.string.notify_title;
    }

    public int getNotificationContentResId() {
        return R.string.notify_desc;
    }

    public int getNotificationExitResId() {
        return R.drawable.notify_close;
    }

    public boolean isKeepAlive() { // 4.0.2
        return true;
    }

    /**
     * 是否禁止悬浮窗
     */
    public boolean isDisableDrawOverlays(String packageName){
        return false;
    }

    public static class FakeWifiStatus {

        public static String DEFAULT_BSSID = "66:55:44:33:22:11";
        public static String DEFAULT_MAC = "11:22:33:44:55:66";
        public static String DEFAULT_SSID = "VA_SSID";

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

}
