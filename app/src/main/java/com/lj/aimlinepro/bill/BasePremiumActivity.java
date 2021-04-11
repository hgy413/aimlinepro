package com.lj.aimlinepro.bill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.AppState;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.RemoteConfig;
import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.activity.BaseActivity;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.DlgCtrlUtils;
import com.lj.aimlinepro.utils.ReportUtils;
import com.lj.aimlinepro.view.VIPIntroView;
import com.gw.swipeback.SwipeBackLayout;

public class BasePremiumActivity extends BaseActivity {

    private VIPIntroView mVipIntroView;
    private String mSource;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.slide_bottom_in, R.anim.slide_bottom_out);
        setContentView(R.layout.activity_premium);

        int heightPixels = getResources()
                .getDisplayMetrics().heightPixels;

        Window win = this.getWindow();
        WindowManager.LayoutParams lp = win.getAttributes();
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = (int) (heightPixels * 0.9);
        lp.gravity = Gravity.BOTTOM;
        win.setAttributes(lp);

        SwipeBackLayout swipeBackLayout = new SwipeBackLayout(this);
        swipeBackLayout.attachToActivity(this);
        swipeBackLayout.setDirectionMode(SwipeBackLayout.FROM_TOP);
        swipeBackLayout.setMaskAlpha(0);

        Intent intent = getIntent();
        if (intent != null) {
            setSource(intent.getStringExtra("source"));
        }

        mVipIntroView = findViewById(R.id.vip_parent_view);
        mVipIntroView.setListener(new VIPIntroView.VIPCallback() {
            @Override
            public void onPayViClick() {
                RBillHelper.getBill2().payVip(BasePremiumActivity.this, new RBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            DlgCtrlUtils.showToast("购买回调：" + productId);
                        }
                        if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || RemoteConfig.getInstance().getString(Contants.premium_onetime_id).equalsIgnoreCase(productId)) {
                            CustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            ReportUtils.getInstance().report(Contants.bill_subscribe_succeed, bundle);
                            MainApp.getApp().setVipState(true);
                            AppState appState = MainApp.getApp().getAppState();
                            appState.setTraceline(true);
                            appState.setRefect(true);
                            appState.setLineStyle(1);
                            appState.setGameResumeState();
                        }
                        finish();
                        overridePendingTransition(0, 0);
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        MainApp.getApp().setVipState(isVip);
                        AppState appState = MainApp.getApp().getAppState();
                        if (isVip) {
                            appState.setTraceline(true);
                            appState.setRefect(true);
                            appState.setLineStyle(1);
                            appState.setGameResumeState();
                            finish();
                            overridePendingTransition(0, 0);
                        } else {
                            appState.setTraceline(false);
                            appState.setRefect(false);
                            appState.setLineStyle(0);
                            appState.setGamePauseState();
                        }
                    }
                });
            }

            @Override
            public void onPayOneTimeClick() {
                RBillHelper.getBill2().payOneTime(BasePremiumActivity.this, new RBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            DlgCtrlUtils.showToast("永久VIP购买回调：" + productId);
                        }
                        if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || RemoteConfig.getInstance().getString(Contants.premium_onetime_id).equalsIgnoreCase(productId)) {
                            CustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            ReportUtils.getInstance().report(Contants.bill_subscribe_succeed, bundle);
                            MainApp.getApp().setVipState(true);
                            AppState appState = MainApp.getApp().getAppState();
                            appState.setTraceline(true);
                            appState.setRefect(true);
                            appState.setLineStyle(1);
                            appState.setGameResumeState();
                        }
                        finish();
                        overridePendingTransition(0, 0);
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        MainApp.getApp().setVipState(isVip);
                        AppState appState = MainApp.getApp().getAppState();
                        if (isVip) {
                            appState.setTraceline(true);
                            appState.setRefect(true);
                            appState.setLineStyle(1);
                            appState.setGameResumeState();
                            finish();
                            overridePendingTransition(0, 0);
                        } else {
                            appState.setTraceline(false);
                            appState.setRefect(false);
                            appState.setLineStyle(0);
                            appState.setGamePauseState();
                        }
                    }
                });
            }

            @Override
            public void onCloseClick() {
                // 让floatingball出现
                ReportUtils.getInstance().report(Contants.premium_page_close_button_click, null);
                MainApp.getApp().getAppState().setGameResumeState();
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        MainApp.getApp().getAppState().setGameResumeState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (!RBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mVipIntroView != null) {
            mVipIntroView.onPause();
        }
    }

    public void setSource(String source) {
        if (source == null) {
            mSource = "unknown";
        } else {
            mSource = source;
        }
    }

    public String getSource() {
        return mSource == null ? "" : mSource;
    }
}
