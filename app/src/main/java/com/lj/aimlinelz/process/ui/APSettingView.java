package com.lj.aimlinelz.process.ui;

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

import com.lj.aimlinelz.AppState;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.bill.ALHVipActivity;
import com.lj.aimlinelz.process.ScreenLocationManager;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.NotificationUtils;
import com.lj.aimlinelz.utils.ReportUtils;
import com.lj.aimlinelz.utils.WindowManagerUtils;
import com.lj.aimlinelz.R;

public class APSettingView extends BaseFloatingView implements View.OnClickListener, CompoundButton.OnCheckedChangeListener {
    private Switch mAimSwitch;
    private Switch mRefectionSwitch;
    public Switch mThreeLinesSwitch;
    public Switch mFourLinesSwitch;
    public Switch mVAFullModeSwitch;
    private TextView mTvTip;
    private RadioButton mThinBtn;
    private RadioButton mNormalBtn;
    private RadioButton mBoldBtn;
    private AppState mAppState;
    private Button mBtnRestart;
    private Button mBtnReset;

    public APSettingView(@NonNull Context context) {
        super(context);
        View inflate = FrameLayout.inflate(context, R.layout.view_settings, this);
        mAimSwitch = inflate.findViewById(R.id.aim_switch);
        mRefectionSwitch = inflate.findViewById(R.id.refection_switch);
        mThreeLinesSwitch = inflate.findViewById(R.id.three_lines_switch);
        mFourLinesSwitch = inflate.findViewById(R.id.four_lines_switch);
        mVAFullModeSwitch = inflate.findViewById(R.id.vafullmode_switch);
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
            MMKVUtils.putBoolean(Contants.three_lines, false);
        } else {
            mThreeLinesSwitch.setVisibility(VISIBLE);
            if (mAppState.mIsSupportThreeLines) {
                mThreeLinesSwitch.setChecked(true);
            } else {
                mThreeLinesSwitch.setChecked(false);
            }
        }

        mThreeLinesSwitch.setOnCheckedChangeListener(this);
        mFourLinesSwitch.setOnCheckedChangeListener(this);
        MMKVUtils.putBoolean(Contants.four_lines, mFourLinesSwitch.isChecked());

        if (!CustomUtils.isSupportVAFullMode()) {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            inflate.findViewById(R.id.rl_four_lines).setVisibility(GONE);
            MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            inflate.findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            inflate.findViewById(R.id.rl_four_lines).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (MMKVUtils.getBoolean(Contants.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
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

        mVAFullModeSwitch.setOnCheckedChangeListener(null);
        if (!CustomUtils.isSupportVAFullMode()) {
            findViewById(R.id.rl_vafullmode).setVisibility(GONE);
            MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
            mAppState.mIsUseAI = true;
            mVAFullModeSwitch.setChecked(false);
        } else {
            findViewById(R.id.rl_vafullmode).setVisibility(VISIBLE);
            if (mAppState.miCurrentStartType == 1) {
                if (MMKVUtils.getBoolean(Contants.vafullmode_lines, false)) {
                    mAppState.mIsUseAI = false;
                    mVAFullModeSwitch.setChecked(true);
                } else {
                    mAppState.mIsUseAI = true;
                    mVAFullModeSwitch.setChecked(false);
                }
            } else {
                MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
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
        mLayoutParams.type = WindowManagerUtils.getType();
        mLayoutParams.format = PixelFormat.RGBA_8888;
        mLayoutParams.gravity = 17;
    }

    private void setTip() {
        if (mAppState.mIsScreenshotState || mAppState.mIsDisableAI) {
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
                    setWidgetGuidelineStyle(Contants.thick);
                    CustomUtils.setGuideLineStyle(Contants.thick);
                    mAppState.setLineStyle(2);
                    return; // 返回
                }

                setWidgetGuidelineStyle(Contants.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_normal: {
                if (mAppState.mIsVip) {
                    setWidgetGuidelineStyle(Contants.normal);
                    CustomUtils.setGuideLineStyle(Contants.normal);
                    mAppState.setLineStyle(1);
                    return; // 返回
                }

                setWidgetGuidelineStyle(Contants.thin);
                removeView();
                mAppState.setGamePauseState();
                // 跳转到付款页面
                goPay();
            }
            break;
            case R.id.setting_thin: {
                setWidgetGuidelineStyle(Contants.thin);
                CustomUtils.setGuideLineStyle(Contants.thin);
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
                ReportUtils.getInstance().report(Contants.settings_dialog_lengthen_trackline_button_click, null);
                if (!isChecked) {
                    MMKVUtils.putBoolean(Contants.lengthen_trackline, false);
                    ReportUtils.getInstance().report(Contants.settings_dialog_button_click, null);
                    mAppState.setTraceline(false);
                } else {
                    MMKVUtils.putBoolean(Contants.lengthen_trackline, true);
                    Bundle bundle = new Bundle();
                    bundle.putString("switch", "on");
                    ReportUtils.getInstance().report(Contants.settings_dialog_lengthen_trackline_status, bundle);
                    mAppState.setTraceline(true);
                }
            }
            break;
            case R.id.refection_switch: {
                if (!isChecked) {
                    MMKVUtils.putBoolean(Contants.bank_shot, false);
                    mAppState.setRefect(false);
                } else if (mAppState.mIsVip) {
                    MMKVUtils.putBoolean(Contants.bank_shot, true);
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
                    MMKVUtils.putBoolean(Contants.three_lines, false);
                    mAppState.setThreadLines(false);
                } else if (mAppState.mIsVip) {
                    MMKVUtils.putBoolean(Contants.three_lines, true);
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
            case R.id.four_lines_switch: {
                if (!isChecked) {
                    MMKVUtils.putBoolean(Contants.four_lines, false);
                } else if (mAppState.mIsVip) {
                    MMKVUtils.putBoolean(Contants.four_lines, true);
                } else {
                    mFourLinesSwitch.setOnCheckedChangeListener(null);
                    mFourLinesSwitch.setChecked(false);
                    mFourLinesSwitch.setOnCheckedChangeListener(this);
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
                    MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
                    DlgCtrlUtils.showToast("only for virtual start");
                    return;
                } else {
                    if (isChecked) {
                        MMKVUtils.putBoolean(Contants.vafullmode_lines, true);
                        mAppState.mIsUseAI = false;
                    } else {
                        if (mAppState.mIsDisableAI) {
                            mVAFullModeSwitch.setOnCheckedChangeListener(null);
                            mVAFullModeSwitch.setChecked(true);
                            mVAFullModeSwitch.setOnCheckedChangeListener(this);
                            DlgCtrlUtils.showToast("only Fast Full Mode");
                        } else {
                            MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
                            mAppState.mIsUseAI = true;
                        }
                    }
                }
            }
            break;
        }
    }

    private void goPay() {
        DlgCtrlUtils.showToast("Need to be a vip!!");
        ALHVipActivity.start(this.getContext());
    }

    public void setWidgetGuidelineStyle(String style) {
        if (style.equalsIgnoreCase(Contants.thick)) {
            mThinBtn.setChecked(false);
            mNormalBtn.setChecked(false);
            mBoldBtn.setChecked(true);
        } else if (style.equalsIgnoreCase(Contants.normal)) {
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
