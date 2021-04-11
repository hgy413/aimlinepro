package com.lj.aimlinepro.bill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.activity.APBaseActivity;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.view.APVIPIntroView;
import com.gw.swipeback.SwipeBackLayout;

public class APBasePremiumActivity extends APBaseActivity {

    private APVIPIntroView mVipIntroView;
    private String mSource;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        overridePendingTransition(R.anim.ae_slide_bottom_in, R.anim.ae_slide_bottom_out);
        setContentView(R.layout.aa_activity_premium);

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
        mVipIntroView.setListener(new APVIPIntroView.VIPCallback() {
            @Override
            public void onPayViClick() {
                APRBillHelper.getBill2().payVip(APBasePremiumActivity.this, new APRBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            APDlgCtrlUtils.showToast("购买回调：" + productId);
                        }
                        if (APRemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || APRemoteConfig.getInstance().getString(APContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                            APCustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            APReportUtils.getInstance().report(APContant.bill_subscribe_succeed, bundle);
                            APMainApp.getApp().setVipState(true);
                            APAppState appState = APMainApp.getApp().getAppState();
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
                        APMainApp.getApp().setVipState(isVip);
                        APAppState appState = APMainApp.getApp().getAppState();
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
                APRBillHelper.getBill2().payOneTime(APBasePremiumActivity.this, new APRBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            APDlgCtrlUtils.showToast("永久VIP购买回调：" + productId);
                        }
                        if (APRemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || APRemoteConfig.getInstance().getString(APContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                            APCustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            APReportUtils.getInstance().report(APContant.bill_subscribe_succeed, bundle);
                            APMainApp.getApp().setVipState(true);
                            APAppState appState = APMainApp.getApp().getAppState();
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
                        APMainApp.getApp().setVipState(isVip);
                        APAppState appState = APMainApp.getApp().getAppState();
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
                APReportUtils.getInstance().report(APContant.premium_page_close_button_click, null);
                APMainApp.getApp().getAppState().setGameResumeState();
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        APMainApp.getApp().getAppState().setGameResumeState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (!APRBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) {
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
