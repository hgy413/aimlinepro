package com.hj.aimassist.process.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.text.Html;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.RadioButton;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AAAppState;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.bill.AAHPremiumActivity;
import com.hj.aimassist.process.AAScreenLocationManager;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AANotificationUtils;
import com.hj.aimassist.utils.AAWindowManagerUtils;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AAReportUtils;

public class AASettingView extends AABaseFloatingView implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private Switch mAimSwitch;
    private Switch mRefectionSwitch;
    public Switch mThreeLinesSwitch;
    public Switch mVAFullModeSwitch;
    private TextView mTvTip;
    private RadioButton mThinBtn;
    private RadioButton mNormalBtn;
    private RadioButton mBoldBtn;
    private AAAppState mAppState;
    private Button mBtnRestart;
    private Button mBtnReset;

    public AASettingView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.aa_view_settings, this);
        mAimSwitch = inflate.findViewById(R.id.aim_switch);
        mRefectionSwitch = inflate.findViewById(R.id.refection_switch);
        mThreeLinesSwitch = inflate.findViewById(R.id.three_lines_switch);
        mVAFullModeSwitch = inflate.findViewById(R.id.vafullmode_switch);
        mTvTip = findViewById(R.id.tip);
        mThinBtn = inflate.findViewById(R.id.setting_thin);
        mNormalBtn = inflate.findViewById(R.id.setting_normal);
        mBoldBtn = inflate.findViewById(R.id.setting_bold);
        mBtnRestart = inflate.findViewById(R.id.button_restart);
        mBtnReset = inflate.findViewById(R.id.button_reset);
        mAppState = AAMainApp.getApp().getAppState();
        inflate.findViewById(R.id.close).setOnClickListener(v -> removeView());
        if (AACustomUtils.isEnableTrackLine()) {
            mAimSwitch.setChecked(true);
        }
        else {
            mAimSwitch.setChecked(false);
        }
        mAimSwitch.setOnCheckedChangeListener(this);

        if (mAppState.mIsSupportRefect) {
            mRefectionSwitch.setChecked(true);
        } else {
            mRefectionSwitch.setChecked(false);
        }
        mRefectionSwitch.setOnCheckedChangeListener(this);

        if (!AARemoteConfig.getInstance().isSupport3Line()) {
            inflate.findViewById(R.id.rl_three_lines).setVisibility(GONE);
            mThreeLinesSwitch.setChecked(false);
            mAppState.mIsSupportThreeLines = false;
            AAMMKVUtils.putBoolean(AAContant.three_lines, false);
        } else {
            mThreeLinesSwitch.setVisibility(VISIBLE);
            if (mAppState.mIsSupportThreeLines) {
                mThreeLinesSwitch.setChecked(true);
            } else {
                mThreeLinesSwitch.setChecked(false);
            }
        }

        mThreeLinesSwitch.setOnCheckedChangeListener(this);

        if (!AACustomUtils.isSupportVAFullMode()) {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (AAMMKVUtils.getBoolean(AAContant.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
                mAppState.mIsUseAI = true;
                mVAFullModeSwitch.setChecked(false);
            }
        }
        mVAFullModeSwitch.setOnCheckedChangeListener(this);

        if (mAppState.miLineStyle == 2) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(true);
        } else if (mAppState.miLineStyle == 1) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(true);
            mBoldBtn.setChecked(false);
        } else {
            mThinBtn.setChecked(true);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(false);
        }
        mThinBtn.setOnClickListener(this);
        mNormalBtn.setOnClickListener(this);
        mBoldBtn.setOnClickListener(this);
        mBtnRestart.setOnClickListener(this);
        mBtnReset.setOnClickListener(this);
        setTip();
    }

    public void update() {
        mAimSwitch.setOnCheckedChangeListener(null);
        if (AACustomUtils.isEnableTrackLine()) {
            if (!mAimSwitch.isChecked()) {
                mAimSwitch.setChecked(true);
            }
        } else if (mAimSwitch.isChecked()) {
            mAimSwitch.setChecked(false);
        }

        mAimSwitch.setOnCheckedChangeListener(this);
        mRefectionSwitch.setOnCheckedChangeListener(null);
        if (AACustomUtils.isEnableBankShot()) {
            if (!mRefectionSwitch.isChecked()) {
                mRefectionSwitch.setChecked(true);
            }
        } else if (mRefectionSwitch.isChecked()) {
            mRefectionSwitch.setChecked(false);
        }

        mRefectionSwitch.setOnCheckedChangeListener(this);

        mThreeLinesSwitch.setOnCheckedChangeListener(null);
        if (AACustomUtils.isEnableThreeLines()) {
            if (!mThreeLinesSwitch.isChecked()) {
                mThreeLinesSwitch.setChecked(true);
            }
        } else if (mThreeLinesSwitch.isChecked()) {
            mThreeLinesSwitch.setChecked(false);
        }
        mThreeLinesSwitch.setOnCheckedChangeListener(this);
        setWidgetGuidelineStyle(AACustomUtils.getGuideLineStyle());
        setTip();

        mVAFullModeSwitch.setOnCheckedChangeListener(null);
        if (!AACustomUtils.isSupportVAFullMode()) {
            findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (AAMMKVUtils.getBoolean(AAContant.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
                mAppState.mIsUseAI = true;
                mVAFullModeSwitch.setChecked(false);
            }
        }
        mVAFullModeSwitch.setOnCheckedChangeListener(this);
    }

    @Override
    public void initLayoutParams() {
        mLayoutParams = new WindowManager.LayoutParams();
        mLayoutParams.width = WindowManager.LayoutParams.MATCH_PARENT;
        mLayoutParams.height = WindowManager.LayoutParams.MATCH_PARENT;
        mLayoutParams.flags = WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
        // no limit适用于超出屏幕的情况，若添加此flag需要增加边界检测逻辑
        mLayoutParams.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
        mLayoutParams.type = AAWindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 17;
    }

    private void setTip() {
        if (mAppState.mIsScreenshotState) {
            mTvTip.setText(Html.fromHtml(AAMainApp.getApp().getString(R.string.setting_tip)));
            mTvTip.setTextColor(Color.parseColor("#FF808080"));
            mBtnRestart.setVisibility(View.GONE);
        } else {
            mTvTip.setText(R.string.setting_permission_tip);
            mTvTip.setTextColor(Color.parseColor("#FFC00000"));
            if (AARemoteConfig.getInstance().isSupportNotificationRestart()) {
                mBtnRestart.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.button_restart: {
                AANotificationUtils.showRestartNotify();
            }
            break;
            case R.id.button_reset:{
                try {
                    AAScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    AAScreenLocationManager.getInstance().mIsNeedRedect = false;
                    AAMMKVUtils.putString(AAScreenLocationManager.getInstance().formatAnchor(AAMainApp.getApp()), "");
                    AADlgCtrlUtils.showToast("reset line finish");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.setting_bold: {
                if (mAppState.mIsVip || AARemoteConfig.getInstance().isTryVip()) {
                    setWidgetGuidelineStyle(AAContant.thick);
                    AACustomUtils.setGuideLineStyle(AAContant.thick);
                    mAppState.setLineStyle(2);
                    return; // 返回
                }

                setWidgetGuidelineStyle(AAContant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_normal: {
                if (mAppState.mIsVip || AARemoteConfig.getInstance().isTryVip()) {
                    setWidgetGuidelineStyle(AAContant.normal);
                    AACustomUtils.setGuideLineStyle(AAContant.normal);
                    mAppState.setLineStyle(1);
                    return; // 返回
                }

                setWidgetGuidelineStyle(AAContant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_thin: {
                setWidgetGuidelineStyle(AAContant.thin);
                AACustomUtils.setGuideLineStyle(AAContant.thin);
                mAppState.setLineStyle(0);
            }
            break;
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.aim_switch: {
                AAMLog.e("ae_setting", "aim open state:" + isChecked);
                AAReportUtils.getInstance().report(AAContant.settings_dialog_lengthen_trackline_button_click, null);
                if (!isChecked) {
                    AAMMKVUtils.putBoolean(AAContant.lengthen_trackline, false);
                    AAReportUtils.getInstance().report(AAContant.settings_dialog_button_click, null);
                    mAppState.setTraceline(false);
                } else if (mAppState.mIsVip || mAppState.mIsRewardState || AARemoteConfig.getInstance().isTryVip()) {
                    AAMMKVUtils.putBoolean(AAContant.lengthen_trackline, true);
                    Bundle bundle = new Bundle();
                    bundle.putString("switch", "on");
                    AAReportUtils.getInstance().report(AAContant.settings_dialog_lengthen_trackline_status, bundle);
                    mAppState.setTraceline(true);
                } else {
                    mAimSwitch.setOnCheckedChangeListener(null);
                    mAimSwitch.setChecked(false);
                    mAimSwitch.setOnCheckedChangeListener(this);
                    removeView();
                    mAppState.setGamePauseState();
                    // 跳转到付款页面
                    goPay();
                }
            }
            break;
            case R.id.refection_switch: {
                if (!isChecked) {
                    AAMMKVUtils.putBoolean(AAContant.bank_shot, false);
                    mAppState.setRefect(false);
                } else if (mAppState.mIsVip || AARemoteConfig.getInstance().isTryVip()) {
                    AAMMKVUtils.putBoolean(AAContant.bank_shot, true);
                    mAppState.setRefect(true);
                } else {
                    mRefectionSwitch.setOnCheckedChangeListener(null);
                    mRefectionSwitch.setChecked(false);
                    mRefectionSwitch.setOnCheckedChangeListener(this);
                    removeView();
                    mAppState.setGamePauseState();
                    // 跳转到付款页面
                    goPay();
                }
            }
            break;
            case R.id.three_lines_switch: {
                if (!isChecked) {
                    AAMMKVUtils.putBoolean(AAContant.three_lines, false);
                    mAppState.setThreadLines(false);
                } else if (mAppState.mIsVip || AARemoteConfig.getInstance().isTryVip()) {
                    AAMMKVUtils.putBoolean(AAContant.three_lines, true);
                    mAppState.setThreadLines(true);
                } else {
                    mThreeLinesSwitch.setOnCheckedChangeListener(null);
                    mThreeLinesSwitch.setChecked(false);
                    mThreeLinesSwitch.setOnCheckedChangeListener(this);
                    removeView();
                    mAppState.setGamePauseState();
                    // 跳转到付款页面
                    goPay();
                }
            }
            break;
            case R.id.vafullmode_switch: {
                if (mAppState.miCurrentStartType != 1) {
                    mVAFullModeSwitch.setOnCheckedChangeListener(null);
                    mVAFullModeSwitch.setChecked(false);
                    mVAFullModeSwitch.setOnCheckedChangeListener(this);
                    mAppState.mIsUseAI = true;
                    AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
                    AADlgCtrlUtils.showToast("only for virtual start");
                    return;
                } else {
                    if (isChecked) {
                        AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, true);
                        mAppState.mIsUseAI = false;
                    } else {
                        AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
                        mAppState.mIsUseAI = true;
                    }
                }
            }
            break;
        }
    }

    private void goPay() {
        AADlgCtrlUtils.showToast("Need to be a vip!!");
        AAHPremiumActivity.start(this.getContext());
    }

    public void setWidgetGuidelineStyle(String style) {
        if (style.equalsIgnoreCase(AAContant.thick)) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(true);
        } else if (style.equalsIgnoreCase(AAContant.normal)) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(true);
            mBoldBtn.setChecked(false);
        } else { // thin
            mThinBtn.setChecked(true);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(false);
        }
    }
}
