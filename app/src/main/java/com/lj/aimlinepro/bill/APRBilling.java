package com.lj.aimlinepro.bill;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.os.IBinder;

import com.android.billingclient.api.BillingClient;
import com.android.billingclient.util.BillingHelper;
import com.android.vending.billing.IInAppBillingService;
import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.TransactionDetails;
import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.activity.APMainActivity;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APReportUtils;
import com.kaopiz.kprogresshud.KProgressHUD;

import org.json.JSONException;
import org.json.JSONObject;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import static com.anjlab.android.iab.v3.Constants.BILLING_RESPONSE_RESULT_OK;
import static com.anjlab.android.iab.v3.Constants.RESPONSE_AUTO_RENEWING;
import static com.anjlab.android.iab.v3.Constants.RESPONSE_CODE;
import static com.anjlab.android.iab.v3.Constants.RESPONSE_PRODUCT_ID;
import static com.anjlab.android.iab.v3.Constants.RESPONSE_PURCHASE_TIME;

// v3支付 https://github.com/anjlab/android-inapp-billing-v3
class APRBilling implements APRBillHelper.IBilling {
    private static final String TAG = "APRBilling";

    private static APRBilling INSTANCE = null;
    public static final String LICENSE_KEY = // aimassist的真实签名
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAq7JPEb4ZbmPFx28VzdhEZHMY/KQe82uM2N2R6ZyRVE1FamXcT/G5FwEgc9PePBCN/nygql9wdYEwtindC9UDclnXXJZ4jCMUi9+gjySF0omYmSwksyj986WoXTiQU0vYKBA+O/qVMA1BPLsHisLswN31A6XWd2kzT93TVO+qO+N/i1rbJfRAGxRj9uq4OVooTarPTqpijUuu5zQtruprH4vzYPFblHuUQc/xUbiecwcX0dKVj2G4Iv3s5XQzbCtUnHHfKVFXDUAbfwtdtk9F2Js/VVPCj7azu9WwDS/AgB7jmKU29eBm/51fjrS9j8H4b02dGf7G72ecg4m/TLuZLwIDAQAB";
    private BillingProcessor bp;
    private boolean readyToPurchase = false;
    private boolean isFromMain = true;
    private APRBillHelper.IBillingListener billingListener = null;
    private ConditionVariable mCondition = new ConditionVariable();

    private IInAppBillingService mService;
    private ServiceConnection mServiceConn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder iBinder) {
            mService = IInAppBillingService.Stub.asInterface(iBinder);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            mService = null;
        }
    };
    public static APRBilling getInstance() {
        if (INSTANCE == null) {
            synchronized (APRBilling.class) {
                if (INSTANCE == null) {
                    INSTANCE = new APRBilling();
                }
            }
        }
        return INSTANCE;
    }

    @Override
    public TransactionDetails getTransactionDetails() {
        try {
            if (bp != null) {
                bp.loadOwnedPurchasesFromGoogle();
                String premium_onetime_id = APRemoteConfig.getInstance().getString(APContant.premium_onetime_id);
                if (bp.isPurchased(premium_onetime_id)) {
                    return bp.getPurchaseTransactionDetails(premium_onetime_id);
                }
                List<String> checkSubsList = APRemoteConfig.getInstance().getCheckSubsList();
                for (String subName : checkSubsList) {
                    if (bp.isSubscribed(subName)) {
                        return bp.getSubscriptionTransactionDetails(subName);
                    }
                }
            }
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
        }
        return null;
    }

    @Override
    public void initBill() {
        if (bp == null) {
            Intent intent = new Intent("com.android.vending.billing.InAppBillingService.BIND");
            intent.setPackage("com.android.vending");
            APMainApp.getApp().bindService(intent, mServiceConn, Context.BIND_AUTO_CREATE);
            bp = new BillingProcessor(APMainApp.getApp(), LICENSE_KEY, null, new BillingProcessor.IBillingHandler() {
                @Override
                public void onProductPurchased(String productId, TransactionDetails details) {
                    if (BuildConfig.DEBUG) {
                        APDlgCtrlUtils.showToast("R2 onProductPurchased: " + productId);
                    }
                    if (billingListener != null) {
                        billingListener.onPurchaseSuccessed(productId);
                    } else {
                        if (BuildConfig.DEBUG) {
                            APDlgCtrlUtils.showToast("R2 onProductPurchased billingListener is null");
                        }
                    }
                    checkVip();
                }

                @Override
                public void onPurchaseHistoryRestored() {
                    for (String sku : bp.listOwnedSubscriptions()) {
                        if (BuildConfig.DEBUG) {
                            APDlgCtrlUtils.showToast("R2 Owned Subscription: " + sku);
                        }

                        if (billingListener != null) {
                            billingListener.onPurchaseSuccessed(sku);
                        } else {
                            if (BuildConfig.DEBUG) {
                                APDlgCtrlUtils.showToast("R2 onPurchaseHistoryRestored billingListener is null");
                            }
                        }
                    }
                    checkVip();
                }

                @Override
                public void onBillingError(int errorCode, Throwable error) {
                    if (BuildConfig.DEBUG) {
                        APDlgCtrlUtils.showToast("R2 onBillingError: " + errorCode);
                    }
                    try {
                        if (null != billingListener) {
                            billingListener.onVipCheck(false);
                        }
                        Bundle bundle = new Bundle();
                        bundle.putString("errorCode",  String.valueOf(errorCode));
                        APReportUtils.getInstance().report(APContant.bill2_setup_failed, bundle);
                    } catch (Exception e) {
                        //
                    }
                }

                @Override
                public void onBillingInitialized() {
                    readyToPurchase = true;
                    mCondition.open();
                    APReportUtils.getInstance().report(APContant.bill2_setup_succeed, null);
                    if (BuildConfig.DEBUG) {
                        APDlgCtrlUtils.showToast("R2 onBillingInitialized");
                    }
                    checkVip();
                }
            });
        }
    }

    @Override
    public void setBillingListener(APRBillHelper.IBillingListener listener) {
        this.billingListener = listener;
    }

    @Override
    public void payVip(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof APMainActivity);
        if (!BillingProcessor.isIabServiceAvailable(activity)) {
            APDlgCtrlUtils.showToast("Google payment environment is not ready");
        }

        if (true == readyToPurchase) {
            payVipInner(activity);
            return;
        }

        // 等5秒
        KProgressHUD kProgressHUD = new KProgressHUD(activity);
        kProgressHUD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                .setDetailsLabel(activity.getString(R.string.waiting_gp_network))
                .setLabel(activity.getString(R.string.wait))
                .setCancellable(true)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        if (!kProgressHUD.isShowing()) {
            kProgressHUD.show();
        }

        final WeakReference weakAct = new WeakReference(activity);
        new Thread(() -> {
            mCondition.block(5000);
            final Activity act = (Activity) weakAct.get();
            if (null != act && !act.isFinishing() && !act.isDestroyed()) {
                act.runOnUiThread(() -> {
                    if (null != kProgressHUD && kProgressHUD.isShowing()) {
                        kProgressHUD.dismiss();
                    }
                    if (true == readyToPurchase) {
                        payVipInner(act);
                    } else {
                        APDlgCtrlUtils.showToast("Google payment environment is not ready");
                    }
                });
            }
        }).start();
    }

    @Override
    public void payOneTime(Activity activity, APRBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof APMainActivity);
        if (!BillingProcessor.isIabServiceAvailable(activity)) {
            APDlgCtrlUtils.showToast("Google payment environment is not ready");
        }

        if (true == readyToPurchase) {
            payOneTimeInner(activity);
            return;
        }

        // 等5秒
        KProgressHUD kProgressHUD = new KProgressHUD(activity);
        kProgressHUD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                .setDetailsLabel(activity.getString(R.string.waiting_gp_network))
                .setLabel(activity.getString(R.string.wait))
                .setCancellable(true)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        if (!kProgressHUD.isShowing()) {
            kProgressHUD.show();
        }

        final WeakReference weakAct = new WeakReference(activity);
        new Thread(() -> {
            mCondition.block(5000);
            final Activity act = (Activity) weakAct.get();
            if (null != act && !act.isFinishing() && !act.isDestroyed()) {
                act.runOnUiThread(() -> {
                    if (null != kProgressHUD && kProgressHUD.isShowing()) {
                        kProgressHUD.dismiss();
                    }
                    if (true == readyToPurchase) {
                        payOneTimeInner(act);
                    } else {
                        APDlgCtrlUtils.showToast("Google payment environment is not ready");
                    }
                });
            }
        }).start();
    }

    @Override
    public void consumeOneTime(Activity activity, APRBillHelper.IBillingListener listener) {
        if (true == readyToPurchase) {
            billingListener = listener;
            bp.consumePurchase(APRemoteConfig.getInstance().getString(APContant.premium_onetime_id));
            checkVip();
        }
    }

    @Override
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        if (bp != null && bp.isInitialized()) {
            return bp.handleActivityResult(requestCode, resultCode, data);
        }
        return false;
    }

    public boolean checkVip() { // 强制检测
        try {
            bp.loadOwnedPurchasesFromGoogle();
            if (bp.isPurchased(APRemoteConfig.getInstance().getString(APContant.premium_onetime_id))) {
                if (BuildConfig.DEBUG) {
                    APDlgCtrlUtils.showToast("R2 checkPermanentVip true");
                }
                if (null != billingListener) {
                    billingListener.onVipCheck(true);
                }
                return true;
            }
            List<String> checkSubsList = APRemoteConfig.getInstance().getCheckSubsList();
            for (String subName: checkSubsList) {
                if (checkIsSub(subName)) {
                    if (BuildConfig.DEBUG) {
                        APDlgCtrlUtils.showToast("R2 checkVip true");
                    }
                    if (null != billingListener) {
                        billingListener.onVipCheck(true);
                    }
                    return true;
                }
            }
        } catch (Exception e) {
            if (null != billingListener) {
                billingListener.onVipCheck(false);
            }
            return false;
        }
        if (null != billingListener) {
            billingListener.onVipCheck(false);
        }
        return false;
    }

    private void payVipInner(Activity activity) {
        bp.subscribe(activity, APRemoteConfig.getInstance().getSubsName(isFromMain));
    }

    private void payOneTimeInner(Activity activity) {
        bp.purchase(activity, APRemoteConfig.getInstance().getString(APContant.premium_onetime_id));
    }

    private boolean checkIsSub(String subName) {
        try {
            // https://developer.android.com/google/play/billing/billing_reference?hl=zh-cn
            Bundle purchases = getPurchases();
            if (bp.isSubscribed(subName)
                    && purchases != null
                    && purchases.getInt(RESPONSE_CODE) == BILLING_RESPONSE_RESULT_OK) {
                ArrayList<String> inAppDataList = purchases.getStringArrayList(BillingHelper.RESPONSE_INAPP_PURCHASE_DATA_LIST);
                if (inAppDataList == null || inAppDataList.size() == 0) {
                    return false;
                }
                long timout = 2592000; // 2592000 为30天， 过期了
                if (subName.equals(APContant.aimassist_year)) {
                    timout = 31536000; // 31536000 为365天， 过期了
                }
                for (int i = 0; i < inAppDataList.size(); i++) {
                    String strInAppData = inAppDataList.get(i);
                    try {
                        JSONObject jSONObject = new JSONObject(strInAppData);
                        if (jSONObject.getString(RESPONSE_PRODUCT_ID).equals(subName)) {
                            if (jSONObject.getBoolean(RESPONSE_AUTO_RENEWING)) { // 自动续订
                                return true;
                            } else if ((System.currentTimeMillis() / 1000) >
                                    (jSONObject.getLong(RESPONSE_PURCHASE_TIME) / 1000) + timout) {
                                return false;
                            } else {
                                return true;
                            }
                        }
                    } catch (JSONException e) {
                        APMLog.e(TAG, e.toString());
                    }
                }
            }
        } catch (Throwable e) {
            APMLog.e(TAG, e.toString());
            return bp.isSubscribed(subName);
        }
        return false;
    }

    public Bundle getPurchases() {
        if (!bp.isInitialized()) {
            return null;
        }
        try {
            return mService.getPurchases(3, APMainApp.getApp().getPackageName(), BillingClient.SkuType.SUBS, null);
        } catch (Exception e) {
            APMLog.e(TAG, e.toString());
            return null;
        }
    }
}
