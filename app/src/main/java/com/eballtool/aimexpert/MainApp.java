package com.eballtool.aimexpert;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.eballtool.aimexpert.activity.MainActivity;
import com.eballtool.aimexpert.ads.AdsEngine;
import com.eballtool.aimexpert.aexpert.AExpert;
import com.eballtool.aimexpert.bill.RBillHelper;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.CustomUtils;
import com.eballtool.aimexpert.utils.DlgCtrlUtils;
import com.eballtool.aimexpert.utils.FileUtils;
import com.eballtool.aimexpert.utils.LooperCrashCatcher;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.eballtool.aimexpert.utils.Reflect;
import com.eballtool.aimexpert.utils.ReflectionUtils;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;

import java.io.File;

public class MainApp extends MultiDexApplication {
    private static volatile MainApp sApp;
    private volatile AppState mAppState;
    private Handler mHandler;
    public  Handler mGameLoopHandler;
    private AdsEngine mAdsEngine;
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
        CustomUtils.setPay(isVip);
        MMKVUtils.putBoolean(Contant.bank_shot, isVip);
        mAppState.mIsVip = isVip;
        mAppState.mIsSupportRefect = isVip;
        MMKVUtils.putBoolean(Contant.lengthen_trackline, true);
        mAppState.mIsEnableTraceline = true;
        mAppState.mIsSupportThreeLines = CustomUtils.isEnableThreeLines(); // 原来开启就开启，不受vip强设置
        if (isVip) {
            CustomUtils.setGuideLineStyle(Contant.normal);
        } else {
            CustomUtils.setGuideLineStyle(Contant.thin);
        }
        CustomUtils.updateGuideLineStyleAndState(isVip);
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

    public synchronized void postGameLoop(Runnable runable) {
        if (mGameLoopHandler != null) {
            mGameLoopHandler.post(runable);
        }
    }

    public synchronized void postGameLoopDelayed(Runnable runable, long delayMillis) {
        if (mGameLoopHandler != null) {
            mGameLoopHandler.postDelayed(runable, delayMillis);
        }
    }

    public synchronized void setGameLoopHandler(Handler handler) {
        mGameLoopHandler = handler;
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

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ReflectionUtils.passApiCheck();
        }

        MMKVUtils.init(this);
        Long iAppLaunchCount = MMKVUtils.getLong(Contant.app_launch_count, 0L);
        MMKVUtils.putLong(Contant.app_launch_count, iAppLaunchCount + 1);
        //1,2,...
        MMKVUtils.putLong(Contant.save_forcecheck_beforenum, MMKVUtils.getLong(Contant.save_forcecheck_beforenum, 0) + 1);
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

    public synchronized void InitBilling() {
        RBillHelper.IBilling billing = RBillHelper.getBill();
        billing.setBillingListener(new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || RemoteConfig.getInstance().getString(Contant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    setVipState(true);
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        });
        billing.initBill();
    }
}
