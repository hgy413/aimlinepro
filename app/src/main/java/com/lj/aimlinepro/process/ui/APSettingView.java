package com.lj.aimlinepro.process.ui;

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

import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.bill.APHPremiumActivity;
import com.lj.aimlinepro.process.APScreenLocationManager;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APMMKVUtils;
import com.lj.aimlinepro.utils.APNotificationUtils;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.utils.APWindowManagerUtils;
import com.lj.aimlinepro.R;

public class APSettingView extends APBaseFloatingView implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private Switch mAimSwitch;
    private Switch mRefectionSwitch;
    public Switch mThreeLinesSwitch;
    public Switch mVAFullModeSwitch;
    private TextView mTvTip;
    private RadioButton mThinBtn;
    private RadioButton mNormalBtn;
    private RadioButton mBoldBtn;
    private APAppState mAppState;
    private Button mBtnRestart;
    private Button mBtnReset;

    public APSettingView(@NonNull Context context) {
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
        mAppState = APMainApp.getApp().getAppState();
        inflate.findViewById(R.id.close).setOnClickListener(v -> removeView());
        if (APCustomUtils.isEnableTrackLine()) {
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

        if (!APRemoteConfig.getInstance().isSupport3Line()) {
            inflate.findViewById(R.id.rl_three_lines).setVisibility(GONE);
            mThreeLinesSwitch.setChecked(false);
            mAppState.mIsSupportThreeLines = false;
            APMMKVUtils.putBoolean(APContant.three_lines, false);
        } else {
            mThreeLinesSwitch.setVisibility(VISIBLE);
            if (mAppState.mIsSupportThreeLines) {
                mThreeLinesSwitch.setChecked(true);
            } else {
                mThreeLinesSwitch.setChecked(false);
            }
        }

        mThreeLinesSwitch.setOnCheckedChangeListener(this);

        if (!APCustomUtils.isSupportVAFullMode()) {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (APMMKVUtils.getBoolean(APContant.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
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
        if (APCustomUtils.isEnableTrackLine()) {
            if (!mAimSwitch.isChecked()) {
                mAimSwitch.setChecked(true);
            }
        } else if (mAimSwitch.isChecked()) {
            mAimSwitch.setChecked(false);
        }

        mAimSwitch.setOnCheckedChangeListener(this);
        mRefectionSwitch.setOnCheckedChangeListener(null);
        if (APCustomUtils.isEnableBankShot()) {
            if (!mRefectionSwitch.isChecked()) {
                mRefectionSwitch.setChecked(true);
            }
        } else if (mRefectionSwitch.isChecked()) {
            mRefectionSwitch.setChecked(false);
        }

        mRefectionSwitch.setOnCheckedChangeListener(this);

        mThreeLinesSwitch.setOnCheckedChangeListener(null);
        if (APCustomUtils.isEnableThreeLines()) {
            if (!mThreeLinesSwitch.isChecked()) {
                mThreeLinesSwitch.setChecked(true);
            }
        } else if (mThreeLinesSwitch.isChecked()) {
            mThreeLinesSwitch.setChecked(false);
        }
        mThreeLinesSwitch.setOnCheckedChangeListener(this);
        setWidgetGuidelineStyle(APCustomUtils.getGuideLineStyle());
        setTip();

        mVAFullModeSwitch.setOnCheckedChangeListener(null);
        if (!APCustomUtils.isSupportVAFullMode()) {
            findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (APMMKVUtils.getBoolean(APContant.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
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
        mLayoutParams.type = APWindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 17;
    }

    private void setTip() {
        if (mAppState.mIsScreenshotState) {
            mTvTip.setText(Html.fromHtml(APMainApp.getApp().getString(R.string.setting_tip)));
            mTvTip.setTextColor(Color.parseColor("#FF808080"));
            mBtnRestart.setVisibility(View.GONE);
        } else {
            mTvTip.setText(R.string.setting_permission_tip);
            mTvTip.setTextColor(Color.parseColor("#FFC00000"));
            if (APRemoteConfig.getInstance().isSupportNotificationRestart()) {
                mBtnRestart.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.button_restart: {
                APNotificationUtils.showRestartNotify();
            }
            break;
            case R.id.button_reset:{
                try {
                    APScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    APScreenLocationManager.getInstance().mIsNeedRedect = false;
                    APMMKVUtils.putString(APScreenLocationManager.getInstance().formatAnchor(APMainApp.getApp()), "");
                    APDlgCtrlUtils.showToast("reset line finish");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.setting_bold: {
                if (mAppState.mIsVip || APRemoteConfig.getInstance().isTryVip()) {
                    setWidgetGuidelineStyle(APContant.thick);
                    APCustomUtils.setGuideLineStyle(APContant.thick);
                    mAppState.setLineStyle(2);
                    return; // 返回
                }

                setWidgetGuidelineStyle(APContant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_normal: {
                if (mAppState.mIsVip || APRemoteConfig.getInstance().isTryVip()) {
                    setWidgetGuidelineStyle(APContant.normal);
                    APCustomUtils.setGuideLineStyle(APContant.normal);
                    mAppState.setLineStyle(1);
                    return; // 返回
                }

                setWidgetGuidelineStyle(APContant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_thin: {
                setWidgetGuidelineStyle(APContant.thin);
                APCustomUtils.setGuideLineStyle(APContant.thin);
                mAppState.setLineStyle(0);
            }
            break;
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.aim_switch: {
                APMLog.e("ae_setting", "aim open state:" + isChecked);
                APReportUtils.getInstance().report(APContant.settings_dialog_lengthen_trackline_button_click, null);
                if (!isChecked) {
                    APMMKVUtils.putBoolean(APContant.lengthen_trackline, false);
                    APReportUtils.getInstance().report(APContant.settings_dialog_button_click, null);
                    mAppState.setTraceline(false);
                } else {
                    APMMKVUtils.putBoolean(APContant.lengthen_trackline, true);
                    Bundle bundle = new Bundle();
                    bundle.putString("switch", "on");
                    APReportUtils.getInstance().report(APContant.settings_dialog_lengthen_trackline_status, bundle);
                    mAppState.setTraceline(true);
                }
            }
            break;
            case R.id.refection_switch: {
                if (!isChecked) {
                    APMMKVUtils.putBoolean(APContant.bank_shot, false);
                    mAppState.setRefect(false);
                } else if (mAppState.mIsVip || APRemoteConfig.getInstance().isTryVip()) {
                    APMMKVUtils.putBoolean(APContant.bank_shot, true);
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
                    APMMKVUtils.putBoolean(APContant.three_lines, false);
                    mAppState.setThreadLines(false);
                } else if (mAppState.mIsVip || APRemoteConfig.getInstance().isTryVip()) {
                    APMMKVUtils.putBoolean(APContant.three_lines, true);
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
                    APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
                    APDlgCtrlUtils.showToast("only for virtual start");
                    return;
                } else {
                    if (isChecked) {
                        APMMKVUtils.putBoolean(APContant.vafullmode_lines, true);
                        mAppState.mIsUseAI = false;
                    } else {
                        APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
                        mAppState.mIsUseAI = true;
                    }
                }
            }
            break;
        }
    }

    private void goPay() {
        APDlgCtrlUtils.showToast("Need to be a vip!!");
        APHPremiumActivity.start(this.getContext());
    }

    public void setWidgetGuidelineStyle(String style) {
        if (style.equalsIgnoreCase(APContant.thick)) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(true);
        } else if (style.equalsIgnoreCase(APContant.normal)) {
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
