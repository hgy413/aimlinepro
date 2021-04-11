package com.lj.aimlinepro.cmd.proxy;

import android.app.Activity;
import android.content.Intent;


import com.anjlab.android.iab.v3.PurchaseInfo;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.activity.APMainActivity;
import com.lj.aimlinepro.bill.APRBillHelper;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;

public class RBillProxy implements APRBillHelper.IBilling {
    private static RBillProxy INSTANCE = null;
    private APRBillHelper.IBillingListener billingListener = null;
    private TransactionDetails mDetails = null; // 模拟一个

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
        ProxyActivity.payVip(false, true, "", new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {
                handleProxyResult(resultCode, resultCode, data);
            }
        });
    }

    @Override
    public void setBillingListener(APRBillHelper.IBillingListener listener) {
        this.billingListener = listener;
    }

    @Override
    public void payVip(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        boolean isFromMain = (activity instanceof APMainActivity);
        String subName = APRemoteConfig.getInstance().getSubsName(isFromMain);
        ProxyActivity.payVip(false, false, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {
                handleProxyResult(resultCode, resultCode, data);
            }
        });
    }

    @Override
    public void payOneTime(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        String subName = APRemoteConfig.getInstance().getString(APContant.premium_onetime_id);
        // 先把安装包流程省掉
        ProxyActivity.payVip(true, false, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {
                handleProxyResult(resultCode, resultCode, data);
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
    public TransactionDetails getTransactionDetails() {
        return mDetails;
    }

    private static final String ret_pinfo = "pinfo";
    private void handleProxyResult(int requestCode, int resultCode, Intent data) {
        try {
            if (resultCode == ProxyActivity.CMDRESULT.CMDRESULT_PAYVIP_NOINSTALL) {
                try {
                    APDlgCtrlUtils.tryShowInstallProxyPkg(APMainApp.getApp().mMainActivity);
                } catch (Exception e) {
                    //
                }
                return;
            }

            if (data == null) {
                if (billingListener != null) {
                    billingListener.onVipCheck(false);
                }
            } else { // 构建一个mDetails
                String responseData = data.getStringExtra(ret_pinfo);
                PurchaseInfo purchaseInfo = new PurchaseInfo(responseData, "");
                mDetails = new TransactionDetails(purchaseInfo);
                APMLog.e(ProxyActivity.TAG, "[handleProxyResult] responseData:" + responseData);
                APMLog.e(ProxyActivity.TAG, "[handleProxyResult] orderId:" + mDetails.orderId + "purchaseToken:" + mDetails.purchaseToken);
                if (billingListener != null) {
                    if (resultCode == ProxyActivity.CMDRESULT.CMDRESULT_PAYVIP_CHECK_IS_VIP) {
                        billingListener.onVipCheck(true);
                    } else {
                        String productId = mDetails.purchaseInfo.purchaseData.productId;
                        billingListener.onPurchaseSuccessed(productId.replace(APContant.PROXY_SUBNAME, "aimassist"));
                    }
                }
            }
        } catch (Exception e) {
            //
        }
    }
}
