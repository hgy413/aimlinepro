package com.lj.aimlinepro.activity;

import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.TextUtils;

import android.text.method.LinkMovementMethod;
import android.view.Surface;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinepro.APAppState;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.APRemoteConfig;
import com.lj.aimlinepro.bill.APRBillHelper;
import com.lj.aimlinepro.bill.APVPremiumActivity;
import com.lj.aimlinepro.data.APDataBase;
import com.lj.aimlinepro.engine.APManager;
import com.lj.aimlinepro.ext.IRpListener;
import com.lj.aimlinepro.ext.RpHelper;
import com.lj.aimlinepro.ext.RpSigner;
import com.lj.aimlinepro.ext.RpTool;
import com.lj.aimlinepro.process.APScreenLocationManager;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APDlgCtrlUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APMMKVUtils;
import com.lj.aimlinepro.utils.APNotificationPageHelper;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.utils.APVersionUtils;
import com.lj.aimlinepro.view.APHighlightRippleButton;
import com.lj.aimlinepro.view.APMarqueeTextView;
import com.lj.aimlinepro.view.APSwitchButton;
import com.lj.aimlinepro.BuildConfig;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.permission.APPermissionRequestInstance;
import com.lj.aimlinepro.permission.APPermissionUtils;
import com.lj.aimlinepro.process.service.APGameService;
import com.jaeger.library.StatusBarUtil;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.List;

public class APMainActivity extends APBaseActivity implements View.OnClickListener, APSwitchButton.OnCheckedChangeListener {
    private static final String TAG = "APMainActivity";
    private TextView mTitle;
    private APHighlightRippleButton mSubBtn;
    private APHighlightRippleButton mStartGameBtn;
    private ImageView mOneTimeConsumeBtn;
    private ImageView mRateBtn;
    private ImageView mShareBtn;
    private APSwitchButton mSwitchButton;
    private View mNotificationTip;
    private APSwitchButton mNotificationSwitch;
    private TextView mPayDesc;
    private ImageView mFaqBtn;
    private LottieAnimationView mLottieGift;
    private APMarqueeTextView mVipTitle;
    private Handler mHandler;
    private KProgressHUD mRpKPHUGD;
    private boolean mIsTryPremium;
    public boolean mIsFront = false;
    private static final int REQUEST_TRYPAY_CODE = 1003;
    private RpSigner mRepackSigner;
    private Button mResetBtn;
    private TextView mTips;

    public APMainActivity() {
        mHandler = new Handler();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_main);
        APMainApp.getApp().mMainActivity = this;
        initView();
        reflashUI();
        checkAnti();
        rp_check();
        if (!APDlgCtrlUtils.tryShowTip(this)) {// tip最重要，放最上面
            if (!tryShowNotifSetting()) {// 不要同时出现notif设置和tip弹框和rate弹框
                tryShowRate();
            }
        }

        Intent intent = getIntent();
        handleReStart(intent);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleReStart(intent);
    }

    private void handleReStart(Intent intent) {
        if (intent != null) {
            String action = intent.getStringExtra("action");
            if (!TextUtils.isEmpty(action) && action.equals("reStart")) {
                mStartGameBtn.performClick();
            }
        }
    }

    @Override
    protected void onDestroy() {
        if (mRpKPHUGD != null && (mRpKPHUGD.isShowing())) {
            mRpKPHUGD.dismiss();
            mRpKPHUGD = null;
        }
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        mIsFront = false;
        if (mRpKPHUGD != null) {
            if ((mRpKPHUGD.isShowing()) && !isFinishing() && !isDestroyed()) {
                mRpKPHUGD.dismiss();
            }

            mRpKPHUGD = null;
        }
        super.onPause();
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        mIsFront = true;
        reflashUI();
        APMainApp.getApp().tryBill2Init();
        super.onResume();
        if (!APCustomUtils.isPay()) {
            // todo
        }

        if (mIsTryPremium) {
            mIsTryPremium = false;
            if (APCustomUtils.isPay() || APRemoteConfig.getInstance().isTryVip()) {
                APAppState appState = APMainApp.getApp().getAppState();
                appState.setRefect(APCustomUtils.isEnableBankShot());
                appState.setThreadLines(APCustomUtils.isEnableThreeLines());
                APCustomUtils.updateGuideLineStyleAndState(true);
                startGameInline();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == 1 && mRepackSigner != null) {
            APMLog.e(TAG, "[rp]-resultCode:" + requestCode);
            mRepackSigner.onActivityResult(this, requestCode, resultCode, data);
            return;
        }
        if (!APRBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) { // bill2是远程的，不需要
            super.onActivityResult(requestCode, resultCode, data);
        }
        if (requestCode == REQUEST_TRYPAY_CODE) {
            reflashUI();
        }
        if (requestCode == RpHelper.UNINSTALL_CODE) {
            if (resultCode != RESULT_OK) {
                try {
                    finish();
                    System.exit(0);
                } catch (Exception e) {
                    //
                }
            } else {
                APCustomUtils.checkBadAntiPkgEnv(this);
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.gift_box: {
                RpTool.showGiftBox(this);
            }
            break;
            case R.id.faq_us: {
                APFaqActivity.start(this);
            }
            break;
            case R.id.rate_us: {
                APDlgCtrlUtils.showRateDlg(this);
            }
            break;
            case R.id.share_us: {
                APCustomUtils.onShare(this);
            }
            break;
            case R.id.bottom_tv: {
                payVip();
            }
            break;
            case R.id.button_reset: {
                try {
                    APMMKVUtils.putBoolean(APContant.startchoose_noprompt, false);
                    APScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    APScreenLocationManager.getInstance().mIsNeedRedect = false;
                    APMMKVUtils.putString(APScreenLocationManager.getInstance().formatAnchor(APMainApp.getApp()), "");
                    APMMKVUtils.putString(APCustomUtils.getEBallVersionName(APMainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
                    APDlgCtrlUtils.showToast("reset environment successed.(not clear data)");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.start_game_btn: {
                if (!checkGameEnv()) {
                    return;
                }

                boolean isCapture = APPermissionUtils.isEnableCapture();
                boolean isFloat = APPermissionUtils.isEnableFloat(this);
                if (isFloat) {
                    APReportUtils.getInstance().report(APContant.permission_float_ok, null);
                } else {
                    boolean alreadyRequest = APMMKVUtils.getBoolean(APContant.already_request_float, false);
                    if (alreadyRequest) {
                        Bundle bundle = new Bundle();
                        bundle.putString("model", Build.MODEL);
                        bundle.putString("brand", Build.BRAND);
                        bundle.putString("apiVer", String.valueOf(Build.VERSION.SDK_INT));
                        bundle.putString("verCode", String.valueOf(APVersionUtils.getVersionCode(APMainActivity.this)));
                        APReportUtils.getInstance().report(APContant.devices_info, bundle);
                    }
                }
                if (isCapture && isFloat) {
                    startGame();
                    return;
                } else if (!isFloat || !APMMKVUtils.getBoolean(APContant.permission_capture_showed, false)) {
                    if (!APMMKVUtils.getBoolean(APContant.permission_capture_showed, false)) {
                        APMMKVUtils.putBoolean(APContant.permission_capture_showed, true);
                    }

                    View inflate = getLayoutInflater().inflate(R.layout.aa_allow_permissions, null);
                    TextView tv = inflate.findViewById(R.id.permission_text);
                    tv.setText(Html.fromHtml(getString(R.string.permission_request)));
                    CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                    builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                    builder.setCancelable(false);
                    builder.setHeaderView(inflate);
                    builder.addButton(getResources().getString(R.string.ok),
                            getResources().getColor(R.color.p_button_text_color),
                            getResources().getColor(R.color.p_button_bg_color),
                            CFAlertDialog.CFAlertActionStyle.POSITIVE,
                            CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                            (dialog, which) -> {
                                dialog.dismiss();
                                APPermissionRequestInstance.getInstance().checkPermiss(new APPermissionRequestInstance.PermissionResultCallBack() {
                                    @Override
                                    public void onFailed() {
                                        APDlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
                                    }

                                    @Override
                                    public void onOk() {
                                        startGame();
                                    }
                                });
                            });
                    APReportUtils.getInstance().report(APContant.grant_permissions_continue_button_click, null);
                    builder.show();
                } else {
                    APPermissionRequestInstance.getInstance().checkPermiss(new APPermissionRequestInstance.PermissionResultCallBack() {
                        @Override
                        public void onFailed() {
                            APDlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
                        }

                        @Override
                        public void onOk() {
                            startGame();
                        }
                    });
                }
            }
            break;
            case R.id.onetime_consume_btn: {
                APRBillHelper.getBill2().consumeOneTime(this, new APRBillHelper.IBillingListener() {

                    @Override
                    public void onPurchaseSuccessed(String productId) {
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        if (BuildConfig.DEBUG) {
                            APDlgCtrlUtils.showToast("永久VIP消耗：isVip：" + isVip);
                        }
                        APMainApp.getApp().setVipState(isVip);
                        reflashUI();
                    }
                });
            }
            break;
            default:
                break;
        }
    }

    private void payVip() {
        APRBillHelper.getBill2().payVip(this, new APRBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                if (BuildConfig.DEBUG) {
                    APDlgCtrlUtils.showToast("购买回调：" + productId);
                }
                if (APRemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || APRemoteConfig.getInstance().getString(APContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    APCustomUtils.setPay(true);
                    Bundle bundle = new Bundle();
                    bundle.putString("source", APContant.bill_from_main_page_bottom_button);
                    APReportUtils.getInstance().report(APContant.bill_subscribe_succeed, bundle);
                    APMainApp.getApp().setVipState(true);
                    reflashUI();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                APMainApp.getApp().setVipState(isVip);
                reflashUI();
            }
        });
    }

    private void checkAnti() {
        APCustomUtils.checkBadAntiCountryEnv(this);
        APCustomUtils.checkBadAntiOrderEnv(this, null);
        APCustomUtils.checkBadAntiPkgEnv(this);
        if (APCustomUtils.isBadAntiVAEnv()) {
            APDlgCtrlUtils.showToast(getString(R.string.va_tip));
            APMainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(3));
                APReportUtils.getInstance().report(APContant.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    private void rp_check() {
        if (APCustomUtils.rp_isBadMatchAndroidID(this)) {
            APDlgCtrlUtils.showToast(getString(R.string.rp_exit_tip));
            APMainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                APReportUtils.getInstance().report(APContant.rp_bad_exit, null);
                System.exit(0);
            }, 5000);
        }
    }

    private boolean tryShowRate() {
        if (!APMMKVUtils.getBoolean(APContant.recommend_rating, false)) {
            int iLaunchCount = APMMKVUtils.getInt(APContant.recommend_rating_launch_count, 0);
            if (iLaunchCount % 4 == 3) {
                APReportUtils.getInstance().report(APContant.main_page_rate_me_button_show, null);
                APDlgCtrlUtils.showRateDlg(this);
                return true;
            }
            APMMKVUtils.putInt(APContant.recommend_rating_launch_count, iLaunchCount + 1);
        }
        return false;
    }

    private boolean tryShowNotifSetting() {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (!isEnable && APMMKVUtils.getBoolean(APContant.show_notify_setting, true)) {
            APMMKVUtils.putBoolean(APContant.show_notify_setting, false);
            View inflate = getLayoutInflater().inflate(R.layout.aa_allow_notification, null);
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            builder.setCancelable(true);
            builder.setHeaderView(inflate);
            builder.addButton(getResources().getString(R.string.ok),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                        APNotificationPageHelper.open(APMainActivity.this);
                        //APPermissionRequestInstance.getInstance().goNotificationSwitch(APMainActivity);
                    });
            builder.addButton(getResources().getString(R.string.ignore),
                    getResources().getColor(R.color.p_button_text_color),
                    getResources().getColor(R.color.light_gray),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> {
                        dialog.dismiss();
                    });
            builder.show();
            return true;
        }
        return false;
    }

    private void initView() {
        mTitle = findViewById(R.id.title_text);
        mOneTimeConsumeBtn = findViewById(R.id.onetime_consume_btn);
        mSubBtn = findViewById(R.id.bottom_tv);
        mRateBtn = findViewById(R.id.rate_us);
        mShareBtn = findViewById(R.id.share_us);
        mSwitchButton = findViewById(R.id.switch_button);
        mPayDesc = findViewById(R.id.payment_description);
        mStartGameBtn = findViewById(R.id.start_game_btn);
        mFaqBtn = findViewById(R.id.faq_us);
        mLottieGift = findViewById(R.id.gift_box);
        mNotificationSwitch = findViewById(R.id.switch_notification);
        mNotificationTip = findViewById(R.id.notification_tip);
        mVipTitle = findViewById(R.id.tv_viptitle);
        mResetBtn = findViewById(R.id.button_reset);
        mTips = findViewById(R.id.tvTips);

        mSubBtn.setOnClickListener(this);
        mOneTimeConsumeBtn.setOnClickListener(this);
        mRateBtn.setOnClickListener(this);
        mShareBtn.setOnClickListener(this);
        mStartGameBtn.setOnClickListener(this);
        mSwitchButton.setOnCheckedChangeListener(this);
        mFaqBtn.setOnClickListener(this);
        mLottieGift.setOnClickListener(this);
        mNotificationSwitch.setOnCheckedChangeListener(this);
        mResetBtn.setOnClickListener(this);

        try {
            if (APMainApp.getApp().isMainApp()) {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.remote_tips)));
            } else {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.rp_remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.rp_remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.rp_remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.rp_remote_tips)));
            }
        } catch (Exception e) {
            //
        }
    }

    private void reflashVipTitle() {
        mVipTitle.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.main_marquee_text)));
        if (!APCustomUtils.isPay()) { // 非VIP时做判断是否为tryvip
            if (APRemoteConfig.getInstance().isTryVip()) {
                mVipTitle.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.tryvip_marquee_text)));
            }
        }
    }

    public void reflashGiftBox() {
        if (RpTool.isSupportRP() && APRemoteConfig.getInstance().getBoolean(APContant.rp_giftbox_isenable)) {
            mLottieGift.setVisibility(View.VISIBLE);
        } else {
            mLottieGift.setVisibility(View.GONE);
        }
    }

    public void reflashUI() {
        if (mOneTimeConsumeBtn != null) {
            if (BuildConfig.DEBUG) {
                mOneTimeConsumeBtn.setVisibility(View.VISIBLE);
            } else {
                mOneTimeConsumeBtn.setVisibility(View.GONE);
            }
        }
        Bundle bundle = APCustomUtils.getMetaData();
        if (bundle != null && bundle.containsKey("title")) {
            mTitle.setText(bundle.getString("title"));
        }

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (isEnable) {
            mNotificationTip.setVisibility(View.GONE);
        } else {
            mNotificationTip.setVisibility(View.VISIBLE);
            mNotificationSwitch.setChecked(false);
        }

        mPayDesc.setLinksClickable(true);
        mPayDesc.setMovementMethod(LinkMovementMethod.getInstance());
        if (APCustomUtils.isPay() || APRemoteConfig.getInstance().isTryVip()) { // 支付成功
            APMainApp.getApp().getAppState().mIsVip = true;
            mSubBtn.setVisibility(View.GONE);
            mPayDesc.setVisibility(View.GONE);
            if (APCustomUtils.isPay()) {
                mSwitchButton.setChecked(true);
                mSwitchButton.setEnabled(false);
            } else {
                mSwitchButton.setChecked(false);
                mSwitchButton.setEnabled(true);
            }
        } else {
            APMainApp.getApp().getAppState().mIsVip = false;
            mSubBtn.setVisibility(View.VISIBLE);
            mPayDesc.setVisibility(View.VISIBLE);
            mSwitchButton.setChecked(false);
            mSwitchButton.setEnabled(true);
        }
        mSubBtn.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_button_text)));
        mPayDesc.setText(Html.fromHtml(APRemoteConfig.getInstance().getString(APContant.premium_description)));
        boolean isGameInstall = APCustomUtils.isAppInstalled(this, APContant.EBALL_PKGNAME);
        if (isGameInstall) {
            mStartGameBtn.setText(getString(R.string.start_game));
        } else {
            mStartGameBtn.setText(getString(R.string.install_game));
        }
        reflashVipTitle();
        reflashGiftBox();
    }

    @Override
    public void onCheckedChanged(APSwitchButton view, boolean isChecked) {
        if (view == mSwitchButton) {
            if (isChecked && !APCustomUtils.isPay()) {
                Intent intent = new Intent(this, APVPremiumActivity.class);
                intent.putExtra("source", APContant.main_page_switch);
                startActivity(intent);
            }
        } else if (view == mNotificationSwitch && isChecked) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            boolean isEnable = notificationManager.areNotificationsEnabled();
            if (!isEnable) {
                APNotificationPageHelper.open(APMainActivity.this);
            }
        }
    }

    public void startGame() {
        APAppState appState = APMainApp.getApp().getAppState();
        APMMKVUtils.putBoolean(APContant.lengthen_trackline, true);
        if (APCustomUtils.isPay() || APRemoteConfig.getInstance().isTryVip()) {
            appState.setRefect(APCustomUtils.isEnableBankShot());
            appState.mIsSupportThreeLines = APCustomUtils.isEnableThreeLines();
            APCustomUtils.updateGuideLineStyleAndState(true);
            if (!APRemoteConfig.getInstance().isSupport3Line()) { // 远程隐藏3line
                appState.mIsSupportThreeLines = false;
                APMMKVUtils.putBoolean(APContant.three_lines, false);
            }
            startGameInline();
        } else {
            APMMKVUtils.putBoolean(APContant.bank_shot, false);
            APMMKVUtils.putBoolean(APContant.three_lines, false);
            appState.setThreadLines(false);
            if (!isFinishing() && !isDestroyed()) {
                CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                builder.setTitle(getString(R.string.enable_feature_title));
                String strMsg = getString(R.string.enable_feature_message);
                builder.setMessage(Html.fromHtml(strMsg));
                builder.addButton(getResources().getString(R.string.try_premium),
                        getResources().getColor(R.color.p_button_text_color),
                        getResources().getColor(R.color.p_button_bg_color),
                        CFAlertDialog.CFAlertActionStyle.POSITIVE,
                        CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                        (dialog, which) -> { // try_premium
                            mIsTryPremium = true;
                            dialog.dismiss();
                            Intent intent = new Intent(this, APVPremiumActivity.class);
                            intent.putExtra("source", APContant.main_page_launch_game);
                            startActivity(intent);
                            APReportUtils.getInstance().report(APContant.launch_continue_dialog_try_premium, null);
                        });
                builder.show();
                APReportUtils.getInstance().report(APContant.launch_continue_dialog_show, null);
            }
        }
    }

    public void startGameInline() {
        if (checkGameEnv()) {
            if (APRemoteConfig.getInstance().getBoolean(APContant.gamestart_choose_isenable)) { // 用户选择，后台直接控制失效
                if (APMMKVUtils.getBoolean(APContant.startchoose_noprompt, false) == false) {
                    APDlgCtrlUtils.showStartChooseDlg(this);
                } else {
                    Long startType = APMMKVUtils.getLong(APContant.startchoose_gametype, 0);
                    startGameByType(startType); // 保存的，就不可能为2了
                }
            } else {// gamestart_choose_isenable为false时，允许后台直接控制
                Long startType = APRemoteConfig.getInstance().getLong(APContant.gamestart_type);
                startGameByType(startType);
            }
        } else {

        }
    }

    public void startGameByType(long startType) {
        if (startType == 2) { // gamestart_choose_isenable为false时，允许后台直接控制
            long minVerCode = APRemoteConfig.getInstance().getLong(APContant.gamestart_min_vcode);
            long maxVerCode = APRemoteConfig.getInstance().getLong(APContant.gamestart_max_vcode);
            long curVerCode = APCustomUtils.getVerCode();
            if (curVerCode < minVerCode || curVerCode > maxVerCode) {
                startType = 0;
            }
        }

        if (APCustomUtils.isPay() || APRemoteConfig.getInstance().isTryVip()) {
            // 仅在vip时才支持虚拟化运行
        } else {
            startType = 0; // 仅在vip时才支持虚拟化运行
        }

        if (!APCustomUtils.isSupportVAFullMode()) {
            APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
            APMainApp.getApp().getAppState().mIsUseAI = true;
            APMMKVUtils.putString(APCustomUtils.getEBallVersionName(APMainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
        }

        if (startType == 0) {
            APReportUtils.getInstance().report(APContant.gamestart_type0, null);
            ResolveInfo resoveInfo = APCustomUtils.getResoveInfo(APContant.EBALL_PKGNAME);
            if (resoveInfo != null) {
                String name = resoveInfo.activityInfo.name;
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                intent.setComponent(new ComponentName(APContant.EBALL_PKGNAME, name));
                try {
                    APMainApp.getApp().getAppState().miCurrentStartType = 0;
                    APMMKVUtils.putBoolean(APContant.vafullmode_lines, false);
                    APMainApp.getApp().getAppState().mIsUseAI = true;
                    startActivity(intent);
                } catch (Throwable e) {
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", e.getMessage());
                    APReportUtils.getInstance().report(APContant.main_page_launch_error, bundle);
                }
            }
        } else if (startType == 1) {
            APReportUtils.getInstance().report(APContant.gamestart_type1, null);
            APMainApp.getApp().getAppState().miCurrentStartType = 1;
            APManager.getInstance().startGameInVbox(this);
        } else {
            APReportUtils.getInstance().report(APContant.gamestart_type2, null);
            APDlgCtrlUtils.showGameExitDlg(this);
        }

        if (startType == 0) {
            mHandler.postDelayed(() -> {
                // 默认游戏启动后肯定返回 ROTATION_90
                int rotation = APCustomUtils.getRotation(APMainApp.getApp());
                if (rotation == Surface.ROTATION_180 // 手机旋转180度
                        || rotation == Surface.ROTATION_0 // 手机处于正常状态
                ) {
                    APDlgCtrlUtils.showToast(getString(R.string.launch_app_error));
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", "incorrect orientation.");
                    APReportUtils.getInstance().report(APContant.main_page_launch_error, bundle);
                    return;
                }
                APGameService.reStart(APMainActivity.this);
                finish();
            }, 2000L);
        } else if (startType == 1) {
            mHandler.postDelayed(() -> { // 考虑到va启动比较慢，延迟5秒启动service
                APGameService.reStart(APMainActivity.this);
                finish();
            }, 5000L);
        }
    }

    public boolean checkGameEnv() {
        boolean isGameInstall = APCustomUtils.isAppInstalled(this, APContant.EBALL_PKGNAME);
        if (!isGameInstall) {
            APReportUtils.getInstance().report(APContant.eball_no_install, null);
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.app_not_found))
                    .setPositiveButton(getString(R.string.download), (dialog, which) -> {
                        // 跳转到安装
                        APCustomUtils.launchAppMarketAction(
                                APMainActivity.this,
                                APContant.EBALL_PKGNAME,
                                "",
                                "");
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            alertDialog.show();
            return false;
        }
        if (!APMainApp.getApp().isMainApp()) {
            String mainPkgName = APRemoteConfig.getInstance().getString(APContant.rp_mainapp_pkgname);
            if (APCustomUtils.isAppInstalled(this, mainPkgName)) {
                CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                builder.setCancelable(false);
                builder.setTitle(getString(R.string.rp_tip_title));
                builder.setMessage(Html.fromHtml(getString(R.string.rp_tip_content)));
                builder.addButton("unInstall AimAssist",
                        getResources().getColor(R.color.p_button_text_color),
                        getResources().getColor(R.color.p_button_bg_color),
                        CFAlertDialog.CFAlertActionStyle.POSITIVE,
                        CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                        (dialog, which) -> {
                            dialog.dismiss();
                            RpHelper.uninstallPackageForResult(this, mainPkgName, 431);
                        });
                builder.show();
                return false;
            } else {
                return true;
            }
        }
        return true;
    }

    // repack
    public void rpStart(List<String> strParams) {
        mRpKPHUGD = new KProgressHUD(this);
        mRpKPHUGD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                .setDetailsLabel(getString(R.string.waiting_network_repack))
                .setLabel(getString(R.string.wait))
                .setCancellable(true)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        if (!mRpKPHUGD.isShowing()) {
            mRpKPHUGD.show();
        }
        mHandler.postDelayed(() -> {
            if (mRpKPHUGD != null && mRpKPHUGD.isShowing() && !isFinishing() && !isDestroyed()) {
                mRpKPHUGD.dismiss();
            }
        }, 30000L);
        APMLog.e(TAG, "[rpStart] start");
        mLottieGift.setVisibility(View.GONE);
        APDataBase.getInstance().trySaveRPDataBeforeRepack();
        new rpTask().execute(strParams);
    }

    private class rpTask extends AsyncTask<List<String>, Integer, Boolean> {
        boolean isRP = false;

        @Override
        protected Boolean doInBackground(List<String>... lists) {
            isRP = false;
            if (lists == null || lists.length != 1 || lists[0].size() != 2) {
                APMLog.e(TAG, "[rpTask]-[doInBackground] params is invalid");
            } else {
                while (!APDataBase.getInstance().mIsSaveSuccessed.compareAndSet(true, false)) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        APMLog.e(TAG, e.toString());
                    }
                    APMLog.e(TAG, "[rpTask]-[doInBackground] wait for trySaveRPDataBeforeRepack finish");
                }

                mRepackSigner = new RpSigner(lists[0], new IRpListener() {
                    @Override
                    public void onProgress(int iProcess) {
                        publishProgress(iProcess);
                    }

                    @Override
                    public void onSucessed(String outputApkPath, String outputPkgName) {
                        APMLog.e(TAG, "[rpTask]-[doInBackground]-[onSucessed]:" + outputApkPath + "(" + outputApkPath + ")");
                        isRP = true;
                    }

                    @Override
                    public void onFailed(String err, Throwable exception) {
                        String strErr = "repack failed:";
                        if (null != err) {
                            strErr += err;
                        }
                        if (null != exception) {
                            strErr += exception.toString();
                        }
                        APMLog.e(TAG, "[rpTask]-[doInBackground]-[onFailed]:" + strErr);
                        isRP = false;
                    }
                });
                mRepackSigner.run();
            }
            APMLog.e(TAG, "[rpTask]-[doInBackground] isRP:" + isRP);
            return isRP;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            APMLog.e(TAG, "[rpTask]-[onProgressUpdate]-[onProgress]:" + values[0]);
        }

        @Override
        protected void onPostExecute(Boolean aBoolean) {
            APMLog.e(TAG, "[rpTask]-[onPostExecute] aBoolean:" + aBoolean.booleanValue());
            if (mRpKPHUGD != null && mRpKPHUGD.isShowing() && !isFinishing() && !isDestroyed()) {
                mRpKPHUGD.dismiss();
            }
            mRepackSigner = null;
            mLottieGift.setVisibility(View.VISIBLE);
            APMainApp.getApp().postDelayed(() -> APCustomUtils.openApp(APMainActivity.this, APDataBase.getInstance().mRpPkgName), 2000);
        }
    }
}
