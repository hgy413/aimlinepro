package com.lj.aimlinelz.activity;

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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.airbnb.lottie.LottieAnimationView;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinelz.AppState;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.bill.RBillHelper;
import com.lj.aimlinelz.bill.ALVipActivity;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.engine.ALManager;
import com.lj.aimlinelz.ext.IRpListener;
import com.lj.aimlinelz.ext.RpHelper;
import com.lj.aimlinelz.ext.RpSigner;
import com.lj.aimlinelz.ext.RpTool;
import com.lj.aimlinelz.process.ScreenLocationManager;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.DlgCtrlUtils;
import com.lj.aimlinelz.utils.GPUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.NotificationPageHelper;
import com.lj.aimlinelz.utils.ReportUtils;
import com.lj.aimlinelz.utils.VersionUtils;
import com.lj.aimlinelz.view.HighlightRippleButton;
import com.lj.aimlinelz.view.MarqueeTextView;
import com.lj.aimlinelz.view.MySwitchButton;
import com.lj.aimlinelz.BuildConfig;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.permission.PermissionRequestInstance;
import com.lj.aimlinelz.permission.PermissionUtils;
import com.lj.aimlinelz.process.service.GameService;
import com.jaeger.library.StatusBarUtil;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.List;

public class ALMainActivity extends ALBaseActivity implements View.OnClickListener, MySwitchButton.OnCheckedChangeListener {
    private static final String TAG = "APMainActivity";
    private TextView mTitle;
    private HighlightRippleButton mSubBtn;
    private HighlightRippleButton mStartGameBtn;
    private ImageView mOneTimeConsumeBtn;
    private ImageView mRateBtn;
    private ImageView mShareBtn;
    private MySwitchButton mSwitchButton;
    private View mNotificationTip;
    private MySwitchButton mNotificationSwitch;
    private TextView mPayDesc;
    private ImageView mFaqBtn;
    private LottieAnimationView mLottieGift;
    private MarqueeTextView mVipTitle;
    private Handler mHandler;
    private KProgressHUD mRpKPHUGD;
    private boolean mIsTryPremium;
    public boolean mIsFront = false;
    private static final int REQUEST_TRYPAY_CODE = 1003;
    private RpSigner mRepackSigner;
    private Button mResetBtn;
    private TextView mTips;
    private ImageView mFollowFacebookIv;
    private RelativeLayout mGPlayGroup;
    private ImageView mGPlay;
    private MarqueeTextView mGPlayTitle;
    private ImageView mGPlayQuestion;

    public ALMainActivity() {
        mHandler = new Handler();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.activity_main);
        MainApp.getApp().mMainActivity = this;
        GPUtils.initGPlay();
        initView();
        reflashUI();
        checkAnti();
        rp_check();
        if (!DlgCtrlUtils.tryShowTip(this)) {// tip最重要，放最上面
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
        MainApp.getApp().tryBill2Init();
        DlgCtrlUtils.tryShowInstallProxyPkg(this, false);
        if (CustomUtils.isNeedUpdateProxyPkg()) {
            DlgCtrlUtils.tryShowInstallProxyPkg(this, true);
        }
        super.onResume();
        if (!CustomUtils.isPay()) {
            // todo
        }

        if (mIsTryPremium) {
            mIsTryPremium = false;
            if (CustomUtils.isPay() || RemoteConfig.getInstance().isTryVip()) {
                AppState appState = MainApp.getApp().getAppState();
                appState.setRefect(CustomUtils.isEnableBankShot());
                appState.setThreadLines(CustomUtils.isEnableThreeLines());
                CustomUtils.updateGuideLineStyleAndState(true);
                startGameInline();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == 1 && mRepackSigner != null) {
            MLog.e(TAG, "[rp]-resultCode:" + requestCode);
            mRepackSigner.onActivityResult(this, requestCode, resultCode, data);
            return;
        }
        if (!RBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) { // bill2是远程的，不需要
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
                CustomUtils.checkBadAntiPkgEnv(this);
            }
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.ivGplayQuestion: {
                DlgCtrlUtils.tryShowGPlayQustion(this);
            }
            break;
            case R.id.ivGplay:{
                GmsSupport.signIn(this);
            }
            break;
            case R.id.followFacebookIv:{
                CustomUtils.showFbFollow(this);
            }
            break;
            case R.id.gift_box: {
                RpTool.showGiftBox(this);
            }
            break;
            case R.id.faq_us: {
                ALFaqActivity.start(this);
            }
            break;
            case R.id.rate_us: {
                DlgCtrlUtils.showRateDlg(this);
            }
            break;
            case R.id.share_us: {
                CustomUtils.onShare(this);
            }
            break;
            case R.id.bottom_tv: {
                payVip();
            }
            break;
            case R.id.button_reset: {
                try {
                    MMKVUtils.putBoolean(Contants.startchoose_noprompt, false);
                    ScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    ScreenLocationManager.getInstance().mIsNeedRedect = false;
                    MMKVUtils.putString(ScreenLocationManager.getInstance().formatAnchor(MainApp.getApp()), "");
                    MMKVUtils.putString(CustomUtils.getEBallVersionName(MainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
                    DlgCtrlUtils.showToast("reset environment successed.(not clear data)");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.start_game_btn: {
                if (!checkGameEnv()) {
                    return;
                }

                boolean isCapture = PermissionUtils.isEnableCapture();
                boolean isFloat = PermissionUtils.isEnableFloat(this);
                if (isFloat) {
                    ReportUtils.getInstance().report(Contants.permission_float_ok, null);
                } else {
                    boolean alreadyRequest = MMKVUtils.getBoolean(Contants.already_request_float, false);
                    if (alreadyRequest) {
                        Bundle bundle = new Bundle();
                        bundle.putString("model", Build.MODEL);
                        bundle.putString("brand", Build.BRAND);
                        bundle.putString("apiVer", String.valueOf(Build.VERSION.SDK_INT));
                        bundle.putString("verCode", String.valueOf(VersionUtils.getVersionCode(ALMainActivity.this)));
                        ReportUtils.getInstance().report(Contants.devices_info, bundle);
                    }
                }
                if (isCapture && isFloat) {
                    startGame();
                    return;
                } else if (!isFloat || !MMKVUtils.getBoolean(Contants.permission_capture_showed, false)) {
                    if (!MMKVUtils.getBoolean(Contants.permission_capture_showed, false)) {
                        MMKVUtils.putBoolean(Contants.permission_capture_showed, true);
                    }

                    View inflate = getLayoutInflater().inflate(R.layout.allow_permissions, null);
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
                                PermissionRequestInstance.getInstance().checkPermiss(new PermissionRequestInstance.PermissionResultCallBack() {
                                    @Override
                                    public void onFailed() {
                                        DlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
                                    }

                                    @Override
                                    public void onOk() {
                                        startGame();
                                    }
                                });
                            });
                    ReportUtils.getInstance().report(Contants.grant_permissions_continue_button_click, null);
                    builder.show();
                } else {
                    PermissionRequestInstance.getInstance().checkPermiss(new PermissionRequestInstance.PermissionResultCallBack() {
                        @Override
                        public void onFailed() {
                            DlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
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
                RBillHelper.getBill2().consumeOneTime(this, new RBillHelper.IBillingListener() {

                    @Override
                    public void onPurchaseSuccessed(String productId) {
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        if (BuildConfig.DEBUG) {
                            DlgCtrlUtils.showToast("永久VIP消耗：isVip：" + isVip);
                        }
                        MainApp.getApp().setVipState(isVip);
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
        RBillHelper.getBill2().payVip(this, new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + productId);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || RemoteConfig.getInstance().getString(Contants.premium_onetime_id).equalsIgnoreCase(productId)) {
                    CustomUtils.setPay(true);
                    Bundle bundle = new Bundle();
                    bundle.putString("source", Contants.bill_from_main_page_bottom_button);
                    ReportUtils.getInstance().report(Contants.bill_subscribe_succeed, bundle);
                    MainApp.getApp().setVipState(true);
                    reflashUI();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                MainApp.getApp().setVipState(isVip);
                reflashUI();
            }
        });
    }

    private void checkAnti() {
        CustomUtils.checkBadAntiCountryEnv(this);
        CustomUtils.checkBadAntiOrderEnv(this, null);
        CustomUtils.checkBadAntiPkgEnv(this);
        if (CustomUtils.isBadAntiVAEnv()) {
            DlgCtrlUtils.showToast(getString(R.string.va_tip));
            MainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(3));
                ReportUtils.getInstance().report(Contants.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    private void rp_check() {
        if (CustomUtils.rp_isBadMatchAndroidID(this)) {
            DlgCtrlUtils.showToast(getString(R.string.rp_exit_tip));
            MainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                ReportUtils.getInstance().report(Contants.rp_bad_exit, null);
                System.exit(0);
            }, 5000);
        }
    }

    private boolean tryShowRate() {
        if (!MMKVUtils.getBoolean(Contants.recommend_rating, false)) {
            int iLaunchCount = MMKVUtils.getInt(Contants.recommend_rating_launch_count, 0);
            if (iLaunchCount % 4 == 3) {
                ReportUtils.getInstance().report(Contants.main_page_rate_me_button_show, null);
                DlgCtrlUtils.showRateDlg(this);
                return true;
            }
            MMKVUtils.putInt(Contants.recommend_rating_launch_count, iLaunchCount + 1);
        }
        return false;
    }

    private boolean tryShowNotifSetting() {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (!isEnable && MMKVUtils.getBoolean(Contants.show_notify_setting, true)) {
            MMKVUtils.putBoolean(Contants.show_notify_setting, false);
            View inflate = getLayoutInflater().inflate(R.layout.allow_notification, null);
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
                        NotificationPageHelper.open(ALMainActivity.this);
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
        mFollowFacebookIv = findViewById(R.id.followFacebookIv);
        mGPlayGroup = findViewById(R.id.rl_gplay);
        mGPlay = findViewById(R.id.ivGplay);
        mGPlayTitle = findViewById(R.id.tvGplay);
        mGPlayQuestion = findViewById(R.id.ivGplayQuestion);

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
        mFollowFacebookIv.setOnClickListener(this);
        mGPlay.setOnClickListener(this);
        mGPlayQuestion.setOnClickListener(this);

        try {
            if (MainApp.getApp().isMainApp()) {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.remote_tips)));
            } else {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.rp_remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.rp_remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.rp_remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.rp_remote_tips)));
            }
        } catch (Exception e) {
            //
        }
    }

    private void reflashVipTitle() {
        mVipTitle.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.main_marquee_text)));
        if (!CustomUtils.isPay()) { // 非VIP时做判断是否为tryvip
            if (RemoteConfig.getInstance().isTryVip()) {
                mVipTitle.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.tryvip_marquee_text)));
            }
        }
    }

    public void reflashGiftBox() {
        if (RpTool.isSupportRP() && RemoteConfig.getInstance().getBoolean(Contants.rp_giftbox_isenable)) {
            mLottieGift.setVisibility(View.VISIBLE);
        } else {
            mLottieGift.setVisibility(View.GONE);
        }
    }

    public void reflashUI() {
        if (mGPlayGroup != null) {
            if (CustomUtils.isPay()) {
                mGPlayGroup.setVisibility(View.VISIBLE);
            } else {
                mGPlayGroup.setVisibility(View.GONE);
            }
        }
        if (mGPlayTitle != null) {
            String gplayPkgName = "com.google.android.play.games";
            if (!PCore.get().isOutsideInstalled(gplayPkgName)) {
                mGPlayTitle.setText(getString(R.string.gplay_install));
            } else {
                mGPlayTitle.setText(getString(R.string.gplay_login));
            }
        }
        if (mOneTimeConsumeBtn != null) {
            if (BuildConfig.DEBUG) {
                mOneTimeConsumeBtn.setVisibility(View.VISIBLE);
            } else {
                mOneTimeConsumeBtn.setVisibility(View.GONE);
            }
        }
        Bundle bundle = CustomUtils.getMetaData();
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
        if (CustomUtils.isPay() || RemoteConfig.getInstance().isTryVip()) { // 支付成功
            MainApp.getApp().getAppState().mIsVip = true;
            mSubBtn.setVisibility(View.GONE);
            mPayDesc.setVisibility(View.GONE);
            if (CustomUtils.isPay()) {
                mSwitchButton.setChecked(true);
                mSwitchButton.setEnabled(false);
            } else {
                mSwitchButton.setChecked(false);
                mSwitchButton.setEnabled(true);
            }
        } else {
            MainApp.getApp().getAppState().mIsVip = false;
            mSubBtn.setVisibility(View.VISIBLE);
            mPayDesc.setVisibility(View.VISIBLE);
            mSwitchButton.setChecked(false);
            mSwitchButton.setEnabled(true);
        }
        mSubBtn.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.premium_button_text)));
        mPayDesc.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contants.premium_description)));
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contants.EBALL_PKGNAME);
        if (isGameInstall) {
            mStartGameBtn.setText(getString(R.string.start_game));
        } else {
            mStartGameBtn.setText(getString(R.string.install_game));
        }
        reflashVipTitle();
        reflashGiftBox();
    }

    @Override
    public void onCheckedChanged(MySwitchButton view, boolean isChecked) {
        if (view == mSwitchButton) {
            if (isChecked && !CustomUtils.isPay()) {
                Intent intent = new Intent(this, ALVipActivity.class);
                intent.putExtra("source", Contants.main_page_switch);
                startActivity(intent);
            }
        } else if (view == mNotificationSwitch && isChecked) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            boolean isEnable = notificationManager.areNotificationsEnabled();
            if (!isEnable) {
                NotificationPageHelper.open(ALMainActivity.this);
            }
        }
    }

    public void startGame() {
        AppState appState = MainApp.getApp().getAppState();
        MMKVUtils.putBoolean(Contants.lengthen_trackline, true);
        if (CustomUtils.isPay() || RemoteConfig.getInstance().isTryVip()) {
            appState.setRefect(CustomUtils.isEnableBankShot());
            appState.mIsSupportThreeLines = CustomUtils.isEnableThreeLines();
            CustomUtils.updateGuideLineStyleAndState(true);
            if (!RemoteConfig.getInstance().isSupport3Line()) { // 远程隐藏3line
                appState.mIsSupportThreeLines = false;
                MMKVUtils.putBoolean(Contants.three_lines, false);
            }
        } else {
            MMKVUtils.putBoolean(Contants.bank_shot, false);
            MMKVUtils.putBoolean(Contants.three_lines, false);
            appState.setThreadLines(false);
        }
        startGameInline();
    }

    public void startGameInline() {
        if (checkGameEnv()) {
            if (RemoteConfig.getInstance().getBoolean(Contants.gamestart_choose_isenable)) { // 用户选择，后台直接控制失效
                if (MMKVUtils.getBoolean(Contants.startchoose_noprompt, false) == false) {
                    DlgCtrlUtils.showStartChooseDlg(this);
                } else {
                    Long startType = MMKVUtils.getLong(Contants.startchoose_gametype, 0);
                    startGameByType(startType); // 保存的，就不可能为2了
                }
            } else {// gamestart_choose_isenable为false时，允许后台直接控制
                Long startType = RemoteConfig.getInstance().getLong(Contants.gamestart_type);
                startGameByType(startType);
            }
        } else {

        }
    }

    public void startGameByType(long startType) {
        if (startType == 2) { // gamestart_choose_isenable为false时，允许后台直接控制
            long minVerCode = RemoteConfig.getInstance().getLong(Contants.gamestart_min_vcode);
            long maxVerCode = RemoteConfig.getInstance().getLong(Contants.gamestart_max_vcode);
            long curVerCode = CustomUtils.getVerCode();
            if (curVerCode < minVerCode || curVerCode > maxVerCode) {
                startType = 0;
                if (CustomUtils.isPay() || RemoteConfig.getInstance().isTryVip()) {
                    startType = 1; // 旧版本卸载后，新版本启动时如果是VIP就默认以虚拟化运行
                }
            }
        }

        if (CustomUtils.isPay() || RemoteConfig.getInstance().isTryVip()) {
            // 仅在vip时才支持虚拟化运行
        } else {
            startType = 0; // 仅在vip时才支持虚拟化运行
        }

        if (!CustomUtils.isSupportVAFullMode()) {
            MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
            MainApp.getApp().getAppState().mIsUseAI = true;
            MMKVUtils.putString(CustomUtils.getEBallVersionName(MainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
        }

        if (startType == 0) {
            ReportUtils.getInstance().report(Contants.gamestart_type0, null);
            ResolveInfo resoveInfo = CustomUtils.getResoveInfo(Contants.EBALL_PKGNAME);
            if (resoveInfo != null) {
                String name = resoveInfo.activityInfo.name;
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                intent.setComponent(new ComponentName(Contants.EBALL_PKGNAME, name));
                try {
                    MainApp.getApp().getAppState().miCurrentStartType = 0;
                    MMKVUtils.putBoolean(Contants.vafullmode_lines, false);
                    MainApp.getApp().getAppState().mIsUseAI = true;
                    startActivity(intent);
                } catch (Throwable e) {
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", e.getMessage());
                    ReportUtils.getInstance().report(Contants.main_page_launch_error, bundle);
                }
            }
        } else if (startType == 1) {
            ReportUtils.getInstance().report(Contants.gamestart_type1, null);
            MainApp.getApp().getAppState().miCurrentStartType = 1;
            if (!ALManager.getInstance().startGameInVbox(this)) {
                return;
            }
        } else {
            ReportUtils.getInstance().report(Contants.gamestart_type2, null);
            DlgCtrlUtils.showGameExitDlg(this);
        }

        if (startType == 0) {
            mHandler.postDelayed(() -> {
                // 默认游戏启动后肯定返回 ROTATION_90
                int rotation = CustomUtils.getRotation(MainApp.getApp());
                if (rotation == Surface.ROTATION_180 // 手机旋转180度
                        || rotation == Surface.ROTATION_0 // 手机处于正常状态
                ) {
                    DlgCtrlUtils.showToast(getString(R.string.launch_app_error));
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", "incorrect orientation.");
                    ReportUtils.getInstance().report(Contants.main_page_launch_error, bundle);
                    return;
                }
                GameService.reStart(ALMainActivity.this);
                finish();
            }, 2000L);
        } else if (startType == 1) {
            mHandler.postDelayed(() -> { // 考虑到va启动比较慢，延迟5秒启动service
                GameService.reStart(ALMainActivity.this);
                finish();
            }, 5000L);
        }
    }

    public boolean checkGameEnv() {
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contants.EBALL_PKGNAME);
        if (!isGameInstall) {
            ReportUtils.getInstance().report(Contants.eball_no_install, null);
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.app_not_found))
                    .setPositiveButton(getString(R.string.download), (dialog, which) -> {
                        // 跳转到安装
                        CustomUtils.launchAppMarketAction(
                                ALMainActivity.this,
                                Contants.EBALL_PKGNAME,
                                "",
                                "");
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            alertDialog.show();
            return false;
        }
        if (!MainApp.getApp().isMainApp()) {
            String mainPkgName = RemoteConfig.getInstance().getString(Contants.rp_mainapp_pkgname);
            String proxyPkgName = RemoteConfig.getInstance().getString(Contants.proxy_pkgname);
            if (CustomUtils.isAppInstalled(this, mainPkgName)) {
                CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                builder.setCancelable(false);
                builder.setTitle(getString(R.string.rp_tip_title));
                builder.setMessage(Html.fromHtml(getString(R.string.rp_tip_content)));
                builder.addButton("unInstall AimLinely",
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
            } else if (CustomUtils.isAppInstalled(this, proxyPkgName)) {
                CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                builder.setCancelable(false);
                builder.setTitle(getString(R.string.rp_tip_title));
                builder.setMessage(Html.fromHtml(getString(R.string.rp_tip_content)));
                builder.addButton("unInstall agent App",
                        getResources().getColor(R.color.p_button_text_color),
                        getResources().getColor(R.color.p_button_bg_color),
                        CFAlertDialog.CFAlertActionStyle.POSITIVE,
                        CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                        (dialog, which) -> {
                            dialog.dismiss();
                            RpHelper.uninstallPackageForResult(this, proxyPkgName, 432);
                        });
                builder.show();
                return false;
            } else {
                return true;
            }
        }
        return true;
    }

    public void rpUpdate(List<String> strParams) { // 仅尝试上传数据到后台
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
        }, 5000L); // 5秒
        MLog.e(TAG, "[rpUpdate] start");
        mLottieGift.setVisibility(View.GONE);
        ALDataBase.getInstance().trySaveRPDataBeforeRepack();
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
        MLog.e(TAG, "[rpStart] start");
        mLottieGift.setVisibility(View.GONE);
        ALDataBase.getInstance().trySaveRPDataBeforeRepack();
        new rpTask().execute(strParams);
    }

    private class rpTask extends AsyncTask<List<String>, Integer, Boolean> {
        boolean isRP = false;

        @Override
        protected Boolean doInBackground(List<String>... lists) {
            isRP = false;
            if (lists == null || lists.length != 1 || lists[0].size() != 2) {
                MLog.e(TAG, "[rpTask]-[doInBackground] params is invalid");
            } else {
                while (!ALDataBase.getInstance().mIsSaveSuccessed.compareAndSet(true, false)) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        MLog.e(TAG, e.toString());
                    }
                    MLog.e(TAG, "[rpTask]-[doInBackground] wait for trySaveRPDataBeforeRepack finish");
                }

                mRepackSigner = new RpSigner(lists[0], new IRpListener() {
                    @Override
                    public void onProgress(int iProcess) {
                        publishProgress(iProcess);
                    }

                    @Override
                    public void onSucessed(String outputApkPath, String outputPkgName) {
                        MLog.e(TAG, "[rpTask]-[doInBackground]-[onSucessed]:" + outputApkPath + "(" + outputApkPath + ")");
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
                        MLog.e(TAG, "[rpTask]-[doInBackground]-[onFailed]:" + strErr);
                        isRP = false;
                    }
                });
                mRepackSigner.run();
            }
            MLog.e(TAG, "[rpTask]-[doInBackground] isRP:" + isRP);
            return isRP;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            MLog.e(TAG, "[rpTask]-[onProgressUpdate]-[onProgress]:" + values[0]);
        }

        @Override
        protected void onPostExecute(Boolean aBoolean) {
            MLog.e(TAG, "[rpTask]-[onPostExecute] aBoolean:" + aBoolean.booleanValue());
            if (mRpKPHUGD != null && mRpKPHUGD.isShowing() && !isFinishing() && !isDestroyed()) {
                mRpKPHUGD.dismiss();
            }
            mRepackSigner = null;
            mLottieGift.setVisibility(View.VISIBLE);
            MainApp.getApp().postDelayed(() -> CustomUtils.openApp(ALMainActivity.this, ALDataBase.getInstance().mRpPkgName), 2000);
        }
    }
}
