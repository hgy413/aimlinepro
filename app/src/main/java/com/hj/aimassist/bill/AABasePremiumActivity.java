package com.hj.aimassist.bill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.hj.aimassist.AAAppState;
import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AABaseActivity;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAReportUtils;
import com.hj.aimassist.view.AAVIPIntroView;
import com.gw.swipeback.SwipeBackLayout;

public class AABasePremiumActivity extends AABaseActivity {

    private AAVIPIntroView mVipIntroView;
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
        lp.height = (int) (heightPixels * 0.7);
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
        mVipIntroView.setListener(new AAVIPIntroView.VIPCallback() {
            @Override
            public void onPayViClick() {
                AARBillHelper.getBill().payVip(AABasePremiumActivity.this, new AARBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            AADlgCtrlUtils.showToast("购买回调：" + productId);
                        }
                        if (AARemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                            AACustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            AAReportUtils.getInstance().report(AAContant.bill_subscribe_succeed, bundle);
                            AAMainApp.getApp().setVipState(true);
                            AAAppState appState = AAMainApp.getApp().getAppState();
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
                        AAMainApp.getApp().setVipState(isVip);
                        AAAppState appState = AAMainApp.getApp().getAppState();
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
                AARBillHelper.getBill().payOneTime(AABasePremiumActivity.this, new AARBillHelper.IBillingListener() {
                    @Override
                    public void onPurchaseSuccessed(String productId) {
                        if (BuildConfig.DEBUG) {
                            AADlgCtrlUtils.showToast("永久VIP购买回调：" + productId);
                        }
                        if (AARemoteConfig.getInstance().getCheckSubsList().contains(productId)
                                || AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                            AACustomUtils.setPay(true);
                            Bundle bundle = new Bundle();
                            bundle.putString("source", mSource);
                            AAReportUtils.getInstance().report(AAContant.bill_subscribe_succeed, bundle);
                            AAMainApp.getApp().setVipState(true);
                            AAAppState appState = AAMainApp.getApp().getAppState();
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
                        AAMainApp.getApp().setVipState(isVip);
                        AAAppState appState = AAMainApp.getApp().getAppState();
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
                AAReportUtils.getInstance().report(AAContant.premium_page_close_button_click, null);
                AAMainApp.getApp().getAppState().setGameResumeState();
                finish();
                overridePendingTransition(0, 0);
            }
        });
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        AAMainApp.getApp().getAppState().setGameResumeState();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (!AARBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) {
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
