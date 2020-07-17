package com.eballtool.aimexpert.bill;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.activity.BaseActivity;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.ReportUtils;
import com.eballtool.aimexpert.view.VIPIntroView;
import com.jaeger.library.StatusBarUtil;

public class BasePremiumActivity extends BaseActivity {

    private VIPIntroView mVipIntroView;
    private String mSource;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setFullScreenModeSafe();
        setContentView(R.layout.activity_premium);
        Intent intent = getIntent();
        if (intent != null) {
            setSource(intent.getStringExtra("source"));
        }

        mVipIntroView = findViewById(R.id.vip_parent_view);
        mVipIntroView.setListener(() -> {
            // 让floatingball出现
            ReportUtils.getInstance().report(Contant.premium_page_close_button_click, null);
            MainApp.getApp().getAppState().setGameResumeState();
            finish();
            overridePendingTransition(0, 0);
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        MainApp.getApp().getAppState().setGameResumeState();
    }

    public void setSource(String source) {
        if (source == null) {
            mSource = "unknown";
        } else {
            mSource = source;
        }
    }
}
