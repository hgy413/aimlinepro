package com.lj.aimlinepro;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.aimline.pro.client.Reflection;
import com.aimline.pro.client.core.PCore;
import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.activity.APMainActivity;
import com.lj.aimlinepro.cmd.proxy.ProxyActivity;
import com.lj.aimlinepro.data.APDataBase;
import com.lj.aimlinepro.engine.APCallback;
import com.lj.aimlinepro.engine.APConfig;
import com.lj.aimlinepro.engine.APSetting;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APReflectionUtils;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.utils.APTimeUtils;
import com.lj.aimlinepro.asafely.kernel.ASafely;
import com.lj.aimlinepro.bill.APRBillHelper;
import com.lj.aimlinepro.utils.APLooperCrashCatcher;
import com.lj.aimlinepro.utils.APMMKVUtils;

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
            PCore.get().startup(base,  new APSetting());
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
        PCore.get().initialize(new PCore.VirtualInitializer() {
            @Override
            public void onMainProcess() {
                PCore.get().waitForEngine();
                init();
            }

            @Override
            public void onVirtualProcess() {
                PCore.get().setAppCallback(new APCallback());
                Bundle bundle = PCore.get().getInitBundle();
                if (bundle != null) {
                    PCore.get().getAppCallback().invokeFromAnyWhere(bundle);
                }
            }

            @Override
            public void onServerProcess() {
                PCore.get().addVisibleOutsidePackage(PCore.getConfig().getHostPackageName());
                PCore.get().addVisibleOutsidePackage("com.tencent.mobileqq");
                PCore.get().addVisibleOutsidePackage("com.tencent.mobileqqi");
                PCore.get().addVisibleOutsidePackage("com.tencent.minihd.qq");
                PCore.get().addVisibleOutsidePackage("com.tencent.qqlite");
                PCore.get().addVisibleOutsidePackage("com.whatsapp");
                PCore.get().addVisibleOutsidePackage("com.tencent.mm");
                PCore.get().addVisibleOutsidePackage("com.immomo.momo");
                PCore.get().addVisibleOutsidePackage("jp.naver.line.android");

                APMMKVUtils.init(APMainApp.this);
                PCore.get().setVirtualEngineCallback(new APConfig());
                Bundle bundle = PCore.get().getInitBundle();
                if (bundle != null) {
                    PCore.get().getVirtualEngineCallback().invokeFromAnyWhere(bundle);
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
        //ASafely.start(this);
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
