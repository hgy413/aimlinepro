package com.eballtool.aimexpert.activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.MMKVUtils;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.jaeger.library.StatusBarUtil;

import static com.eballtool.aimexpert.utils.Contant.premium_forcecheck;

public class SplashActivity extends BaseActivity {
    private int miTryRemoteLoadCount = 0;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.activity_splash);
        setFullScreenMode(this);
        RelativeLayout rlNotifyGuide = findViewById(R.id.rl_notify_guide);
        if (MMKVUtils.getBoolean(Contant.first_splash, true)) {
            MMKVUtils.putBoolean(Contant.first_splash, false);
        }
        if (MMKVUtils.getBoolean(Contant.show_notify_guide, true)) {
            rlNotifyGuide.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_guide_ok).setOnClickListener(v -> {
                rlNotifyGuide.setVisibility(View.GONE);
                new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
            });
            MMKVUtils.putBoolean(Contant.show_notify_guide, false);
        } else {
            rlNotifyGuide.setVisibility(View.GONE);
            checkRemoteLoad(); // 尝试8次等待远端配置拉取成功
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
            } else {
                ReportUtils.getInstance().report(Contant.app_remote_config_failed_loaded,  null);
                // 防止远程配置没有拉取成功的状态，也就是不会走addOnCompleteListener回调
                if (RemoteConfig.getInstance().getBoolean(premium_forcecheck)) {
                    Log.e("RC", "fc0");
                    MMKVUtils.putBoolean(Contant.pay_status, false);
                }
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
