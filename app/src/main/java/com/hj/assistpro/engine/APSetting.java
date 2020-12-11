package com.hj.assistpro.engine;

import android.content.Intent;

import com.aimassist.pro.client.core.SettingConfig;
import com.gy.assistpro.R;
import com.hj.assistpro.APMainApp;

public class APSetting extends SettingConfig {

    @Override
    public boolean isRestartForCrash(String packageName) {
        return false;
    }

    @Override
    public String getHostPackageName() {
        //return BuildConfig.APPLICATION_ID;
        return APMainApp.getApp().getPackageName(); // 这里不能使用BuildConfig.APPLICATION_ID，因为会被写成一个固定字符
    }

    @Override
    public int getNotificationContentResId() {
        return R.string.notification_content_title;
    }

    @Override
    public boolean isEnableIORedirect() {
        return true;
    }

    @Override
    public boolean isUseRealDataDir(String packageName) {
        return false;
    }

    @Override
    public AppLibConfig getAppLibConfig(String packageName) {
        return AppLibConfig.UseOwnLib;
    }

    @Override
    public int getNotificationIconResId() {
        return R.mipmap.ic_launcher;
    }

    @Override
    public int getNotificationTitleResId() {
        return R.string.notification_content_title;
    }

    @Override
    public boolean isAllowCreateShortcut() {
        return false;
    }

    @Override
    public boolean isHostIntent(Intent intent) {
        return intent.getData() != null && "market" == intent.getData().getScheme();
    }

    @Override
    public String getLibName(boolean bit64) {
        if (bit64) {
            return "aepro64";
        } else {
            return "aepro";
        }
    }
}
