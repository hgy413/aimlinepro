package com.lj.aimlinelz.cmd.proxy;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.aimline.pro.helper.compat.BundleCompat;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;

public class ProxyActivity extends Activity {
    public static final String TAG = "PayActivity_aim";
    private static final String tag_isonetime = "isonetime";
    private static final String tag_isonlycheck = "isonlycheck";
    private static final String tag_subname = "subname";
    private static final String tag_callback = "callback";

    private IActivityResult mCallBack;
    private String mSubName;
    private boolean mIsOneTime;
    private boolean mIsOnlyCheck;

    public static class CMD {
        public static final int CMD_PAYVIP_REQUEST = 101;
    }

    public static class CMDRESULT { // 来自代理包的返回
        public static final int CMDRESULT_PAYVIP_CHECK_IS_VIP = 1;
        public static final int CMDRESULT_PAYVIP_SUCESSED = 2;
        public static final int CMDRESULT_PAYVIP_FAILED = 3;

        public static final int CMDRESULT_PAYVIP_NOINSTALL = 99;
        public static final int CMDRESULT_PAYVIP_NEEDUPDATE = 100;
    }

    public static void payVip(boolean isOneTime, boolean isOnlyCheck, String subName, IActivityResult callback) {
        if (!CustomUtils.isAppInstalled(MainApp.getApp(), RemoteConfig.getInstance().getString(Contants.proxy_pkgname))) {
            try {
                callback.onResult(CMD.CMD_PAYVIP_REQUEST, CMDRESULT.CMDRESULT_PAYVIP_NOINSTALL, null);
            } catch (Throwable e) {
                //
            }
        } else if (CustomUtils.isNeedUpdateProxyPkg()) {
            try {
                callback.onResult(CMD.CMD_PAYVIP_REQUEST, CMDRESULT.CMDRESULT_PAYVIP_NEEDUPDATE, null);
            } catch (Throwable e) {
                //
            }
        } else {
            try {
                Intent intent = new Intent(MainApp.getApp(), ProxyActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.putExtra(tag_isonetime, isOneTime);
                intent.putExtra(tag_isonlycheck, isOnlyCheck);
                intent.putExtra(tag_subname, subName);
                BundleCompat.putBinder(intent, tag_callback, callback.asBinder());
                MainApp.getApp().startActivity(intent);
            } catch (Exception e) {
                //
            }
        }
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

        try {
            mCallBack = IActivityResult.Stub.asInterface(binder);
            mIsOnlyCheck = intent.getBooleanExtra(tag_isonlycheck, false);
            String proxyPkgName = RemoteConfig.getInstance().getString(Contants.proxy_pkgname);
            String proxyClsName = RemoteConfig.getInstance().getString(Contants.proxy_clsname);
            Intent toIntent = new Intent();
            if (!mIsOnlyCheck) {
                mSubName = intent.getStringExtra(tag_subname);
                mIsOneTime = intent.getBooleanExtra(tag_isonetime, false);
                toIntent.putExtra(tag_subname, mSubName.replace("aimlinely", Contants.PROXY_SUBNAME));
                toIntent.putExtra(tag_isonetime, mIsOneTime);
            }
            toIntent.putExtra(tag_isonlycheck, mIsOnlyCheck);
            toIntent.setClassName(proxyPkgName, proxyClsName);

            startActivityForResult(toIntent, CMD.CMD_PAYVIP_REQUEST);
            overridePendingTransition(0, 0);
        } catch (Throwable ignore) {
            if (mCallBack != null) {
                try {
                    mCallBack.onResult(CMD.CMD_PAYVIP_REQUEST, CMDRESULT.CMDRESULT_PAYVIP_FAILED, null);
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