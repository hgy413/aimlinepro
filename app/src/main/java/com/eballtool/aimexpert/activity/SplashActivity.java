package com.eballtool.aimexpert.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.jaeger.library.StatusBarUtil;

public class SplashActivity extends BaseActivity {
    private int miTryRemoteLoadCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.activity_splash);
        setFullScreenMode(this);
        if (MMKVUtils.getBoolean(Contant.first_splash, true)) {
            MMKVUtils.putBoolean(Contant.first_splash, false);
            checkRemoteLoad(); // 首次尝试8次拉取远端配置
        } else {
            new Handler().postDelayed(() -> {
                startMain();
            }, 2000);
        }
        ReportUtils.getInstance().report(Contant.app_start,  null);
        ReportUtils.getInstance().report(Contant.splash_page_show,  null);
    }

    public void checkRemoteLoad() {
        if (miTryRemoteLoadCount >= 8 || MainApp.getApp().getAppState().mIsRemoteLoad) {
            if (MainApp.getApp().getAppState().mIsRemoteLoad) {
                ReportUtils.getInstance().report(Contant.app_remote_config_fast_loaded,  null);
            }
            startMain();
            return;
        }

        miTryRemoteLoadCount++;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                checkRemoteLoad();
            }
        }, 1000L);
    }

    private void startMain() {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
    }
}
