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

import com.hj.aimassist.MainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AppState;
import com.hj.aimassist.RemoteConfig;
import com.hj.aimassist.bill.HorizontalPremiumActivity;
import com.hj.aimassist.process.ScreenLocationManager;
import com.hj.aimassist.utils.DlgCtrlUtils;
import com.hj.aimassist.utils.NotificationUtils;
import com.hj.aimassist.utils.WindowManagerUtils;
import com.hj.aimassist.utils.Contant;
import com.hj.aimassist.utils.CustomUtils;
import com.hj.aimassist.utils.MLog;
import com.hj.aimassist.utils.MMKVUtils;
import com.hj.aimassist.utils.ReportUtils;

public class SettingView extends BaseFloatingView implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private Switch mAimSwitch;
    private Switch mRefectionSwitch;
    public Switch mThreeLinesSwitch;
    private TextView mTvTip;
    private RadioButton mThinBtn;
    private RadioButton mNormalBtn;
    private RadioButton mBoldBtn;
    private AppState mAppState;
    private Button mBtnRestart;
    private Button mBtnReset;

    public SettingView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.aa_view_settings, this);
        mAimSwitch = inflate.findViewById(R.id.aim_switch);
        mRefectionSwitch = inflate.findViewById(R.id.refection_switch);
        mThreeLinesSwitch = inflate.findViewById(R.id.three_lines_switch);
        mTvTip = findViewById(R.id.tip);
        mThinBtn = inflate.findViewById(R.id.setting_thin);
        mNormalBtn = inflate.findViewById(R.id.setting_normal);
        mBoldBtn = inflate.findViewById(R.id.setting_bold);
        mBtnRestart = inflate.findViewById(R.id.button_restart);
        mBtnReset = inflate.findViewById(R.id.button_reset);
        mAppState = MainApp.getApp().getAppState();
        inflate.findViewById(R.id.close).setOnClickListener(v -> removeView());
        if (CustomUtils.isEnableTrackLine()) {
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

        if (!RemoteConfig.getInstance().isSupport3Line()) {
            inflate.findViewById(R.id.rl_three_lines).setVisibility(GONE);
            mThreeLinesSwitch.setChecked(false);
            mAppState.mIsSupportThreeLines = false;
            MMKVUtils.putBoolean(Contant.three_lines, false);
        } else {
            mThreeLinesSwitch.setVisibility(VISIBLE);
            if (mAppState.mIsSupportThreeLines) {
                mThreeLinesSwitch.setChecked(true);
            } else {
                mThreeLinesSwitch.setChecked(false);
            }
        }

        mThreeLinesSwitch.setOnCheckedChangeListener(this);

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
        if (CustomUtils.isEnableTrackLine()) {
            if (!mAimSwitch.isChecked()) {
                mAimSwitch.setChecked(true);
            }
        } else if (mAimSwitch.isChecked()) {
            mAimSwitch.setChecked(false);
        }

        mAimSwitch.setOnCheckedChangeListener(this);
        mRefectionSwitch.setOnCheckedChangeListener(null);
        if (CustomUtils.isEnableBankShot()) {
            if (!mRefectionSwitch.isChecked()) {
                mRefectionSwitch.setChecked(true);
            }
        } else if (mRefectionSwitch.isChecked()) {
            mRefectionSwitch.setChecked(false);
        }

        mRefectionSwitch.setOnCheckedChangeListener(this);

        mThreeLinesSwitch.setOnCheckedChangeListener(null);
        if (CustomUtils.isEnableThreeLines()) {
            if (!mThreeLinesSwitch.isChecked()) {
                mThreeLinesSwitch.setChecked(true);
            }
        } else if (mThreeLinesSwitch.isChecked()) {
            mThreeLinesSwitch.setChecked(false);
        }
        mThreeLinesSwitch.setOnCheckedChangeListener(this);

        setWidgetGuidelineStyle(CustomUtils.getGuideLineStyle());
        setTip();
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
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 17;
    }

    private void setTip() {
        if (mAppState.mIsScreenshotState) {
            mTvTip.setText(Html.fromHtml(MainApp.getApp().getString(R.string.setting_tip)));
            mTvTip.setTextColor(Color.parseColor("#FF808080"));
            mBtnRestart.setVisibility(View.GONE);
        } else {
            mTvTip.setText(R.string.setting_permission_tip);
            mTvTip.setTextColor(Color.parseColor("#FFC00000"));
            if (RemoteConfig.getInstance().isSupportNotificationRestart()) {
                mBtnRestart.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.button_restart: {
                NotificationUtils.showRestartNotify();
            }
            break;
            case R.id.button_reset:{
                try {
                    ScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    ScreenLocationManager.getInstance().mIsNeedRedect = false;
                    MMKVUtils.putString(ScreenLocationManager.getInstance().formatAnchor(MainApp.getApp()), "");
                    DlgCtrlUtils.showToast("reset line finish");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.setting_bold: {
                if (mAppState.mIsVip) {
                    setWidgetGuidelineStyle(Contant.thick);
                    CustomUtils.setGuideLineStyle(Contant.thick);
                    mAppState.setLineStyle(2);
                    return; // 返回
                }

                setWidgetGuidelineStyle(Contant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_normal: {
                if (mAppState.mIsVip) {
                    setWidgetGuidelineStyle(Contant.normal);
                    CustomUtils.setGuideLineStyle(Contant.normal);
                    mAppState.setLineStyle(1);
                    return; // 返回
                }

                setWidgetGuidelineStyle(Contant.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_thin: {
                setWidgetGuidelineStyle(Contant.thin);
                CustomUtils.setGuideLineStyle(Contant.thin);
                mAppState.setLineStyle(0);
            }
            break;
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        switch (buttonView.getId()) {
            case R.id.aim_switch: {
                MLog.e("ae_setting", "aim open state:" + isChecked);
                ReportUtils.getInstance().report(Contant.settings_dialog_lengthen_trackline_button_click, null);
                if (!isChecked) {
                    MMKVUtils.putBoolean(Contant.lengthen_trackline, false);
                    ReportUtils.getInstance().report(Contant.settings_dialog_button_click, null);
                    mAppState.setTraceline(false);
                } else if (mAppState.mIsVip || mAppState.mIsRewardState) {
                    MMKVUtils.putBoolean(Contant.lengthen_trackline, true);
                    Bundle bundle = new Bundle();
                    bundle.putString("switch", "on");
                    ReportUtils.getInstance().report(Contant.settings_dialog_lengthen_trackline_status, bundle);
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
                    MMKVUtils.putBoolean(Contant.bank_shot, false);
                    mAppState.setRefect(false);
                } else if (mAppState.mIsVip) {
                    MMKVUtils.putBoolean(Contant.bank_shot, true);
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
                    MMKVUtils.putBoolean(Contant.three_lines, false);
                    mAppState.setThreadLines(false);
                } else if (mAppState.mIsVip) {
                    MMKVUtils.putBoolean(Contant.three_lines, true);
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
        }
    }

    private void goPay() {
        DlgCtrlUtils.showToast("Need to be a vip!!");
        HorizontalPremiumActivity.start(this.getContext());
    }

    public void setWidgetGuidelineStyle(String style) {
        if (style.equalsIgnoreCase(Contant.thick)) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(true);
        } else if (style.equalsIgnoreCase(Contant.normal)) {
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
