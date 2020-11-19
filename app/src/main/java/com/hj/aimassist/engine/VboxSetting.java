package com.hj.aimassist.engine;

import android.content.Intent;

import com.aimexpert.engine.client.core.SettingConfig;
import com.gy.aimassist.BuildConfig;
import com.gy.aimassist.R;

public class VboxSetting extends SettingConfig {

    @Override
    public boolean isRestartForCrash(String packageName) {
        return false;
    }

    @Override
    public String getHostPackageName() {
        return BuildConfig.APPLICATION_ID;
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
            return "aim64";
        } else {
            return "aim";
        }
    }
}
