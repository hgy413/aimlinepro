package com.hj.assistpro.cmd.proxy;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.aimassist.pro.helper.compat.BundleCompat;
import com.hj.assistpro.APMainApp;
import com.hj.assistpro.APRemoteConfig;
import com.hj.assistpro.utils.APContant;

public class ProxyActivity extends Activity {
    private static final String TAG = "PayActivity_aim";
    private static final String tag_ismain = "ismain";
    private static final String tag_isonetime = "tag_isonetime";
    private static final String tag_subname = "subname";
    private static final String tag_callback = "callback";

    private static final int payvip_requestcode = 123;
    private static final int payvip_resultcode = 99;
    private IActivityResult mCallBack;
    private String mSubName;
    private boolean mIsFromMain;
    private boolean mIsOneTime;

    public static void payVip(boolean isFromMain, boolean isOneTime, String subName, IActivityResult callback) {
        Intent intent = new Intent(APMainApp.getApp(), ProxyActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra(tag_ismain, isFromMain);
        intent.putExtra(tag_isonetime, isOneTime);
        intent.putExtra(tag_subname, subName);
        BundleCompat.putBinder(intent, tag_callback, callback.asBinder());
        APMainApp.getApp().startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent == null) {
            finish();
            return;
        }

        IBinder binder = BundleCompat.getBinder(intent, tag_callback);
        if (binder == null) {
            finish();
            return;
        }
        mCallBack = IActivityResult.Stub.asInterface(binder);
        mSubName = intent.getStringExtra(tag_subname);
        mIsFromMain = intent.getBooleanExtra(tag_ismain, true);
        mIsOneTime = intent.getBooleanExtra(tag_isonetime, false);
        String proxyPkgName = APRemoteConfig.getInstance().getString(APContant.proxy_pkgname);
        Intent toIntent = new Intent();
        toIntent.putExtra(tag_subname, mSubName.replace("aimassist", "custom"));
        toIntent.putExtra(tag_ismain, mIsFromMain);
        toIntent.putExtra(tag_isonetime, mIsOneTime);
        toIntent.setClassName(proxyPkgName, "com.custom.PayActivity");

        try {
            startActivityForResult(toIntent, payvip_requestcode);
            overridePendingTransition(0, 0);
        } catch (Throwable ignore) {
            if (mCallBack != null) {
                try {
                    mCallBack.onResult(payvip_requestcode, payvip_resultcode, null);
                } catch (Throwable e) {
                    //
                }
            }
            finish();
        }
    }


    @Override
    protected void onPause() {
        overridePendingTransition(0, 0);
        super.onPause();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.e(TAG, "[onActivityResult] requestCode:" + requestCode + " resultCode:" + resultCode);
        if (mCallBack != null) {
            try {
                mCallBack.onResult(requestCode, resultCode, data);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        finish();
    }
}