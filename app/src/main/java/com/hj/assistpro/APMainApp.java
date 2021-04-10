package com.hj.assistpro;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.multidex.MultiDexApplication;

import com.aimassist.pro.client.Reflection;
import com.aimassist.pro.client.core.AAEngine;
import com.gy.assistpro.BuildConfig;
import com.hj.assistpro.activity.APMainActivity;
import com.hj.assistpro.cmd.proxy.ProxyActivity;
import com.hj.assistpro.data.APDataBase;
import com.hj.assistpro.engine.APCallback;
import com.hj.assistpro.engine.APConfig;
import com.hj.assistpro.engine.APSetting;
import com.hj.assistpro.utils.APContant;
import com.hj.assistpro.utils.APCustomUtils;
import com.hj.assistpro.utils.APDlgCtrlUtils;
import com.hj.assistpro.utils.APMLog;
import com.hj.assistpro.utils.APReflectionUtils;
import com.hj.assistpro.utils.APReportUtils;
import com.hj.assistpro.utils.APTimeUtils;
import com.hj.aimsafely.asafely.kernel.ASafely;
import com.hj.assistpro.bill.APRBillHelper;
import com.hj.assistpro.utils.APLooperCrashCatcher;
import com.hj.assistpro.utils.APMMKVUtils;

public class APMainApp extends MultiDexApplication {
    private static volatile APMainApp sApp;
    private volatile APAppState mAppState;
    private Handler mHandler;
    public  Handler mGameLoopHandler;
    public APMainActivity mMainActivity;

    public static APMainApp getApp() {
        return sApp;
    }

    public APAppState getAppState() {
        return mAppState;
    }

    private boolean isTryBill2Init = false;
    public void setVipState(boolean isVip) {
        if (!isMainApp()) {
            isVip = true;
            APMLog.e("rp", "setVipState force is true");
        }
        if (!isVip && !isTryBill2Init) {
            isTryBill2Init = true;
            APMLog.e(ProxyActivity.TAG, " isTryBill2Init = true");
        }
        APCustomUtils.setPay(isVip);
        APMMKVUtils.putBoolean(APContant.bank_shot, isVip);
        mAppState.mIsVip = isVip;
        mAppState.mIsSupportRefect = isVip;
        APMMKVUtils.putBoolean(APContant.lengthen_trackline, true);
        mAppState.mIsEnableTraceline = true;
        mAppState.mIsSupportThreeLines = APCustomUtils.isEnableThreeLines(); // 原来开启就开启，不受vip强设置
        if (isVip) {
            APCustomUtils.setGuideLineStyle(APContant.normal);
        } else {
            APCustomUtils.setGuideLineStyle(APContant.thin);
        }
        APCustomUtils.updateGuideLineStyleAndState(isVip);
        if (isVip) { // 仅在VIP时，才尝试拉取数据库内容
            APDataBase.getInstance().init();
        }
    }

    private int tryBill2InitCount = 2;
    public void tryBill2Init() {
        if (isTryBill2Init && !APCustomUtils.isPay() && tryBill2InitCount > 0) {
            tryBill2InitCount--;
            APMLog.e(ProxyActivity.TAG, "init2Bill tryBill2InitCount:" + tryBill2InitCount);
            APRBillHelper.getBill2().initBill();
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
            AAEngine.get().startup(base,  new APSetting());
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
        AAEngine.get().initialize(new AAEngine.VirtualInitializer() {
            @Override
            public void onMainProcess() {
                AAEngine.get().waitForEngine();
                init();
            }

            @Override
            public void onVirtualProcess() {
                AAEngine.get().setAppCallback(new APCallback());
                Bundle bundle = AAEngine.get().getInitBundle();
                if (bundle != null) {
                    AAEngine.get().getAppCallback().invokeFromAnyWhere(bundle);
                }
            }

            @Override
            public void onServerProcess() {
                AAEngine.get().addVisibleOutsidePackage(AAEngine.getConfig().getHostPackageName());
                AAEngine.get().addVisibleOutsidePackage("com.tencent.mobileqq");
                AAEngine.get().addVisibleOutsidePackage("com.tencent.mobileqqi");
                AAEngine.get().addVisibleOutsidePackage("com.tencent.minihd.qq");
                AAEngine.get().addVisibleOutsidePackage("com.tencent.qqlite");
                AAEngine.get().addVisibleOutsidePackage("com.whatsapp");
                AAEngine.get().addVisibleOutsidePackage("com.tencent.mm");
                AAEngine.get().addVisibleOutsidePackage("com.immomo.momo");
                AAEngine.get().addVisibleOutsidePackage("jp.naver.line.android");

                APMMKVUtils.init(APMainApp.this);
                AAEngine.get().setVirtualEngineCallback(new APConfig());
                Bundle bundle = AAEngine.get().getInitBundle();
                if (bundle != null) {
                    AAEngine.get().getVirtualEngineCallback().invokeFromAnyWhere(bundle);
                }
            }
        });
    }

    private void init() {
        mAppState = new APAppState();
        mHandler = new Handler(Looper.getMainLooper());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            APReflectionUtils.passApiCheck();
        }

        APMMKVUtils.init(this);
        Long iAppLaunchCount = APMMKVUtils.getLong(APContant.app_launch_count, 0L);
        APMMKVUtils.putLong(APContant.app_launch_count, iAppLaunchCount + 1);
        //1,2,...
        APMMKVUtils.putLong(APContant.save_forcecheck_beforenum, APMMKVUtils.getLong(APContant.save_forcecheck_beforenum, 0) + 1);
        APRemoteConfig.getInstance().fetchFromRemote();
        ASafely.start(this);
        APLooperCrashCatcher.start();
        APTimeUtils.getInstance().init();
    }

    public synchronized void InitBilling() {
        APRBillHelper.IBillingListener listener_old = new APRBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    APDlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (APRemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || APRemoteConfig.getInstance().getString(APContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    APReportUtils.getInstance().report(APContant.oldvip_checkok, null);
                    setVipState(true);
                    APDataBase.getInstance().init();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        };
        APRBillHelper.IBillingListener listener_proxy = new APRBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    APDlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (APRemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || APRemoteConfig.getInstance().getString(APContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    setVipState(true);
                    APDataBase.getInstance().init();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        };
        APRBillHelper.getBill().setBillingListener(listener_old);
        APRBillHelper.getBill2().setBillingListener(listener_proxy); // 两者设置同一个lister
        APRBillHelper.getBill().initBill(); // 先跑本地的，支持老用户查询
    }

    public boolean isMainApp() {
        try {
            if (sApp.getPackageName().equals(APContant.MAIN_PKGNAME)) {
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }
}
