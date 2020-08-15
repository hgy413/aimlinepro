package com.eballtool.aimexpert.bill;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.ConditionVariable;

import com.android.billingclient.api.AcknowledgePurchaseParams;
import com.android.billingclient.api.BillingClient;
import com.android.billingclient.api.BillingClientStateListener;
import com.android.billingclient.api.BillingFlowParams;
import com.android.billingclient.api.BillingResult;
import com.android.billingclient.api.ConsumeParams;
import com.android.billingclient.api.Purchase;
import com.android.billingclient.api.PurchasesUpdatedListener;
import com.android.billingclient.api.SkuDetails;
import com.android.billingclient.api.SkuDetailsParams;
import com.android.billingclient.api.SkuDetailsResponseListener;
import com.eballtool.aimexpert.BuildConfig;
import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.activity.MainActivity;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.DlgCtrlUtils;
import com.eballtool.aimexpert.utils.MLog;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


class RBilling implements PurchasesUpdatedListener, BillingClientStateListener, RBillHelper.IBilling {
    private static final String TAG = "RBilling";
    private static RBilling INSTANCE = null;
    private List<SkuDetails> mSkuDetails = new ArrayList<>();
    private List<SkuDetails> mSubsSkuDetails = new ArrayList<>();
    private ConditionVariable mCondition = new ConditionVariable();
    private BillingClient playStoreBillingClient;
    private RBillHelper.IBillingListener billingListener = null;
    private String subsName;
    private String oneTimeName;
    private List<String> checkSubsList;
    private List<String> checkList;
    private List<Purchase> consumables = new ArrayList<>();
    private boolean isFromMain = true;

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
        RBilling RBill = RBilling.getInstance();
        if (RBill.isBillingReady()) {
            RBill.getInstance().endDataSourceConnections(); // 先断开，再次连接
        }
        RBill.startDataSourceConnections();
    }

    @Override
    public void setBillingListener(RBillHelper.IBillingListener listener) {
        this.billingListener = listener;
    }

    @Override
    public void payVip(Activity activity, RBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof MainActivity);
        if (!isBillingReady()) {
            MainApp.getApp().InitBilling();
        }

        if (!mSubsSkuDetails.isEmpty()) {
            payVipInner(activity);
            return;
        }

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
                act.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (null != kProgressHUD && kProgressHUD.isShowing()) {
                            kProgressHUD.dismiss();
                        }
                        payVipInner(act);
                    }
                });
            }
        }).start();
    }

    @Override
    public void payOneTime(Activity activity, RBillHelper.IBillingListener listener) {
        billingListener = listener;
        isFromMain = (activity instanceof MainActivity);
        if (!isBillingReady()) {
            MainApp.getApp().InitBilling();
        }

        if (!mSubsSkuDetails.isEmpty()) {
            payOneTimeInner(activity);
            return;
        }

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
                act.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (null != kProgressHUD && kProgressHUD.isShowing()) {
                            kProgressHUD.dismiss();
                        }
                        payOneTimeInner(act);
                    }
                });
            }
        }).start();
    }

    @Override
    public void consumeOneTime(Activity activity, RBillHelper.IBillingListener listener) {
        if (BuildConfig.DEBUG) {
            if (isBillingReady() && !consumables.isEmpty()) {
                billingListener = listener;
                handleConsumablePurchasesAsync(consumables);
            }
        }
    }

    @Override
    public boolean handleActivityResult(int requestCode, int resultCode, Intent data) {
        return false;
    }

    public boolean checkVip() { // 初始化时检测
        checkSubsList = RemoteConfig.getInstance().getCheckSubsList();
        boolean isVip = checkSkuIsPurchased(checkSubsList, BillingClient.SkuType.SUBS);
        if (!isVip) { // 如果不是VIP，就继续检测永久VIP
            checkList = Arrays.asList(RemoteConfig.getInstance().getString(Contant.premium_onetime_id));
            isVip = checkSkuIsPurchased(checkList, BillingClient.SkuType.INAPP);
        }
        if (null != billingListener) {
            billingListener.onVipCheck(isVip);
        }
        return isVip;
    }

    private void payVipInner(Activity activity) {
        if (!mSubsSkuDetails.isEmpty()) {
            launchBillingFlow(activity, mSubsSkuDetails.get(0));
        } else {
            connectToPlayBillingService();
            DlgCtrlUtils.showToast("Google payment environment is not ready");
        }
    }

    private void payOneTimeInner(Activity activity) {
        if (!mSkuDetails.isEmpty()) {
            launchBillingFlow(activity, mSkuDetails.get(0));
        } else {
            connectToPlayBillingService();
            DlgCtrlUtils.showToast("Google payment environment is not ready");
        }
    }

    public boolean isBillingReady() {
        return playStoreBillingClient != null && playStoreBillingClient.isReady();
    }

    public void startDataSourceConnections() {
        MLog.d(TAG, "startDataSourceConnections");
        instantiateAndConnectToPlayBillingService();
    }

    public void endDataSourceConnections() {
        playStoreBillingClient.endConnection();
        MLog.d(TAG, "endDataSourceConnections");
    }

    private void instantiateAndConnectToPlayBillingService() {
        playStoreBillingClient = BillingClient.newBuilder(MainApp.getApp().getApplicationContext())
                .enablePendingPurchases() // required or app will crash
                .setListener(this).build();
        connectToPlayBillingService();
    }

    private boolean connectToPlayBillingService() {
        MLog.d(TAG, "connectToPlayBillingService");
        if (!playStoreBillingClient.isReady()) {
            playStoreBillingClient.startConnection(this);
            return true;
        }
        return false;
    }

    @Override
    public void onBillingSetupFinished(BillingResult billingResult) {
        switch (billingResult.getResponseCode()) {
            case BillingClient.BillingResponseCode.OK: {
                ReportUtils.getInstance().report(Contant.bill_setup_succeed, null);
                MLog.d(TAG, "onBillingSetupFinished successfully");
                checkVip();
                subsName = RemoteConfig.getInstance().getSubsName(isFromMain);
                querySkuDetailsAsync(BillingClient.SkuType.SUBS, Arrays.asList(subsName));
                oneTimeName = RemoteConfig.getInstance().getString(Contant.premium_onetime_id);
                querySkuDetailsAsync(BillingClient.SkuType.INAPP, Arrays.asList(oneTimeName));
                queryPurchasesAsync();
            }
            break;
            case BillingClient.BillingResponseCode.BILLING_UNAVAILABLE: {
                Bundle bundle = new Bundle();
                bundle.putString("exception", billingResult.getDebugMessage());
                ReportUtils.getInstance().report(Contant.bill_setup_failed, bundle);
                MLog.d(TAG, billingResult.getDebugMessage());
            }
            break;
            default: {
                MLog.d(TAG, billingResult.getDebugMessage());
            }
            break;
        }
    }

    private void queryPurchasesAsync() {
        MLog.d(TAG, "queryPurchasesAsync called");
        try { // 增加try catch保护
            Set<Purchase> purchasesResult = new HashSet();
            Purchase.PurchasesResult result =
                    playStoreBillingClient.queryPurchases(BillingClient.SkuType.INAPP);
            if (null != result && result.getPurchasesList() != null && !result.getPurchasesList().isEmpty()) {
                purchasesResult.addAll(result.getPurchasesList());
            }

            if (isSubscriptionSupported()) {
                result = playStoreBillingClient.queryPurchases(BillingClient.SkuType.SUBS);
                if (null != result && result.getPurchasesList() != null && !result.getPurchasesList().isEmpty()) {
                    purchasesResult.addAll(result.getPurchasesList());
                }
            }

            if (!purchasesResult.isEmpty()) {
                processPurchases(purchasesResult);
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
            Bundle bundle = new Bundle();
            bundle.putString("exception", e.getMessage());
            ReportUtils.getInstance().report(Contant.bill_query_failed, bundle);
        }
    }

    private void processPurchases(final Set<Purchase> purchasesResult) {
        MLog.d(TAG, "processPurchases called");
        Set<Purchase> validPurchases = new HashSet<Purchase>(purchasesResult.size());
        for (Purchase purchase : purchasesResult) {
            if (purchase.getPurchaseState() == Purchase.PurchaseState.PURCHASED) {
                if (isSignatureValid(purchase)) {
                    validPurchases.add(purchase);
                    if (null != billingListener) {
                        billingListener.onPurchaseSuccessed(purchase.getSku());
                    }
                } else {
                    Bundle bundle = new Bundle();
                    bundle.putString("sku", purchase.getSku());
                    bundle.putString("pkgname", MainApp.getApp().getPackageName());
                    ReportUtils.getInstance().report(Contant.bill_purchase_invalid, bundle);
                }
            } else if (purchase.getPurchaseState() == Purchase.PurchaseState.PENDING) {
                // 未完成的购买
                MLog.e(TAG, "Received a pending purchase of SKU:" + purchase.getSku());
            }
        }

        List<Purchase> nonConsumables = new ArrayList<>();
        consumables.clear();
        for (Purchase purchase : validPurchases) {
            if (purchase.getSku().equals(RemoteConfig.getInstance().getString(Contant.premium_onetime_id))) {
                if (BuildConfig.DEBUG && consumables.isEmpty()) {
                    consumables.add(purchase); // 加入，用于debug测试消耗
                }
            }
            nonConsumables.add(purchase); // 默认全部为不消耗
        }
        //handleConsumablePurchasesAsync(consumables);
        acknowledgeNonConsumablePurchasesAsync(nonConsumables);
    }

    private void handleConsumablePurchasesAsync(List<Purchase> consumables) {
        MLog.d(TAG, "handleConsumablePurchasesAsync called");
        for (final Purchase purchase : consumables) {
            ConsumeParams
                    params =
                    ConsumeParams.newBuilder().setPurchaseToken(purchase.getPurchaseToken()).build();
            playStoreBillingClient.consumeAsync(params, (billingResult, purchaseToken) -> {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    checkVip();
                } else {
                    MLog.w(TAG, billingResult.getDebugMessage());
                }
            });
        }
    }

    private boolean isSubscriptionSupported() {
        BillingResult billingResult =
                playStoreBillingClient.isFeatureSupported(BillingClient.FeatureType.SUBSCRIPTIONS);
        boolean succeeded = false;
        switch (billingResult.getResponseCode()) {
            case BillingClient.BillingResponseCode.SERVICE_DISCONNECTED: {
                connectToPlayBillingService();
            }
            break;
            case BillingClient.BillingResponseCode.OK: {
                succeeded = true;
            }
            break;
            default:
                break;
        }
        return succeeded;
    }

    private void acknowledgeNonConsumablePurchasesAsync(List<Purchase> nonConsumables) {
        for (final Purchase purchase : nonConsumables) {
            AcknowledgePurchaseParams params =
                    AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase
                            .getPurchaseToken()).build();
            playStoreBillingClient
                    .acknowledgePurchase(params, billingResult -> {
                        if (billingResult.getResponseCode() ==
                                BillingClient.BillingResponseCode.OK) {
                            // 这里确认成功了
                            MLog.e(TAG, "购买了商品:" + purchase.getSku());
                        }
                    });
        }
    }

    private void querySkuDetailsAsync(final String skuType, List skuList) {
        SkuDetailsParams params =
                SkuDetailsParams.newBuilder().setSkusList(skuList).setType(skuType).build();
        MLog.d(TAG, "querySkuDetailsAsync for " + skuType);
        playStoreBillingClient.querySkuDetailsAsync(params, new SkuDetailsResponseListener() {
            @Override
            public void onSkuDetailsResponse(BillingResult billingResult,
                                             List<SkuDetails> skuDetailsList) {
                if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                    if (null != skuDetailsList && !skuDetailsList.isEmpty()) {
                        for (SkuDetails details : skuDetailsList) {
                            if (skuType.equals(BillingClient.SkuType.INAPP)) {
                                mSkuDetails.add(details);
                            } else if (skuType.equals(BillingClient.SkuType.SUBS)) {
                                mSubsSkuDetails.add(details);
                            }
                        }
                        mCondition.open();
                    } else {
                        MLog.e(TAG, billingResult.getDebugMessage());
                    }
                }
            }
        });
    }

    public boolean checkSkuIsPurchased(List<String> checkSubsList, String skuType) {
        if (playStoreBillingClient.isReady() && !checkSubsList.isEmpty() && !skuType.isEmpty()) {
            Purchase.PurchasesResult result = null;
            if (skuType.equals(BillingClient.SkuType.INAPP)) {
                result = playStoreBillingClient.queryPurchases(BillingClient.SkuType.INAPP);
            } else if (skuType.equals(BillingClient.SkuType.SUBS) && isSubscriptionSupported()) {
                result = playStoreBillingClient.queryPurchases(BillingClient.SkuType.SUBS);
            }
            if (result != null &&
                    result.getResponseCode() == BillingClient.BillingResponseCode.OK) {
                List<Purchase> list = result.getPurchasesList();
                for (Purchase purchase : list) {
                    if (checkSubsList.contains(purchase.getSku())) {
                        return true;// 只要有一个商品订阅成功了，就是成功了
                    } else { // else这种可能性暂时不存在，因为商品订阅了就是vip，为防意外，先收集一下
                        Bundle bundle = new Bundle();
                        bundle.putString("checklist", checkSubsList.toString());
                        bundle.putString("sku", purchase.getSku());
                        ReportUtils.getInstance().report(Contant.bill_checkpurchase_invalid, bundle);
                    }
                }
            }
        }
        return false;
    }

    public void launchBillingFlow(Activity activity, SkuDetails skuDetails) {
        try {
            BillingFlowParams purchaseParams =
                    BillingFlowParams.newBuilder().setSkuDetails(skuDetails).build();
            BillingResult result =
                    playStoreBillingClient.launchBillingFlow(activity, purchaseParams);
            if (result.getResponseCode() != BillingClient.BillingResponseCode.OK) {
                if (result.getResponseCode() ==
                        BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
                    DlgCtrlUtils.showToast("Please Wait a moment and try again later!!");
                } else {
                    DlgCtrlUtils.showToast(result.getDebugMessage());
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onBillingServiceDisconnected() {
        MLog.e(TAG, "onBillingServiceDisconnected");
        connectToPlayBillingService();
    }

    // 这是支付回调
    @Override
    public void onPurchasesUpdated(BillingResult billingResult, List<Purchase> purchases) {
        if (billingResult.getResponseCode() == BillingClient.BillingResponseCode.OK) {
            Set<Purchase> set = new HashSet(purchases);
            processPurchases(set);
        } else if (billingResult.getResponseCode() ==
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED) {
            queryPurchasesAsync();
        } else if (billingResult.getResponseCode() ==
                BillingClient.BillingResponseCode.SERVICE_DISCONNECTED) {
            connectToPlayBillingService();
        } else {
        }
    }

    private boolean isSignatureValid(Purchase purchase) {
        return Security.verifyPurchase(
                Security.BASE_64_ENCODED_PUBLIC_KEY, purchase.getOriginalJson(), purchase.getSignature()
        );
    }

    static public class GameSku {
        public final static List<String> CONSUMABLE_SKUS = Arrays.asList();
    }
}
