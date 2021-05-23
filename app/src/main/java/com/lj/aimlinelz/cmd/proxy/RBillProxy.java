package com.lj.aimlinelz.cmd.proxy;

import android.app.Activity;
import android.content.Intent;


import com.anjlab.android.iab.v3.PurchaseInfo;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;

public class RBillProxy implements RBillHelper.IBilling {
    private static RBillProxy INSTANCE = null;
    private RBillHelper.IBillingListener billingListener = null;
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
    public void setBillingListener(RBillHelper.IBillingListener listener) {
        this.billingListener = listener;
    }

    @Override
    public void payVip(Activity activity, RBillHelper.IBillingListener listener) {
        billingListener = listener;
        boolean isFromMain = (activity instanceof ALMainActivity);
        String subName = RemoteConfig.getInstance().getSubsName(isFromMain);
        ProxyActivity.payVip(false, false, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {
                handleProxyResult(resultCode, resultCode, data);
            }
        });
    }

    @Override
    public void payOneTime(Activity activity, RBillHelper.IBillingListener listener) {
        billingListener = listener;
        String subName = RemoteConfig.getInstance().getString(Contants.premium_onetime_id);
        // 先把安装包流程省掉
        ProxyActivity.payVip(true, false, subName, new IActivityResult.Stub() {
            @Override
            public void onResult(int requestCode, int resultCode, Intent data) {
                handleProxyResult(resultCode, resultCode, data);
            }
        });
    }

    @Override
    public void consumeOneTime(Activity activity, RBillHelper.IBillingListener listener) {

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
                    DlgCtrlUtils.tryShowInstallProxyPkg(MainApp.getApp().mMainActivity, false);
                } catch (Exception e) {
                    //
                }
                return;
            }

            if (resultCode == ProxyActivity.CMDRESULT.CMDRESULT_PAYVIP_NEEDUPDATE) {
                try {
                    DlgCtrlUtils.tryShowInstallProxyPkg(MainApp.getApp().mMainActivity, true);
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
                MLog.e(ProxyActivity.TAG, "[handleProxyResult] responseData:" + responseData);
                MLog.e(ProxyActivity.TAG, "[handleProxyResult] orderId:" + mDetails.orderId + "purchaseToken:" + mDetails.purchaseToken);
                if (billingListener != null) {
                    if (resultCode == ProxyActivity.CMDRESULT.CMDRESULT_PAYVIP_CHECK_IS_VIP) {
                        billingListener.onVipCheck(true);
                    } else {
                        String productId = mDetails.purchaseInfo.purchaseData.productId;
                        billingListener.onPurchaseSuccessed(productId.replace(Contants.PROXY_SUBNAME, "aimlinely"));
                    }
                }
            }
        } catch (Exception e) {
            //
        }
    }
}
