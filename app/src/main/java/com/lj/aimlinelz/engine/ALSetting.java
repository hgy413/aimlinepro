package com.lj.aimlinelz.engine;

import com.aimline.pro.client.core.SettingConfig;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.R;

public class ALSetting extends SettingConfig {

    @Override
    public AppLibConfig getAppLibConfig(String packageName) {
        return AppLibConfig.UseRealLib;
    }

    @Override
    public String getHostPackageName() {
        //return BuildConfig.APPLICATION_ID;
        return MainApp.getApp().getPackageName(); // 这里不能使用BuildConfig.APPLICATION_ID，因为会被写成一个固定字符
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
    public boolean isAllowCreateShortcut() {
        return false;
    }

    @Override
    public String getLibName(boolean bit64) {
        if (bit64) {
            return "alpro64";
        } else {
            return "alpro";
        }
    }

    @Override
    public String get32bitEnginePackageName() {
        return "com.lj.aimlinepro32";
    }


    @Override
    public int getNotificationTitleResId() {
        return R.string.notificaiton_title;
    }

    @Override
    public int getNotificationContentResId() {
        return R.string.notification_subtitle;
    }
}
