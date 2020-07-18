package com.eballtool.aimexpert;

import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.android.billingclient.api.Purchase;
import com.eballtool.aimexpert.activity.MainActivity;
import com.eballtool.aimexpert.ads.AdsEngine;
import com.eballtool.aimexpert.aexpert.AExpert;
import com.eballtool.aimexpert.bill.RBilling;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.DlgCtrlUtils;
import com.eballtool.aimexpert.utils.MLog;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainApp extends MultiDexApplication {
    private static volatile MainApp sApp;
    private volatile AppState mAppState;
    private Handler mHandler;
    private AdsEngine mAdsEngine;
    private FirebaseAuth mAuth;
    private FirebaseUser mUser;
    private Long mRewardAdquota = -1L; // 每次重启App后清空
    public MainActivity mMainActivity;

    public static MainApp getApp() {
        return sApp;
    }

    public AppState getAppState() {
        return mAppState;
    }

    public AdsEngine getAdsEngine() {
        return mAdsEngine;
    }

    public Long getRewardAdquota() {
        return mRewardAdquota;
    }

    public void addRewardAdquota(Long add) {
        // todo
        long iTimeStamp = MMKVUtils.getLong(Contant.reward_timestamp, 0L);
        if (System.currentTimeMillis() - iTimeStamp > RemoteConfig.getInstance().getRewardValidPeriod() / 3L) {
            mRewardAdquota += add;
            MMKVUtils.putLong(Contant.reward_timestamp, System.currentTimeMillis());
        }
    }

    public void setAdsEngine(AdsEngine adsEngine) {
        mAdsEngine = adsEngine;
    }

    public void post(Runnable runable) {
        synchronized (this) {
            if (mHandler == null) {
                mHandler = new Handler(Looper.getMainLooper());
            }
            mHandler.post(runable);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        init();
    }

    private void init() {
        sApp = this;
        mAppState = new AppState();
        mHandler = new Handler(Looper.getMainLooper());
        MMKVUtils.init(this);
        initAuth();
        InitBilling();
        AExpert.start(this);
    }

    private void initAuth() {
        mAuth = FirebaseAuth.getInstance();
        mAuth.signInAnonymously().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                MLog.d("FirebaseAuth", "signInAnonymously:success");
                mUser = mAuth.getCurrentUser();
            } else {
                MLog.w("FirebaseAuth", "signInAnonymously:failure", task.getException());
            }
        });
    }

    private void InitBilling() {
        RBilling RBill = RBilling.getInstance();
        RBill.startDataSourceConnections();
        RBill.setBillingListener(new RBilling.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(Purchase purchase) {
                String skuName = purchase.getSku();
                DlgCtrlUtils.showToast("购买回调：" + skuName);
                if (purchase.getSku().equals(RemoteConfig.getInstance().getSubsList().get(0))) {
                    RBilling.getInstance().setVip(true);
                    setVipState();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                RBilling.getInstance().setVip(isVip);
                if (isVip) {
                    setVipState();
                }
            }
        });
    }

    private void setVipState() {
        MMKVUtils.putBoolean(Contant.lengthen_trackline, true);
        MMKVUtils.putBoolean(Contant.bank_shot, true);
        mAppState.mIsVip = true;
        CustomUtils.setLineStyle("thick");
        if (mMainActivity != null && !mMainActivity.isFinishing() && mMainActivity.isDestroyed()) {
            mMainActivity.reflashUI();
        }
    }
}
