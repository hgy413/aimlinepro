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
        checkRemoteLoad(); // 尝试8次等待远端配置拉取成功
        if (MMKVUtils.getBoolean(Contant.first_splash, true)) {
            MMKVUtils.putBoolean(Contant.first_splash, false);
        }
        ReportUtils.getInstance().report(Contant.app_start,  null);
        ReportUtils.getInstance().report(Contant.splash_page_show,  null);
    }

    public void checkRemoteLoad() {
        if (miTryRemoteLoadCount >= 8 || MainApp.getApp().getAppState().mIsRemoteLoad) {
            if (MainApp.getApp().getAppState().mIsRemoteLoad) {
                Bundle bundle = new Bundle();
                bundle.putString("count",  String.valueOf(miTryRemoteLoadCount));
                ReportUtils.getInstance().report(Contant.app_remote_config_fast_loaded,  bundle);
            }
            startMain();
            return;
        }

        miTryRemoteLoadCount++;
        new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
    }

    private void startMain() {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
        overridePendingTransition(0, 0);
    }
}
