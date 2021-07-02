package com.lj.aimlinelz;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.multidex.MultiDexApplication;

import com.aimline.pro.client.Reflection;
import com.aimline.pro.client.core.PCore;
import com.lj.aimlinely.alinely.kernel.ALinely;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.cmd.proxy.ProxyActivity;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.engine.ALCallback;
import com.lj.aimlinelz.engine.ALConfig;
import com.lj.aimlinelz.engine.ALSetting;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.ReflectionUtils;
import com.lj.aimlinelz.utils.ReportUtils;
import com.lj.aimlinelz.utils.TimeUtils;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.utils.LooperCrashCatcher;
import com.lj.aimlinelz.utils.MMKVUtils;

import java.util.HashMap;

public class MainApp extends MultiDexApplication {
    private static volatile MainApp sApp;
    private volatile AppState mAppState;
    private Handler mHandler;
    public  Handler mGameLoopHandler;
    public ALMainActivity mMainActivity;
    public HashMap<String, Object> mOrderMap = new HashMap<>();

    public static MainApp getApp() {
        return sApp;
    }

    public AppState getAppState() {
        return mAppState;
    }

    private boolean isTryBill2Init = false;
    public void setVipState(boolean isVip) {
        if (!isMainApp()) {
            isVip = true;
            MLog.e("rp", "setVipState force is true");
        }
        if (!isVip && !isTryBill2Init) {
            isTryBill2Init = true;
            MainApp.getApp().postDelayed(() -> tryBill2Init(), 2000);
            MLog.e(ProxyActivity.TAG, " isTryBill2Init = true");
        }
        CustomUtils.setPay(isVip);
        MMKVUtils.putBoolean(Contants.bank_shot, isVip);
        mAppState.mIsVip = isVip;
        mAppState.mIsSupportRefect = isVip;
        MMKVUtils.putBoolean(Contants.lengthen_trackline, true);
        mAppState.mIsEnableTraceline = true;
        mAppState.mIsSupportThreeLines = CustomUtils.isEnableThreeLines(); // 原来开启就开启，不受vip强设置
        if (isVip) {
            CustomUtils.setGuideLineStyle(Contants.normal);
        } else {
            CustomUtils.setGuideLineStyle(Contants.thin);
        }
        CustomUtils.updateGuideLineStyleAndState(isVip);
        if (isVip) { // 仅在VIP时，才尝试拉取数据库内容
            ALDataBase.getInstance().init();
        }
    }

    private int tryBill2InitCount = 2;
    public void tryBill2Init() {
        if (isTryBill2Init && !CustomUtils.isPay() && tryBill2InitCount > 0) {
            tryBill2InitCount--;
            MLog.e(ProxyActivity.TAG, "init2Bill tryBill2InitCount:" + tryBill2InitCount);
            RBillHelper.getBill().initBill();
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
            PCore.get().startup(base,  new ALSetting());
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
                PCore.get().setAppCallback(new ALCallback());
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

                MMKVUtils.init(MainApp.this);
                PCore.get().setVirtualEngineCallback(new ALConfig());
                Bundle bundle = PCore.get().getInitBundle();
                if (bundle != null) {
                    PCore.get().getVirtualEngineCallback().invokeFromAnyWhere(bundle);
                }
            }
        });
    }

    private void init() {
        mAppState = new AppState();
        mHandler = new Handler(Looper.getMainLooper());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            ReflectionUtils.passApiCheck();
        }

        MMKVUtils.init(this);
        Long iAppLaunchCount = MMKVUtils.getLong(Contants.app_launch_count, 0L);
        MMKVUtils.putLong(Contants.app_launch_count, iAppLaunchCount + 1);
        //1,2,...
        MMKVUtils.putLong(Contants.save_forcecheck_beforenum, MMKVUtils.getLong(Contants.save_forcecheck_beforenum, 0) + 1);
        RemoteConfig.getInstance().fetchFromRemote();
        ALinely.start(this);
        LooperCrashCatcher.start();
        TimeUtils.getInstance().init();
    }

    public synchronized void InitBilling() {
        RBillHelper.IBillingListener listener_old = new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || RemoteConfig.getInstance().getString(Contants.premium_onetime_id).equalsIgnoreCase(productId)) {
                    ReportUtils.getInstance().report(Contants.oldvip_checkok, null);
                    setVipState(true);
                    ALDataBase.getInstance().init();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        };
        RBillHelper.IBillingListener listener_proxy = new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                String skuName = productId;
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + skuName);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || RemoteConfig.getInstance().getString(Contants.premium_onetime_id).equalsIgnoreCase(productId)) {
                    setVipState(true);
                    ALDataBase.getInstance().init();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                setVipState(isVip);
            }
        };
        RBillHelper.getBill().setBillingListener(listener_old);
        RBillHelper.getBill().setBillingListener(listener_proxy); // 两者设置同一个lister
        RBillHelper.getBill().initBill(); // 先跑本地的，支持老用户查询
    }

    public boolean isMainApp() {
        try {
            if (sApp.getPackageName().equals(Contants.MAIN_PKGNAME)) {
                return true;
            }
        } catch (Exception e) {
        }
        return false;
    }
}
