package com.hj.assistpro.cmd.proxy;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;

import com.anjlab.android.iab.v3.PurchaseInfo;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.gy.assistpro.R;
import com.hj.assistpro.APMainApp;
import com.hj.assistpro.APRemoteConfig;
import com.hj.assistpro.activity.APMainActivity;
import com.hj.assistpro.bill.APRBillHelper;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APDlgCtrlUtils;
import com.hj.assistpro.utils.APMLog;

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
            String proxyPkgName = APRemoteConfig.getInstance().getString(APContant.proxy_pkgname);
            if (resultCode == ProxyActivity.CMDRESULT.CMDRESULT_PAYVIP_NOINSTALL) {
                APMLog.e(ProxyActivity.TAG, "[handleProxyResult] noinstall:" + proxyPkgName);
                try {
                    APDlgCtrlUtils.showMiddleDialog(APMainApp.getApp().mMainActivity, R.layout.aa_dialog_proxy, new APDlgCtrlUtils.OnViewCallback() {
                        @Override
                        public void callback(AlertDialog dialog, View view) {
                            TextView msg = view.findViewById(R.id.message);
                            Button buttonLeft = view.findViewById(R.id.buttonLeft);
                            Button buttonRight = view.findViewById(R.id.buttonRight);
                            buttonLeft.setOnClickListener(view12 -> {
                                dialog.dismiss();
                                System.exit(0);
                            });
                            buttonRight.setOnClickListener(view1 -> {
                                dialog.dismiss();
                                APCustomUtils.launchAppMarketAction(
                                        APMainApp.getApp(),
                                        proxyPkgName,
                                        "",
                                        "");
                            });
                        }
                    });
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
                        billingListener.onPurchaseSuccessed(productId.replace("custom", "aimassist"));
                    }
                }
            }
        } catch (Exception e) {
            //
        }
    }
}
