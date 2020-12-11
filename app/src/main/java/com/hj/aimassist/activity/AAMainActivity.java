package com.hj.aimassist.activity;

import android.animation.Animator;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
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
import android.view.animation.AlphaAnimation;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieComposition;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.hj.aimassist.AAAppState;
import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.bill.AARBillHelper;
import com.hj.aimassist.bill.AAVPremiumActivity;
import com.hj.aimassist.booster.AARamBoosting;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.engine.AEManager;
import com.hj.aimassist.ext.IRpListener;
import com.hj.aimassist.ext.RpHelper;
import com.hj.aimassist.ext.RpSigner;
import com.hj.aimassist.ext.RpTool;
import com.hj.aimassist.permission.AAPermissionRequestInstance;
import com.hj.aimassist.permission.AAPermissionUtils;
import com.hj.aimassist.process.AAScreenLocationManager;
import com.hj.aimassist.process.service.AAGameService;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AADlgCtrlUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AANotificationPageHelper;
import com.hj.aimassist.utils.AAReportUtils;
import com.hj.aimassist.utils.AAVersionUtils;
import com.hj.aimassist.view.AAHighlightRippleButton;
import com.hj.aimassist.view.AAMarqueeTextView;
import com.hj.aimassist.view.AASwitchButton;
import com.google.firebase.iid.FirebaseInstanceId;
import com.jaeger.library.StatusBarUtil;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.ArrayList;
import java.util.List;

public class AAMainActivity extends AABaseActivity implements View.OnClickListener, AASwitchButton.OnCheckedChangeListener {
    private static final String TAG = "AAMainActivity";
    private TextView mTitle;
    private AAHighlightRippleButton mSubBtn;
    private AAHighlightRippleButton mStartGameBtn;
    private ImageView mOneTimeConsumeBtn;
    private ImageView mRateBtn;
    private ImageView mShareBtn;
    private AASwitchButton mSwitchButton;
    private View mNotificationTip;
    private AASwitchButton mNotificationSwitch;
    private TextView mPayDesc;
    private ImageView mFaqBtn;
    private LottieAnimationView mLottieGift;
    private AAMarqueeTextView mVipTitle;
    private Handler mHandler;
    private KProgressHUD mRpKPHUGD;
    private boolean mIsTryPremium;
    public boolean mIsFront = false;
    private static final int REQUEST_TRYPAY_CODE = 1003;
    private RpSigner mRepackSigner;
    private Button mResetBtn;
    private TextView mTips;

    // gamebooster
    private FrameLayout mLottieBackground;
    private LottieAnimationView mLottieLoading;
    private TextView mBoostTextView;
    public ArrayList<String> mInstalledAppList = new ArrayList<>();
    private BroadcastReceiver mPackageChangeReceiver = null;

    public AAMainActivity() {
        mHandler = new Handler();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_main);
        AAMainApp.getApp().mMainActivity = this;
        initView();
        initGameBooster();
        reflashUI();
        checkAnti();
        rp_check();
        if (!AADlgCtrlUtils.tryShowTip(this)) {// tip最重要，放最上面
            if (!tryShowNotifSetting()) {// 不要同时出现notif设置和tip弹框和rate弹框
                tryShowRate();
            }
        }
        if (AAMMKVUtils.getBoolean(AAContant.first_show_video, true)) {
            if (!AACustomUtils.isPay() && !AARemoteConfig.getInstance().isTryVip()) {
                AAMMKVUtils.putBoolean(AAContant.first_show_video, false);
                Intent intent = new Intent(this, AAVPremiumActivity.class);
                intent.putExtra("source", AAContant.first_show_video);
                startActivityForResult(intent, REQUEST_TRYPAY_CODE);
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
        if (mPackageChangeReceiver != null) {
            unregisterReceiver(mPackageChangeReceiver);
            mPackageChangeReceiver = null;
        }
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
        super.onResume();
        if (!AACustomUtils.isPay()) {
            // todo
        }

        if (mIsTryPremium) {
            mIsTryPremium = false;
            if (AACustomUtils.isPay() || AARemoteConfig.getInstance().isTryVip()) {
                AAAppState appState = AAMainApp.getApp().getAppState();
                appState.setRefect(AACustomUtils.isEnableBankShot());
                appState.setThreadLines(AACustomUtils.isEnableThreeLines());
                AACustomUtils.updateGuideLineStyleAndState(true);
                startGameInline();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        if (requestCode == 1 && mRepackSigner != null) {
            AAMLog.e(TAG, "[rp]-resultCode:" + requestCode);
            mRepackSigner.onActivityResult(this, requestCode, resultCode, data);
            return;
        }
        if (!AARBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) {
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
                AACustomUtils.checkBadAntiPkgEnv(this);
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
                AAFaqActivity.start(this);
            }
            break;
            case R.id.rate_us: {
                AADlgCtrlUtils.showRateDlg(this);
            }
            break;
            case R.id.share_us: {
                AACustomUtils.onShare(this);
            }
            break;
            case R.id.bottom_tv: {
                payVip();
            }
            break;
            case R.id.button_reset: {
                try {
                    AAMMKVUtils.putBoolean(AAContant.startchoose_noprompt, false);
                    AAScreenLocationManager.getInstance().mIsLocationDetectOk = false;
                    AAScreenLocationManager.getInstance().mIsNeedRedect = false;
                    AAMMKVUtils.putString(AAScreenLocationManager.getInstance().formatAnchor(AAMainApp.getApp()), "");
                    AAMMKVUtils.putString(AACustomUtils.getEBallVersionName(AAMainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
                    AADlgCtrlUtils.showToast("reset environment successed.(not clear data)");
                } catch (Exception e) {
                    //
                }
            }
            break;
            case R.id.start_game_btn: {
                if (!checkGameEnv()) {
                    return;
                }

                boolean isCapture = AAPermissionUtils.isEnableCapture();
                boolean isFloat = AAPermissionUtils.isEnableFloat(this);
                if (isFloat) {
                    AAReportUtils.getInstance().report(AAContant.permission_float_ok, null);
                } else {
                    boolean alreadyRequest = AAMMKVUtils.getBoolean(AAContant.already_request_float, false);
                    if (alreadyRequest) {
                        Bundle bundle = new Bundle();
                        bundle.putString("model", Build.MODEL);
                        bundle.putString("brand", Build.BRAND);
                        bundle.putString("apiVer", String.valueOf(Build.VERSION.SDK_INT));
                        bundle.putString("verCode", String.valueOf(AAVersionUtils.getVersionCode(AAMainActivity.this)));
                        AAReportUtils.getInstance().report(AAContant.devices_info, bundle);
                    }
                }
                if (isCapture && isFloat) {
                    startGame();
                    return;
                } else if (!isFloat || !AAMMKVUtils.getBoolean(AAContant.permission_capture_showed, false)) {
                    if (!AAMMKVUtils.getBoolean(AAContant.permission_capture_showed, false)) {
                        AAMMKVUtils.putBoolean(AAContant.permission_capture_showed, true);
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
                                AAPermissionRequestInstance.getInstance().checkPermiss(new AAPermissionRequestInstance.PermissionResultCallBack() {
                                    @Override
                                    public void onFailed() {
                                        AADlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
                                    }

                                    @Override
                                    public void onOk() {
                                        startGame();
                                    }
                                });
                            });
                    AAReportUtils.getInstance().report(AAContant.grant_permissions_continue_button_click, null);
                    builder.show();
                } else {
                    AAPermissionRequestInstance.getInstance().checkPermiss(new AAPermissionRequestInstance.PermissionResultCallBack() {
                        @Override
                        public void onFailed() {
                            AADlgCtrlUtils.showToast(getString(R.string.permission_failed_tip));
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
                AARBillHelper.getBill().consumeOneTime(this, new AARBillHelper.IBillingListener() {

                    @Override
                    public void onPurchaseSuccessed(String productId) {
                    }

                    @Override
                    public void onVipCheck(boolean isVip) {
                        if (BuildConfig.DEBUG) {
                            AADlgCtrlUtils.showToast("永久VIP消耗：isVip：" + isVip);
                        }
                        AAMainApp.getApp().setVipState(isVip);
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
        AARBillHelper.getBill().payVip(this, new AARBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                if (BuildConfig.DEBUG) {
                    AADlgCtrlUtils.showToast("购买回调：" + productId);
                }
                if (AARemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || AARemoteConfig.getInstance().getString(AAContant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    AACustomUtils.setPay(true);
                    Bundle bundle = new Bundle();
                    bundle.putString("source", AAContant.bill_from_main_page_bottom_button);
                    AAReportUtils.getInstance().report(AAContant.bill_subscribe_succeed, bundle);
                    AAMainApp.getApp().setVipState(true);
                    reflashUI();
                }
            }

            @Override
            public void onVipCheck(boolean isVip) {
                AAMainApp.getApp().setVipState(isVip);
                reflashUI();
            }
        });
    }

    private void checkAnti() {
        AACustomUtils.checkBadAntiPkgEnv(this);
        if (AACustomUtils.isBadAntiVAEnv()) {
            AADlgCtrlUtils.showToast(getString(R.string.va_tip));
            AAMainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(3));
                AAReportUtils.getInstance().report(AAContant.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    private void rp_check() {
        if (AACustomUtils.rp_isBadMatchAndroidID(this)) {
            AADlgCtrlUtils.showToast(getString(R.string.rp_exit_tip));
            AAMainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                AAReportUtils.getInstance().report(AAContant.rp_bad_exit, null);
                System.exit(0);
            }, 5000);
        }
    }

    private boolean tryShowRate() {
        if (!AAMMKVUtils.getBoolean(AAContant.recommend_rating, false)) {
            int iLaunchCount = AAMMKVUtils.getInt(AAContant.recommend_rating_launch_count, 0);
            if (iLaunchCount % 4 == 3) {
                AAReportUtils.getInstance().report(AAContant.main_page_rate_me_button_show, null);
                AADlgCtrlUtils.showRateDlg(this);
                return true;
            }
            AAMMKVUtils.putInt(AAContant.recommend_rating_launch_count, iLaunchCount + 1);
        }
        return false;
    }

    private boolean tryShowNotifSetting() {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (!isEnable && AAMMKVUtils.getBoolean(AAContant.show_notify_setting, true)) {
            AAMMKVUtils.putBoolean(AAContant.show_notify_setting, false);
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
                        AANotificationPageHelper.open(AAMainActivity.this);
                        //AAPermissionRequestInstance.getInstance().goNotificationSwitch(AAMainActivity);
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
            if (AAMainApp.getApp().isMainApp()) {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.remote_tips)));
            } else {
                ((TextView)findViewById(R.id.tv_premium_safe)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.rp_remote_premium_safe)));
                ((TextView)findViewById(R.id.tv_premium_auto_lengthen)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.rp_remote_premium_auto_lengthen)));
                ((TextView)findViewById(R.id.tv_premium_bank_shot)).setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.rp_remote_premium_bank_shot)));
                mTips.setMovementMethod(LinkMovementMethod.getInstance());
                mTips.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.rp_remote_tips)));
            }
        } catch (Exception e) {
            //
        }
    }

    private void reflashVipTitle() {
        mVipTitle.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.main_marquee_text)));
        if (!AACustomUtils.isPay()) { // 非VIP时做判断是否为tryvip
            if (AARemoteConfig.getInstance().isTryVip()) {
                mVipTitle.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.tryvip_marquee_text)));
            }
        }
    }

    public void reflashGiftBox() {
        if (RpTool.isSupportRP() && AARemoteConfig.getInstance().getBoolean(AAContant.rp_giftbox_isenable)) {
            mLottieGift.setVisibility(View.VISIBLE);
        } else {
            mLottieGift.setVisibility(View.GONE);
        }
    }

    public void initGameBooster() {
        if (AARemoteConfig.getInstance().getBoolean(AAContant.gameboost_isenable)) {
            mLottieBackground = findViewById(R.id.lottie_background);
            mBoostTextView = findViewById(R.id.boosting_textview);
            mLottieLoading = findViewById(R.id.lottie_loading);
            mLottieLoading.setImageAssetsFolder("images/");
            LottieComposition.Factory.fromAssetFileName(this, "rocket.json",
                    composition -> {
                        mLottieLoading.setComposition(composition);
                    });
            findViewById(R.id.start_gameboost).setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startRocket();
                }
            });
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction(Intent.ACTION_PACKAGE_ADDED);
            intentFilter.addAction(Intent.ACTION_MEDIA_REMOVED);
            intentFilter.addDataScheme("package");
            if (mPackageChangeReceiver == null) {
                mPackageChangeReceiver = new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context context, Intent intent) {
                        if (TextUtils.equals(intent.getAction(), Intent.ACTION_PACKAGE_REMOVED)) {
                            if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)) {
                                mInstalledAppList.add(intent.getData().getSchemeSpecificPart());
                            }
                        } else if (intent.getAction().equals(Intent.ACTION_PACKAGE_ADDED)) {
                            mInstalledAppList.remove(intent.getData().getSchemeSpecificPart());
                        }
                    }
                };
            }
            registerReceiver(mPackageChangeReceiver, intentFilter);
            new InstalledAppListTask().execute(new Void[0]);
        } else {
            findViewById(R.id.start_gameboost).setVisibility(View.GONE);
        }
    }

    public void startRocket() {
        mBoostTextView
                .setText(String.format(getResources().getString(R.string.boosting_app), new Object[]{getString(R.string.app_name)}));
        mBoostTextView.setAlpha(0.0f);
        mLottieBackground.setVisibility(View.VISIBLE);
        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
        alphaAnimation.setDuration(280);
        alphaAnimation.setFillAfter(true);
        alphaAnimation.setRepeatCount(0);
        mLottieBackground.startAnimation(alphaAnimation);
        mLottieBackground.postDelayed(() -> {
            mBoostTextView.setAlpha(1.0f);
            mBoostTextView.clearAnimation();
            AlphaAnimation alphaAnimation1 = new AlphaAnimation(0.0f, 0.9f);
            alphaAnimation1.setDuration(320);
            alphaAnimation1.setFillAfter(true);
            alphaAnimation1.setRepeatCount(0);
            mBoostTextView.startAnimation(alphaAnimation1);
        }, 280);
        mLottieBackground.postDelayed(() -> {
            mBoostTextView.clearAnimation();
            AlphaAnimation alphaAnimation12 = new AlphaAnimation(0.9f, 0.0f);
            alphaAnimation12.setDuration(300);
            alphaAnimation12.setFillAfter(true);
            alphaAnimation12.setRepeatCount(0);
            mBoostTextView.startAnimation(alphaAnimation12);
        }, 1900);
        mLottieLoading.addAnimatorListener(new Animator.AnimatorListener() {
            @Override
            public void onAnimationStart(Animator animation) {
                AARamBoosting.getInstance().boostRom(mInstalledAppList, getPackageName());
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                mLottieBackground.clearAnimation();
                mLottieBackground.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationCancel(Animator animation) {
                mLottieBackground.clearAnimation();
                mLottieBackground.setVisibility(View.GONE);
            }

            @Override
            public void onAnimationRepeat(Animator animation) {

            }
        });
        mLottieLoading.playAnimation();
    }

    public void reflashUI() {
        if (mOneTimeConsumeBtn != null) {
            if (BuildConfig.DEBUG) {
                mOneTimeConsumeBtn.setVisibility(View.VISIBLE);
            } else {
                mOneTimeConsumeBtn.setVisibility(View.GONE);
            }
        }
        Bundle bundle = AACustomUtils.getMetaData();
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
        if (AACustomUtils.isPay() || AARemoteConfig.getInstance().isTryVip()) { // 支付成功
            AAMainApp.getApp().getAppState().mIsVip = true;
            mSubBtn.setVisibility(View.GONE);
            mPayDesc.setVisibility(View.GONE);
            if (AACustomUtils.isPay()) {
                mSwitchButton.setChecked(true);
                mSwitchButton.setEnabled(false);
            } else {
                mSwitchButton.setChecked(false);
                mSwitchButton.setEnabled(true);
            }
        } else {
            AAMainApp.getApp().getAppState().mIsVip = false;
            mSubBtn.setVisibility(View.VISIBLE);
            mPayDesc.setVisibility(View.VISIBLE);
            mSwitchButton.setChecked(false);
            mSwitchButton.setEnabled(true);
        }
        mSubBtn.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_button_text)));
        mPayDesc.setText(Html.fromHtml(AARemoteConfig.getInstance().getString(AAContant.premium_description)));
        boolean isGameInstall = AACustomUtils.isAppInstalled(this, AAContant.EBALL_PKGNAME);
        if (isGameInstall) {
            mStartGameBtn.setText(getString(R.string.start_game));
        } else {
            mStartGameBtn.setText(getString(R.string.install_game));
        }
        reflashVipTitle();
        reflashGiftBox();
    }

    @Override
    public void onCheckedChanged(AASwitchButton view, boolean isChecked) {
        if (view == mSwitchButton) {
            if (isChecked && !AACustomUtils.isPay()) {
                Intent intent = new Intent(this, AAVPremiumActivity.class);
                intent.putExtra("source", AAContant.main_page_switch);
                startActivity(intent);
            }
        } else if (view == mNotificationSwitch && isChecked) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            boolean isEnable = notificationManager.areNotificationsEnabled();
            if (!isEnable) {
                AANotificationPageHelper.open(AAMainActivity.this);
            }
        }
    }

    public void startGame() {
        AAAppState appState = AAMainApp.getApp().getAppState();
        AAMMKVUtils.putBoolean(AAContant.lengthen_trackline, true);
        if (AACustomUtils.isPay() || AARemoteConfig.getInstance().isTryVip()) {
            appState.setRefect(AACustomUtils.isEnableBankShot());
            appState.mIsSupportThreeLines = AACustomUtils.isEnableThreeLines();
            AACustomUtils.updateGuideLineStyleAndState(true);
            if (!AARemoteConfig.getInstance().isSupport3Line()) { // 远程隐藏3line
                appState.mIsSupportThreeLines = false;
                AAMMKVUtils.putBoolean(AAContant.three_lines, false);
            }
        } else {
            AAMMKVUtils.putBoolean(AAContant.bank_shot, false);
            AAMMKVUtils.putBoolean(AAContant.three_lines, false);
            appState.setThreadLines(false);
        }
        startGameInline();
    }

    public void startGameInline() {
        if (checkGameEnv()) {
            if (AARemoteConfig.getInstance().getBoolean(AAContant.gamestart_choose_isenable)) { // 用户选择，后台直接控制失效
                if (AAMMKVUtils.getBoolean(AAContant.startchoose_noprompt, false) == false) {
                    AADlgCtrlUtils.showStartChooseDlg(this);
                } else {
                    Long startType = AAMMKVUtils.getLong(AAContant.startchoose_gametype, 0);
                    startGameByType(startType); // 保存的，就不可能为2了
                }
            } else {// gamestart_choose_isenable为false时，允许后台直接控制
                Long startType = AARemoteConfig.getInstance().getLong(AAContant.gamestart_type);
                startGameByType(startType);
            }
        } else {

        }
    }

    public void startGameByType(long startType) {
        if (startType == 2) { // gamestart_choose_isenable为false时，允许后台直接控制
            long minVerCode = AARemoteConfig.getInstance().getLong(AAContant.gamestart_min_vcode);
            long maxVerCode = AARemoteConfig.getInstance().getLong(AAContant.gamestart_max_vcode);
            long curVerCode = AACustomUtils.getVerCode();
            if (curVerCode < minVerCode || curVerCode > maxVerCode) {
                startType = 0;
            }
        }

        if (AACustomUtils.isPay() || AARemoteConfig.getInstance().isTryVip()) {
            // 仅在vip时才支持虚拟化运行
        } else {
            startType = 0; // 仅在vip时才支持虚拟化运行
        }

        if (!AACustomUtils.isSupportVAFullMode()) {
            AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
            AAMainApp.getApp().getAppState().mIsUseAI = true;
            AAMMKVUtils.putString(AACustomUtils.getEBallVersionName(AAMainApp.getApp()), ""); // 清空当前版本保存的eball norecord json
        }

        if (startType == 0) {
            AAReportUtils.getInstance().report(AAContant.gamestart_type0, null);
            ResolveInfo resoveInfo = AACustomUtils.getResoveInfo(AAContant.EBALL_PKGNAME);
            if (resoveInfo != null) {
                String name = resoveInfo.activityInfo.name;
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                intent.setComponent(new ComponentName(AAContant.EBALL_PKGNAME, name));
                try {
                    AAMainApp.getApp().getAppState().miCurrentStartType = 0;
                    AAMMKVUtils.putBoolean(AAContant.vafullmode_lines, false);
                    AAMainApp.getApp().getAppState().mIsUseAI = true;
                    startActivity(intent);
                } catch (Throwable e) {
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", e.getMessage());
                    AAReportUtils.getInstance().report(AAContant.main_page_launch_error, bundle);
                }
            }
        } else if (startType == 1) {
            AAReportUtils.getInstance().report(AAContant.gamestart_type1, null);
            AAMainApp.getApp().getAppState().miCurrentStartType = 1;
            AEManager.getInstance().startGameInVbox(this);
        } else {
            AAReportUtils.getInstance().report(AAContant.gamestart_type2, null);
            AADlgCtrlUtils.showGameExitDlg(this);
        }

        if (startType == 0) {
            mHandler.postDelayed(() -> {
                // 默认游戏启动后肯定返回 ROTATION_90
                int rotation = AACustomUtils.getRotation(AAMainApp.getApp());
                if (rotation == Surface.ROTATION_180 // 手机旋转180度
                        || rotation == Surface.ROTATION_0 // 手机处于正常状态
                ) {
                    AADlgCtrlUtils.showToast(getString(R.string.launch_app_error));
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", "incorrect orientation.");
                    AAReportUtils.getInstance().report(AAContant.main_page_launch_error, bundle);
                    return;
                }
                AAGameService.reStart(AAMainActivity.this);
                finish();
            }, 2000L);
        } else if (startType == 1) {
            mHandler.postDelayed(() -> { // 考虑到va启动比较慢，延迟5秒启动service
                AAGameService.reStart(AAMainActivity.this);
                finish();
            }, 5000L);
        }
    }

    public boolean checkGameEnv() {
        boolean isGameInstall = AACustomUtils.isAppInstalled(this, AAContant.EBALL_PKGNAME);
        if (!isGameInstall) {
            AAReportUtils.getInstance().report(AAContant.eball_no_install, null);
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.app_not_found))
                    .setPositiveButton(getString(R.string.download), (dialog, which) -> {
                        // 跳转到安装
                        AACustomUtils.launchAppMarketAction(
                                AAMainActivity.this,
                                AAContant.EBALL_PKGNAME,
                                "",
                                "");
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            alertDialog.show();
            return false;
        }
        if (!AAMainApp.getApp().isMainApp()) {
            String mainPkgName = AARemoteConfig.getInstance().getString(AAContant.rp_mainapp_pkgname);
            if (AACustomUtils.isAppInstalled(this, mainPkgName)) {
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


    // gamebooster
    private class InstalledAppListTask extends AsyncTask<Void, Void, List<String>> {

        @Override
        protected List<String> doInBackground(Void... voids) {
            try {
                return AARamBoosting.getInstance().getInstalledAppList();
            } catch (Exception e) {
                e.printStackTrace();
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<String> strings) {
            super.onPostExecute(strings);
            if (strings != null) {
                mInstalledAppList.clear();
                mInstalledAppList.addAll(strings);
            }
        }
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
        AAMLog.e(TAG, "[rpStart] start");
        mLottieGift.setVisibility(View.GONE);
        AADataBase.getInstance().trySaveRPDataBeforeRepack();
        new rpTask().execute(strParams);
    }

    private class rpTask extends AsyncTask<List<String>, Integer, Boolean> {
        boolean isRP = false;

        @Override
        protected Boolean doInBackground(List<String>... lists) {
            isRP = false;
            if (lists == null || lists.length != 1 || lists[0].size() != 2) {
                AAMLog.e(TAG, "[rpTask]-[doInBackground] params is invalid");
            } else {
                while (!AADataBase.getInstance().mIsSaveSuccessed.compareAndSet(true, false)) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException e) {
                        AAMLog.e(TAG, e.toString());
                    }
                    AAMLog.e(TAG, "[rpTask]-[doInBackground] wait for trySaveRPDataBeforeRepack finish");
                }

                mRepackSigner = new RpSigner(lists[0], new IRpListener() {
                    @Override
                    public void onProgress(int iProcess) {
                        publishProgress(iProcess);
                    }

                    @Override
                    public void onSucessed(String outputApkPath, String outputPkgName) {
                        AAMLog.e(TAG, "[rpTask]-[doInBackground]-[onSucessed]:" + outputApkPath + "(" + outputApkPath + ")");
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
                        AAMLog.e(TAG, "[rpTask]-[doInBackground]-[onFailed]:" + strErr);
                        isRP = false;
                    }
                });
                mRepackSigner.run();
            }
            AAMLog.e(TAG, "[rpTask]-[doInBackground] isRP:" + isRP);
            return isRP;
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            AAMLog.e(TAG, "[rpTask]-[onProgressUpdate]-[onProgress]:" + values[0]);
        }

        @Override
        protected void onPostExecute(Boolean aBoolean) {
            AAMLog.e(TAG, "[rpTask]-[onPostExecute] aBoolean:" + aBoolean.booleanValue());
            if (mRpKPHUGD != null && mRpKPHUGD.isShowing() && !isFinishing() && !isDestroyed()) {
                mRpKPHUGD.dismiss();
            }
            mRepackSigner = null;
            mLottieGift.setVisibility(View.VISIBLE);
            AAMainApp.getApp().postDelayed(() -> AACustomUtils.openApp(AAMainActivity.this, AADataBase.getInstance().mRpPkgName), 2000);
        }
    }
}
