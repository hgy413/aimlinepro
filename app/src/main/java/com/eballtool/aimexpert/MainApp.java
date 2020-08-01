package com.eballtool.aimexpert;

import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.eballtool.aimexpert.activity.MainActivity;
import com.eballtool.aimexpert.ads.AdsEngine;
import com.eballtool.aimexpert.aexpert.AExpert;
import com.eballtool.aimexpert.bill.IBillingListener;
import com.eballtool.aimexpert.bill.R2Billing;
import com.eballtool.aimexpert.bill.RBilling;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.DlgCtrlUtils;
import com.eballtool.aimexpert.utils.FileUtils;
import com.eballtool.aimexpert.utils.LooperCrashCatcher;
import com.eballtool.aimexpert.utils.MLog;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

import java.io.File;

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

    public void setVipState(boolean isVip) {
        RBilling.getInstance().setVip(isVip);
        MMKVUtils.putBoolean(Contant.lengthen_trackline, isVip);
        MMKVUtils.putBoolean(Contant.bank_shot, isVip);
        mAppState.mIsVip = isVip;
        if (isVip) {
            CustomUtils.setLineStyle("thick");
        } else {
            CustomUtils.setLineStyle("thin");
        }
    }

    public void post(Runnable runable) {
        synchronized (this) {
            if (mHandler == null) {
                mHandler = new Handler(Looper.getMainLooper());
            }
            mHandler.post(runable);
        }
    }

    public void postDelayed(Runnable runable, long delayMillis) {
        synchronized (this) {
            if (mHandler == null) {
                mHandler = new Handler(Looper.getMainLooper());
            }
            mHandler.postDelayed(runable, delayMillis);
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
        Long iAppLaunchCount = MMKVUtils.getLong(Contant.app_launch_count, 0L);
        MMKVUtils.putLong(Contant.app_launch_count, iAppLaunchCount + 1);
        initAuth();
        RemoteConfig.getInstance().fetchFromRemote();
        AExpert.start(this);
        LooperCrashCatcher.start();

        File file = new File(this.getFilesDir(), "demo.mp4");
        if (!file.exists()) {
            FileUtils.copyAssetToFile(this, "demo.mp4", file);
        }

        UMConfigure
                .init(this, "5f17c609c3bf3749c2b4d36a", "Umeng", UMConfigure.DEVICE_TYPE_PHONE, "");
        if (BuildConfig.DEBUG) {
            UMConfigure.setLogEnabled(true);
        }
        MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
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

    public synchronized void InitBilling() {
        RBilling RBill = RBilling.getInstance();
        if (RBill.isBillingReady()) {
            RBill.getInstance().endDataSourceConnections(); // 先断开，再次连接
        }
        RBill.startDataSourceConnections();
        RBill.setBillingListener(new IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)) {
                    setVipState(true);
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        });

        // r2
        R2Billing R2Bill = R2Billing.getInstance();
        R2Bill.initR2Billing();

    }
}
