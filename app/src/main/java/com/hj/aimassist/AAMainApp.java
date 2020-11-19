package com.hj.aimassist;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.aimexpert.engine.client.Reflection;
import com.aimexpert.engine.client.core.ACore;
import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.ads.AAAdsEngine;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.engine.VboxCallback;
import com.hj.aimassist.engine.VboxConfig;
import com.hj.aimassist.engine.VboxSetting;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAReflectionUtils;
import com.hj.aimassist.utils.AATimeUtils;
import com.hj.aimsafely.asafely.kernel.ASafely;
import com.hj.aimassist.bill.AARBillHelper;
import com.hj.aimassist.utils.AAFileUtils;
import com.hj.aimassist.utils.AALooperCrashCatcher;
import com.hj.aimassist.utils.AAMMKVUtils;

import java.io.File;

public class AAMainApp extends MultiDexApplication {
    private static volatile AAMainApp sApp;
    private volatile AAAppState mAppState;
    private Handler mHandler;
    public  Handler mGameLoopHandler;
    private AAAdsEngine mAdsEngine;
    private Long mRewardAdquota = -1L; // 每次重启App后清空
    public AAMainActivity mMainActivity;

    public static AAMainApp getApp() {
        return sApp;
    }

    public AAAppState getAppState() {
        return mAppState;
    }

    public AAAdsEngine getAdsEngine() {
        return mAdsEngine;
    }

    public Long getRewardAdquota() {
        return mRewardAdquota;
    }

    public void addRewardAdquota(Long add) {
        // todo
        long iTimeStamp = AAMMKVUtils.getLong(AAContant.reward_timestamp, 0L);
        if (System.currentTimeMillis() - iTimeStamp > AARemoteConfig.getInstance().getRewardValidPeriod() / 3L) {
            mRewardAdquota += add;
            AAMMKVUtils.putLong(AAContant.reward_timestamp, System.currentTimeMillis());
        }
    }

    public void setAdsEngine(AAAdsEngine adsEngine) {
        mAdsEngine = adsEngine;
    }

    public void setVipState(boolean isVip) {
        if (!isMainApp()) {
            isVip = true;
            AAMLog.e("rp", "setVipState force is true");
        }
        AACustomUtils.setPay(isVip);
        AAMMKVUtils.putBoolean(AAContant.bank_shot, isVip);
        mAppState.mIsVip = isVip;
        mAppState.mIsSupportRefect = isVip;
        AAMMKVUtils.putBoolean(AAContant.lengthen_trackline, true);
        mAppState.mIsEnableTraceline = true;
        mAppState.mIsSupportThreeLines = AACustomUtils.isEnableThreeLines(); // 原来开启就开启，不受vip强设置
        if (isVip) {
            AACustomUtils.setGuideLineStyle(AAContant.normal);
        } else {
            AACustomUtils.setGuideLineStyle(AAContant.thin);
        }
        AACustomUtils.updateGuideLineStyleAndState(isVip);
        if (isVip) { // 仅在VIP时，才尝试拉取数据库内容
            AADataBase.getInstance().init();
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

    public void removeCallbacks(Runnable runable) {
        synchronized (this) {
            if (mHandler != null) {
                mHandler.removeCallbacks(runable);
            }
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
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        sApp = this;
        Reflection.unseal(base);
        Reflection.closeAndroidPDialog();
        try {
            ACore.get().startup(base,  new VboxSetting());
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        initVBox();
    }

    private void initVBox() {
        ACore.get().initialize(new ACore.VirtualInitializer() {
            @Override
            public void onMainProcess() {
                ACore.get().waitForEngine();
                init();
            }

            @Override
            public void onVirtualProcess() {
                ACore.get().setAppCallback(new VboxCallback());
                Bundle bundle = ACore.get().getInitBundle();
                if (bundle != null) {
                    ACore.get().getAppCallback().invokeFromAnyWhere(bundle);
                }
            }

            @Override
            public void onServerProcess() {
                ACore.get().addVisibleOutsidePackage(ACore.getConfig().getHostPackageName());
                ACore.get().addVisibleOutsidePackage("com.tencent.mobileqq");
                ACore.get().addVisibleOutsidePackage("com.tencent.mobileqqi");
                ACore.get().addVisibleOutsidePackage("com.tencent.minihd.qq");
                ACore.get().addVisibleOutsidePackage("com.tencent.qqlite");
                ACore.get().addVisibleOutsidePackage("com.whatsapp");
                ACore.get().addVisibleOutsidePackage("com.tencent.mm");
                ACore.get().addVisibleOutsidePackage("com.immomo.momo");
                ACore.get().addVisibleOutsidePackage("jp.naver.line.android");

                AAMMKVUtils.init(AAMainApp.this);
                ACore.get().setVirtualEngineCallback(new VboxConfig());
                Bundle bundle = ACore.get().getInitBundle();
                if (bundle != null) {
                    ACore.get().getVirtualEngineCallback().invokeFromAnyWhere(bundle);
                }
            }
        });
    }

    private void init() {
        mAppState = new AAAppState();
        mHandler = new Handler(Looper.getMainLooper());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            AAReflectionUtils.passApiCheck();
        }

        AAMMKVUtils.init(this);
        Long iAppLaunchCount = AAMMKVUtils.getLong(AAContant.app_launch_count, 0L);
        AAMMKVUtils.putLong(AAContant.app_launch_count, iAppLaunchCount + 1);
        //1,2,...
        AAMMKVUtils.putLong(AAContant.save_forcecheck_beforenum, AAMMKVUtils.getLong(AAContant.save_forcecheck_beforenum, 0) + 1);
        AARemoteConfig.getInstance().fetchFromRemote();
        ASafely.start(this);
        AALooperCrashCatcher.start();

        File file = new File(this.getFilesDir(), "show.mp4");
        if (!file.exists()) {
            AAFileUtils.copyAssetToFile(this, "show.mp4", file);
        }
        AATimeUtils.getInstance().init();
    }

    public synchronized void InitBilling() {
        AARBillHelper.IBilling billing = AARBillHelper.getBill();
        billing.setBillingListener(new AARBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    AADlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (AARemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    setVipState(true);
                    AADataBase.getInstance().init();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        });
        billing.initBill();
    }

    public boolean isMainApp() {
        try {
            if (sApp.getPackageName().equals(AAContant.MAIN_PKGNAME)) {
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }
}
