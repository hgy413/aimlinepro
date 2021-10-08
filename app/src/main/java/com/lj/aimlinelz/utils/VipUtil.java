package com.lj.aimlinelz.utils;

import com.aimline.pro.BuildConfig;
import com.lj.aimlinelz.MainApp;

import es.dmoral.toasty.Toasty;
import np.annotation.NPVMP;

@NPVMP
public class VipUtil {
    public static final String reward0_status = "rewardyy_status";

    public static boolean isPay() {
        return MMKVUtils.getBoolean(reward0_status, false);
    }

    public static void setPay(boolean isPay) {
        if (BuildConfig.DEBUG) {
            Toasty.success(MainApp.getApp(),"setPay:" + isPay).show();
        }
        MMKVUtils.putBoolean(reward0_status, isPay);
    }
}
