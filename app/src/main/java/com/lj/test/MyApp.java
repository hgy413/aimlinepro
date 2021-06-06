package com.lj.test;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import androidx.appcompat.app.AppCompatDelegate;
import androidx.multidex.MultiDexApplication;

import com.aimline.pro.client.Reflection;
import com.aimline.pro.client.core.PCore;
import com.lj.aimlinelz.engine.ALSetting;
import com.lj.aimlinelz.utils.MMKVUtils;

public class MyApp extends MultiDexApplication {
    private static final String TAG = "MyApp";
    private static volatile MyApp sApp;
    private Handler mHandler;

    public static MyApp getApp() {
        return sApp;
    }

    public void post(Runnable runnable) {
        synchronized (this) {
            if (mHandler == null) {
                mHandler = new Handler(Looper.getMainLooper());
            }
            mHandler.post(runnable);
        }
    }

    public void postDelayed(Runnable runnable, long delayMillis) {
        synchronized (this) {
            if (mHandler == null) {
                mHandler = new Handler(Looper.getMainLooper());
            }
            mHandler.postDelayed(runnable, delayMillis);
        }
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        sApp = this;
        Reflection.unseal(base);
        Reflection.closeAndroidPDialog();
        try {
            PCore.get().startup(base, new ALSetting());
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
        MMKVUtils.init(this);
        PCore.get().initialize(new PCore.VirtualInitializer() {
            @Override
            public void onMainProcess() {
                AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
                PCore.get().waitForEngine();
                initMain();
            }

            @Override
            public void onVirtualProcess() {

            }

            @Override
            public void onServerProcess() {

            }
        });
    }

    private void initMain() {
        mHandler = new Handler(Looper.getMainLooper());

        // todo
    }
}
