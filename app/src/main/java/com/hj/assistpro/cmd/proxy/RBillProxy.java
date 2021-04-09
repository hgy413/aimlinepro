package com.hj.assistpro.cmd.proxy;

import android.app.Activity;
import android.content.Intent;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.hj.assistpro.APRemoteConfig;
import com.hj.assistpro.activity.APMainActivity;
import com.hj.assistpro.bill.APRBillHelper;
import com.hj.assistpro.utils.APContant;

public class RBillProxy implements APRBillHelper.IBilling {
    private static RBillProxy INSTANCE = null;
    private APRBillHelper.IBillingListener billingListener = null;
    private boolean isFromMain = true;

    public static RBillProxy getInstance() {
        if (INSTANCE == null) {
            synchronized (RBillProxy.class) {
                if (INSTANCE == null) {
                    INSTANCE = new RBillProxy();
                }
            }
        }
        return INSTANCE;
    }


    @Override
    public void initBill() {

    }

    @Override
    public void setBillingListener(APRBillHelper.IBillingListener listener) {
        this.billingListener = listener;
    }

    @Override
    public void payVip(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof APMainActivity);
        String subName = APRemoteConfig.getInstance().getSubsName(isFromMain);
        // 先把安装包流程省掉
        ProxyActivity.payVip(isFromMain, false, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {

            }
        });
    }

    @Override
    public void payOneTime(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof APMainActivity);
        String subName = APRemoteConfig.getInstance().getString(APContant.premium_onetime_id);
        // 先把安装包流程省掉
        ProxyActivity.payVip(isFromMain, true, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {

            }
        });
    }

    @Override
    public void consumeOneTime(Activity activity, APRBillHelper.IBillingListener listener) {

    }

    @Override
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        return false;
    }

    @Override
    public BillingProcessor getBP() {
        return null;
    }
}
