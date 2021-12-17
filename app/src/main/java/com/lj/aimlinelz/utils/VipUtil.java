package com.lj.aimlinelz.utils;

import com.aimline.pro.BuildConfig;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.data.ALDataBase;

import es.dmoral.toasty.Toasty;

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

    public static void setVipState(boolean isVip) {
        if (!MainApp.getApp().isMainApp()) {
            isVip = true;
            MLog.e("rp", "setVipState force is true");
        }
        VipUtil.setPay(isVip);
        MMKVUtils.putBoolean(Contants.bank_shot, isVip);
        MMKVUtils.putBoolean(Contants.three_lines, isVip); // 默认开启三线
        MainApp.getApp().mAppState.mIsVip = isVip;
        MainApp.getApp().mAppState.mIsSupportRefect = isVip;
        MainApp.getApp().mAppState.mIsSupportThreeLines = isVip; // 默认开启三线
        MMKVUtils.putBoolean(Contants.lengthen_trackline, true);
        MainApp.getApp().mAppState.mIsEnableTraceline = true;
        MainApp.getApp().mAppState.mIsSupportThreeLines = CustomUtils.isEnableThreeLines(); // 原来开启就开启，不受vip强设置
        if (isVip) {
            CustomUtils.setGuideLineStyle(Contants.normal);
        } else {
            CustomUtils.setGuideLineStyle(Contants.thin);
        }
        CustomUtils.updateGuideLineStyleAndState(isVip);
        if (isVip) { // 仅在VIP时，才尝试拉取数据库内容
            ALDataBase.getInstance().init();
        }
        try {
            if (MainApp.getApp().mMainActivity != null) {
                MainApp.getApp().mMainActivity.reflashUI();
            }
        } catch (Throwable e) {
            //
        }
    }

    public static synchronized void InitBilling() {
        RBillHelper.IBillingListener listener = new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (com.lj.aimlinelz.BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                setVipState(true);
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        };
        RBillHelper.getBill().setBillingListener(listener);
        RBillHelper.getBill().initBill();
    }
}
