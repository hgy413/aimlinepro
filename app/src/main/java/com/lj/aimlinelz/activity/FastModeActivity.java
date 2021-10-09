package com.lj.aimlinelz.activity;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.ToggleButton;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.ThreadUtil;
import com.lj.aimlinelz.view.MarqueeTextView;
import com.tomergoldst.tooltips.ToolTip;
import com.tomergoldst.tooltips.ToolTipsManager;

import java.util.concurrent.TimeUnit;

import jonathanfinerty.once.Once;

public class FastModeActivity extends AppCompatActivity implements View.OnClickListener {

    private static final String TAG = "FastModeActivity";

    private ToggleButton mSwitch;
    private FastModeDialog mSpeedModeDlg;
    private boolean mIsChecked;

    private RelativeLayout mGPlayGroup;
    private ImageView mGPlay;
    private MarqueeTextView mGPlayTitle;
    private ImageView mGPlayQuestion;
    private ToolTipsManager mGLoginTipsManager;

    private Runnable mDelaySetGoogleToolsStateRunnable = new Runnable() {
        @Override
        public void run() {
            setGoogleToolsState(true);
            PCore.get().killAllApps();
        }
    };

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setToolBar();
        setContentView(R.layout.activity_fast_mode);
        Once.markDone("showGLoginTips");
        initView();
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ivGplayQuestion: {
                DlgCtrlUtils.tryShowGPlayQustion(this);
            }
            break;
            case R.id.ivGplay: {
                GmsSupport.signIn(this);
            }
            break;
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        showSpeedModeGLoginTips();
    }


    public void showSpeedModeGLoginTips() {
        if (!Once.beenDone(TimeUnit.DAYS, 1, "showSpeedModeGLoginTips")) {
            Once.markDone("showSpeedModeGLoginTips");
            if (mGLoginTipsManager == null) {
                mGLoginTipsManager = new ToolTipsManager();
            }

            try {
                MLog.e(TAG, "showGLoginTips");
                ToolTip.Builder builder = new ToolTip.Builder(MainApp.getApp(), findViewById(R.id.ll_content), findViewById(R.id.rl_frame),
                        "If you need Google Play Login, please click here to disable Speed Mode.", ToolTip.POSITION_ABOVE);
                builder.setAlign(ToolTip.ALIGN_RIGHT);
                //builder.setBackgroundColor(Color.parseColor("#0EE473"));
                builder.setTextAppearance(R.style.TooltipTextAppearance);
                mGLoginTipsManager.show(builder.build());

            } catch (Exception e) {

            }
        }
    }

    public void setToolBar() {
        if (Build.VERSION.SDK_INT >= 23) {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        }
    }

    private void initView() {
        findViewById(R.id.toolbar_nav_button).setOnClickListener(v -> {
            onBackPressed();
        });

        this.mSwitch = findViewById(R.id.speed_mode_switch);
        mSwitch.setChecked(isSpeedMode());
        findViewById(R.id.ll_content).setOnClickListener(v -> {
            if (mGLoginTipsManager != null) {
                mGLoginTipsManager.findAndDismiss(findViewById(R.id.ll_content));
            }
            mIsChecked = mSwitch.isChecked();
            if (!mIsChecked) {
                showSpeedModeDlg();
                return;
            }
            mIsChecked = false;
            mSwitch.setChecked(false);
            mGPlayGroup.setVisibility(View.VISIBLE);
            setGms();
        });

        mGPlayGroup = findViewById(R.id.rl_gplay);
        mGPlay = findViewById(R.id.ivGplay);
        mGPlayTitle = findViewById(R.id.tvGplay);
        mGPlayQuestion = findViewById(R.id.ivGplayQuestion);

        mGPlayGroup.setVisibility(mSwitch.isChecked() ? View.GONE : View.VISIBLE);
        mGPlay.setOnClickListener(this);
        mGPlayTitle.setOnClickListener(this);
        mGPlayQuestion.setOnClickListener(this);

        if (mGPlayTitle != null) {
            String gplayPkgName = "com.google.android.play.games";
            if (!PCore.get().isOutsideInstalled(gplayPkgName)) {
                mGPlayTitle.setText(getString(R.string.gplay_install));
            } else {
                mGPlayTitle.setText(getString(R.string.gplay_login));
            }
        }
    }

    private boolean isSpeedMode() {
        return !getGoogleToolsState();
    }

    private void showSpeedModeDlg() {
        if (mSpeedModeDlg == null) {
            mSpeedModeDlg = new FastModeDialog(this);
            mSpeedModeDlg.setOkListener(v -> {
                mIsChecked = !mIsChecked;
                mSwitch.setChecked(mIsChecked);
                mGPlayGroup.setVisibility(mIsChecked? View.GONE : View.VISIBLE);
                setGms();
                mSpeedModeDlg.dismiss();
            });
            mSpeedModeDlg.setCancelListener(v -> mSpeedModeDlg.dismiss());
        }
        mSpeedModeDlg.setShowText(this.mIsChecked, getString(R.string.app_name));
        if (!mSpeedModeDlg.isShowing()) {
            mSpeedModeDlg.show();
        }
    }

    private void setGms() {
        if (!this.mIsChecked) {
            delaySetGoogleToolsState();
        } else {
            setGoogleToolsState(false);
            PCore.get().killAllApps();
        }
    }

    private void delaySetGoogleToolsState() {
        ThreadUtil.execute(mDelaySetGoogleToolsStateRunnable);
    }

    public void setGoogleToolsState(boolean isEnable) {
        PCore.get().setGoogleToolsState(isEnable ? GmsSupport.GmsState.ENABLE_GMS_ALLUSER : GmsSupport.GmsState.DISABLE_GMS);
    }

    public boolean getGoogleToolsState() {
        return PCore.get().getGoogleToolsState() == GmsSupport.GmsState.ENABLE_GMS_ALLUSER;
    }
}
