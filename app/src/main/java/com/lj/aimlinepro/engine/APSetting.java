package com.lj.aimlinepro.engine;

import android.content.Intent;

import com.aimline.pro.client.core.SettingConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.APMainApp;

public class APSetting extends SettingConfig {

    @Override
    public String getHostPackageName() {
        //return BuildConfig.APPLICATION_ID;
        return APMainApp.getApp().getPackageName(); // 这里不能使用BuildConfig.APPLICATION_ID，因为会被写成一个固定字符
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
    public boolean isAllowCreateShortcut() {
        return false;
    }

    @Override
    public String getLibName(boolean bit64) {
        if (bit64) {
            return "aepro64";
        } else {
            return "aepro";
        }
    }

    @Override
    public String get32bitEnginePackageName() {
        return "com.lj.aimlinepro32";
    }
}
