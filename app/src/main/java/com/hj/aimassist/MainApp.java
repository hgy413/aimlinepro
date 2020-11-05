package com.hj.aimassist;

import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.activity.MainActivity;
import com.hj.aimassist.ads.AdsEngine;
import com.hj.aimassist.utils.Contant;
import com.hj.aimassist.utils.DlgCtrlUtils;
import com.hj.aimassist.utils.ReflectionUtils;
import com.hj.aimassist.utils.TimeUtils;
import com.hj.aimsafely.asafely.kernel.ASafely;
import com.hj.aimassist.bill.RBillHelper;
import com.hj.aimassist.utils.CustomUtils;
import com.hj.aimassist.utils.FileUtils;
import com.hj.aimassist.utils.LooperCrashCatcher;
import com.hj.aimassist.utils.MMKVUtils;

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
        ASafely.nInit(this);
        LooperCrashCatcher.start();

        File file = new File(this.getFilesDir(), "demo.mp4");
        if (!file.exists()) {
            FileUtils.copyAssetToFile(this, "demo.mp4", file);
        }

        TimeUtils.getInstance().init();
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
                setVipState(true);
            }
        });
        billing.initBill();
    }

    public boolean isMainApp() {
        try {
            if (sApp.getPackageName().equals(Contant.MAIN_PKGNAME)) {
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }
}
