package com.lj.aimlinelz.bill;

import android.app.Activity;
import android.content.Intent;
import android.os.ConditionVariable;
import android.text.TextUtils;

import com.anjlab.android.iab.v3.BillingProcessor;
import com.anjlab.android.iab.v3.PurchaseInfo;
import com.google.firebase.functions.FirebaseFunctions;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.lj.aimlinelz.BuildConfig;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MD5Utils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.lang.ref.WeakReference;
import java.util.HashMap;
import java.util.List;


// v3支付 https://github.com/anjlab/android-inapp-billing-v3
public class RBilling implements RBillHelper.IBilling {
    private static final String TAG = "APRBilling";

    private static RBilling INSTANCE = null;
    public static final String LICENSE_KEY = // aimlinely的真实签名
            "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAgVUWVTvArP/ZhnTANrdQXKa0OG1IAKQtUawHckKDktT8" +
                    "c9DAmGmVuYGTz6uFEPRW6RiRrY7N07UJ6YQvlL8hDURz2BIeceBU/B/FJn1l526oxJigui9qeIp8hxOuY" +
                    "VDptpWWy5LT9qxI4xEsOdepwtEXlAGckqtwFI38sbYjckHB9W9qOnBPF8mxxqe3SnBu1Ah6rwBjMd4RWpHXTMR0YxWi14+Bt0LUwUpXK59Hp7l" +
                    "yswjgBfjZuPYfmBRYj0FTlUxYOTimxpZrc3m+p72mLW8tF6nlz4SUVmrxc4agFz0gjduUB4y31gR3jqIqPLtFX1QoV6PDPopG51TRBGI0BwIDAQAB";
    private BillingProcessor bp;
    private boolean readyToPurchase = false;
    private boolean isFromMain = true;
    private RBillHelper.IBillingListener appbillingListener = null;
    private RBillHelper.IBillingListener tempbillingListener = null;
    private ConditionVariable mCondition = new ConditionVariable();
    private static PurchaseInfo mDetails = null; // 模拟一个

    public static RBilling getInstance() {
        if (INSTANCE == null) {
            synchronized (RBilling.class) {
                if (INSTANCE == null) {
                    INSTANCE = new RBilling();
                }
            }
        }
        return INSTANCE;
    }

    @Override
    public void initBill() {
        String strSave = MMKVUtils.getString(Contants.premium_local_order_data, "");
        if (!TextUtils.isEmpty(strSave) && RemoteConfig.getInstance().getBoolean(Contants.gapi_ischeck)) {
            try {
                HashMap<String, String> requestData = new Gson().fromJson(strSave, new TypeToken<HashMap<String, String>>() {
                }.getType());
                verifyProduct(requestData, new RBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        if (!isVip) {
                            if (mIsInternelError && mIsInternelErrorTryCount > 0) {
                                mIsInternelError = false;
                                mIsInternelErrorTryCount--;
                                MainApp.getApp().postDelayed(() -> initBill(), 5000L); // 不清空本地，5秒后再走一次原流程
                            } else {
                                MMKVUtils.putString(Contants.premium_local_order_data, "");
                                MainApp.getApp().postDelayed(() -> initBillInner(), 2000L);
                            }
                        }
                    }
                }, appbillingListener);
            } catch (Throwable e) {
                MMKVUtils.putString(Contants.premium_local_order_data, "");
                initBillInner();
            }
        } else {
            initBillInner();
        }
    }

    private void initBillInner() {
        if (bp == null) {
            bp = new BillingProcessor(MainApp.getApp(), LICENSE_KEY, null, new BillingProcessor.IBillingHandler() {
                @Override
                public void onProductPurchased(String productId, PurchaseInfo details) {
                    checkVipByGAPI();
                }

                @Override
                public void onPurchaseHistoryRestored() {
                    checkVipByGAPI();
                }

                @Override
                public void onBillingError(int errorCode, Throwable error) {
                    if (BuildConfig.DEBUG) {
                        DlgCtrlUtils.showToast("R2 onBillingError: " + errorCode);
                    }
                }

                @Override
                public void onBillingInitialized() {
                    readyToPurchase = true;
                    mCondition.open();
                    checkVipByGAPI();
                }
            });
        }
    }

    @Override
    public void setBillingListener(RBillHelper.IBillingListener listener) {
        this.appbillingListener = listener;
    }

    @Override
    public void payVip(Activity activity, RBillHelper.IBillingListener listener) {
        tempbillingListener = listener;
        isFromMain = (activity instanceof ALMainActivity);
        if (!BillingProcessor.isIabServiceAvailable(activity)) {
            DlgCtrlUtils.showToast("Google payment environment is not ready");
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
                        DlgCtrlUtils.showToast("Google payment environment is not ready");
                    }
                });
            }
        }).start();
    }

    @Override
    public void payOneTime(Activity activity, RBillHelper.IBillingListener listener) {
        tempbillingListener = listener;
        isFromMain = (activity instanceof ALMainActivity);
        if (!BillingProcessor.isIabServiceAvailable(activity)) {
            DlgCtrlUtils.showToast("Google payment environment is not ready");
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
                        DlgCtrlUtils.showToast("Google payment environment is not ready");
                    }
                });
            }
        }).start();
    }

    @Override
    public void consumeOneTime(Activity activity, RBillHelper.IBillingListener listener) {
        if (true == readyToPurchase) {
            appbillingListener = listener;
            bp.consumePurchaseAsync(RemoteConfig.getInstance().getString(Contants.premium_onetime_id), null);
            checkVipByGAPI();
        }
    }

    private void payVipInner(Activity activity) {
        bp.subscribe(activity, RemoteConfig.getInstance().getSubsName(isFromMain));
    }

    private void payOneTimeInner(Activity activity) {
        bp.purchase(activity, RemoteConfig.getInstance().getString(Contants.premium_onetime_id));
    }

    private void checkVipByGAPI() {
        mDetails = getVipInfo();
        if (mDetails == null) {
            if (appbillingListener != null) {
                appbillingListener.onVipCheck(false);
            }
            if (tempbillingListener != null) {
                tempbillingListener.onVipCheck(false);
            }
        } else {
            if (tempbillingListener != null) {
                tempbillingListener.onPurchaseSuccessed("xxx"); // RBillProxy会随便先返回一个值，让这个界面先关掉，然后走GAPI查询
            }
            if (RemoteConfig.getInstance().getBoolean(Contants.gapi_ischeck)) {
                verifyProduct(mDetails, tempbillingListener, appbillingListener);
            } else {
                ALDataBase.getInstance().mVipToken = MD5Utils.getMD5String(mDetails.purchaseData.purchaseToken);

                // 生成premium_local_order_data，不然database会有校验
                boolean isSub = true;
                if (mDetails.purchaseData.productId.equalsIgnoreCase(RemoteConfig.getInstance().getString(Contants.premium_onetime_id))) {
                    MLog.e(TAG, "isSub = false");
                    isSub = false;
                }
                HashMap<String, String> requestData = new HashMap<>();
                requestData.put("sku_id", mDetails.purchaseData.productId);
                requestData.put("purchase_token", mDetails.purchaseData.purchaseToken);
                requestData.put("package_name", Contants.MAIN_PKGNAME); // 这里使用主包名字，不是代理包了
                requestData.put("is_sub", isSub ? "true" : "false");
                String strSave = new Gson().toJson(requestData);
                MMKVUtils.putString(Contants.premium_local_order_data, strSave);

                if (appbillingListener != null) {
                    appbillingListener.onVipCheck(true);
                }
                if (tempbillingListener != null) {
                    tempbillingListener.onVipCheck(true);
                }
            }
        }
    }

    // 订阅状态 ： https://developer.android.google.cn/google/play/billing/subscriptions?hl=zh-cn
    // https://developers.google.com/android-publisher/api-ref/rest/v3/purchases.subscriptions
    public static void verifyProduct(PurchaseInfo details, RBillHelper.IBillingListener tempbillingListener, RBillHelper.IBillingListener appbillingListener) {
        try {
            mDetails = details;
            if (mDetails != null) {
                boolean isSub = true;
                if (mDetails.purchaseData.productId.equalsIgnoreCase(RemoteConfig.getInstance().getString(Contants.premium_onetime_id))) {
                    MLog.e(TAG, "isSub = false");
                    isSub = false;
                }

                HashMap<String, String> requestData = new HashMap<>();
                requestData.put("sku_id", mDetails.purchaseData.productId);
                requestData.put("purchase_token", mDetails.purchaseData.purchaseToken);
                requestData.put("package_name", Contants.MAIN_PKGNAME); // 这里使用主包名字，不是代理包了
                requestData.put("is_sub", isSub ? "true" : "false");
                verifyProduct(requestData, tempbillingListener, appbillingListener);
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
            if (appbillingListener != null) {
                appbillingListener.onVipCheck(false);
            }
            if (tempbillingListener != null) {
                tempbillingListener.onVipCheck(false);
            }
        }
    }

    public static boolean mIsInternelError = false;
    public static int mIsInternelErrorTryCount = 2;

    public static void verifyProduct(HashMap<String, String> requestData, RBillHelper.IBillingListener tempbillingListener, RBillHelper.IBillingListener appbillingListener) {
        try {
            if (!requestData.containsKey("sku_id")
                    || !requestData.containsKey("purchase_token")
                    || !requestData.containsKey("package_name")
                    || !requestData.containsKey("is_sub")) {
                if (appbillingListener != null) {
                    appbillingListener.onVipCheck(false);
                }
                if (tempbillingListener != null) {
                    tempbillingListener.onVipCheck(false);
                }
                return;
            }

            boolean isSub = requestData.get("is_sub").equalsIgnoreCase("true");
            FirebaseFunctions firebaseFunctions = FirebaseFunctions.getInstance();
            KProgressHUD kProgressHUD = null;
            if (MainApp.getApp().mMainActivity != null) {
                Activity activity = MainApp.getApp().mMainActivity;
                kProgressHUD = new KProgressHUD(activity);
                kProgressHUD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                        .setDetailsLabel(activity.getString(R.string.waiting_gp_check))
                        .setLabel(activity.getString(R.string.wait))
                        .setCancellable(false);
                kProgressHUD.show();
            }
            KProgressHUD finalKProgressHUD = kProgressHUD;
            boolean finalIsSub = isSub;
            new Thread(() -> {
                try {
                    firebaseFunctions
                            .getHttpsCallable(finalIsSub ? "verifySubscription" : "verifyInApp")
                            .call(requestData).continueWith(task -> {
                        int status = 0;
                        try {
                            if (null != finalKProgressHUD && finalKProgressHUD.isShowing()) {
                                finalKProgressHUD.dismiss();
                            }
                            HashMap<String, Object> result = (HashMap) task.getResult().getData();
                            status = (Integer) result.get("status");
                            int paymentState = -1;
                            if (status == 200) {
                                MainApp.getApp().mOrderMap = (HashMap<String, Object>) result.get("data");
                                if (finalIsSub) {
                                    if (MainApp.getApp().mOrderMap.containsKey("paymentState")) { // 过期或取消的订阅也不会包含这个值
                                        paymentState = (Integer) MainApp.getApp().mOrderMap.get("paymentState");
                                    }
                                    // 按 https://developer.android.google.cn/google/play/billing/subscriptions?hl=zh-cn
                                    // 解释，如果是暂停状态，paymentState也是1
                                    String key_expiryTimeMillis = "expiryTimeMillis";
                                    if (MainApp.getApp().mOrderMap.containsKey(key_expiryTimeMillis)) {
                                        Long expiryTimeMillis = Long.valueOf((String) MainApp.getApp().mOrderMap.get(key_expiryTimeMillis));
                                        if (expiryTimeMillis < System.currentTimeMillis()) {
                                            paymentState = -1; // 暂停状态
                                        }
                                        MLog.e(TAG, "expiryTimeMillis:" + expiryTimeMillis + " currentTimeMillis:" + System.currentTimeMillis());
                                    }
                                } else {
                                    String key_purchaseState = "purchaseState";
                                    String key_consumptionState = "consumptionState";
                                    if (MainApp.getApp().mOrderMap.containsKey(key_purchaseState) && MainApp.getApp().mOrderMap.containsKey(key_consumptionState)) {
                                        int purchaseState = (int) MainApp.getApp().mOrderMap.get(key_purchaseState);
                                        int consumptionState = (int) MainApp.getApp().mOrderMap.get(key_consumptionState);
                                        if (purchaseState == 0 && consumptionState == 0) { // 已支付，并且未被消耗
                                            paymentState = 1; // 永久vip
                                        }
                                    }
                                }

                                if (paymentState == 1) {
                                    ALDataBase.getInstance().mVipToken = MD5Utils.getMD5String(requestData.get("purchase_token"));
                                    if (MainApp.getApp().mOrderMap.containsKey("orderId")) {
                                        ALDataBase.getInstance().mVipOrderId = (String) MainApp.getApp().mOrderMap.get("orderId");
                                    } else {
                                        String tempOrderId = "rcode_" + MD5Utils.getMD5String(ALDataBase.getInstance().mVipToken);
                                        MainApp.getApp().mOrderMap.put("orderId", tempOrderId);
                                        ALDataBase.getInstance().mVipOrderId = tempOrderId;
                                    }
                                    String strSave = new Gson().toJson(requestData);
                                    MMKVUtils.putString(Contants.premium_local_order_data, strSave);
                                }
                                MLog.e(TAG, "dataMap:" + MainApp.getApp().mOrderMap.toString());
                            }
                            MLog.e(TAG, "status:" + status);

                            if (appbillingListener != null) {
                                appbillingListener.onVipCheck(paymentState == 1);
                            }
                            if (tempbillingListener != null) {
                                tempbillingListener.onVipCheck(paymentState == 1);
                            }
                        } catch (Throwable e) {
                            MLog.e(TAG, e.toString());
                            if (e.toString().contains("INTERNAL")) {
                                mIsInternelError = true;
                                DlgCtrlUtils.showToast("INTERNAL error!!, we will try again after 5 seconds!");
                            }
                            if (appbillingListener != null) {
                                appbillingListener.onVipCheck(false);
                            }
                            if (tempbillingListener != null) {
                                tempbillingListener.onVipCheck(false);
                            }
                        }
                        return String.valueOf(status);
                    });
                } catch (Throwable e) {
                    MLog.e(TAG, e.toString());
                    if (appbillingListener != null) {
                        appbillingListener.onVipCheck(false);
                    }
                    if (tempbillingListener != null) {
                        tempbillingListener.onVipCheck(false);
                    }
                }
            }).start();
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
            if (appbillingListener != null) {
                appbillingListener.onVipCheck(false);
            }
            if (tempbillingListener != null) {
                tempbillingListener.onVipCheck(false);
            }
        }
    }

    private PurchaseInfo getVipInfo() {
        try {
//            if (BuildConfig.DEBUG) {
//                String responseData = "{\"autoRenewing\":true,\"developerPayload\":\"\",\"orderId\":\"GPA.3383-0562-0664-29789\",\"packageName\":\"com.lj.aimlinepro\",\"productId\":\"aimlinely_month_up1\",\"purchaseState\":\"Canceled\",\"purchaseTime\":\"Feb 2, 2022 14:14:07\",\"purchaseToken\":\"glnmbfgkijbelmdakknjjnbc.AO-J1OyjKkscI3x_hBNcjRinttYreDHcs42G2SPdF5BN7XJF7w6Bb33rcG0BbwyoyZsnafGZHPQB4SQspeeXD2Lb-o10K1orcw\"}";
//                return new PurchaseInfo(responseData, "");
//            }
            if (bp != null) {
                bp.loadOwnedPurchasesFromGoogleAsync(null); // 本来是同步的，被改成异步，不过不影响，相当于取上次的缓存
                List<String> onetimeList = bp.listOwnedProducts();
                for (String onetime : onetimeList) {
                    if (bp.isPurchased(onetime)) {
                        return bp.getPurchaseInfo(onetime);
                    }
                }
                List<String> subsList = bp.listOwnedSubscriptions();
                for (String subName : subsList) {
                    if (bp.isSubscribed(subName)) {
                        return bp.getSubscriptionPurchaseInfo(subName); // 特别注意，订阅要使用这个了
                    }
                }
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
        return null;
    }
}
