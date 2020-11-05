package com.hj.aimassist.activity;

import android.animation.Animator;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.ext.IRepackListener;
import android.ext.RepackTool;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.TextUtils;

import android.view.Surface;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationManagerCompat;

import com.airbnb.lottie.LottieAnimationView;
import com.airbnb.lottie.LottieComposition;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.hj.aimassist.AppState;
import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.MainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.RemoteConfig;
import com.hj.aimassist.ads.AdsEngine;
import com.hj.aimassist.ads.AdsListener;
import com.hj.aimassist.ads.admob.AdMobAdsEngine;
import com.hj.aimassist.ads.ReportAdsListener;
import com.hj.aimassist.ads.fb.FbAdsEngine;
import com.hj.aimassist.bill.RBillHelper;
import com.hj.aimassist.bill.VerticalPremiumActivity;
import com.hj.aimassist.booster.RamBoosting;
import com.hj.aimassist.permission.PermissionUtils;
import com.hj.aimassist.permission.PermissionRequestInstance;
import com.hj.aimassist.process.service.GameService;
import com.hj.aimassist.utils.DlgCtrlUtils;
import com.hj.aimassist.utils.Contant;
import com.hj.aimassist.utils.CustomUtils;
import com.hj.aimassist.utils.MLog;
import com.hj.aimassist.utils.MMKVUtils;
import com.hj.aimassist.utils.NotificationPageHelper;
import com.hj.aimassist.utils.ReportUtils;
import com.hj.aimassist.utils.VersionUtils;
import com.hj.aimassist.view.HighlightRippleButton;
import com.hj.aimassist.view.SwitchButton;
import com.google.firebase.iid.FirebaseInstanceId;
import com.jaeger.library.StatusBarUtil;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends BaseActivity implements View.OnClickListener, SwitchButton.OnCheckedChangeListener, AdsListener {

    private HighlightRippleButton mSubBtn;
    private HighlightRippleButton mOneTimeConsumeBtn;
    private HighlightRippleButton mStartGameBtn;
    private ImageView mRateBtn;
    private ImageView mShareBtn;
    private SwitchButton mSwitchButton;
    private View mNotificationTip;
    private SwitchButton mNotificationSwitch;
    private TextView mPayDesc;
    private ImageView mSettingBtn;
    private ImageView mFaqBtn;
    private Handler mHandler;
    private int mAdLoadFailedCount;
    private long mAdLoadStartTime;
    private KProgressHUD mNetKPHUGD;
    private KProgressHUD mRewardKPHUD;
    private KProgressHUD mRepackKPHUGD;
    private int mIKPHUIDProgress;
    private boolean mIsTryPremium;
    public boolean mIsFront = false;
    private static final int REQUEST_TRYPAY_CODE = 1003;

    // gamebooster
    private FrameLayout mLottieBackground;
    private LottieAnimationView mLottieLoading;
    private TextView mBoostTextView;
    public ArrayList<String> mInstalledAppList = new ArrayList<>();
    private BroadcastReceiver mPackageChangeReceiver = null;

    public MainActivity() {
        mHandler = new Handler();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.ae_activity_main);
        MainApp.getApp().mMainActivity = this;
        initAds();
        initView();
        initGameBooster();
        reflashUI();
        checkChannelOrAnti();
        if (!tryShowNotifSetting()) {// 不要同时出现notif设置和tip弹框和rate弹框
            if (!tryShowRate()) {
                DlgCtrlUtils.tryShowTip(this);
            }
        }
        fcm();
        MainApp.getApp().getAppState().setRewardState(false);

        if (MMKVUtils.getBoolean(Contant.first_show_video, true)) {
            MMKVUtils.putBoolean(Contant.first_show_video, false);
            if (!CustomUtils.isPay()) {
                Intent intent = new Intent(this, VerticalPremiumActivity.class);
                intent.putExtra("source", Contant.first_show_video);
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
        if (mRewardKPHUD != null && (mRewardKPHUD.isShowing())) {
            mRewardKPHUD.dismiss();
            mRewardKPHUD = null;
        }
        if (mNetKPHUGD != null && (mNetKPHUGD.isShowing())) {
            mNetKPHUGD.dismiss();
            mNetKPHUGD = null;
        }
        if (MainApp.getApp().getAdsEngine() != null) {
            MainApp.getApp().getAdsEngine().mSet.remove(this);
        }
        super.onDestroy();
    }

    @Override
    protected void onPause() {
        mIsFront = false;
        if (mRewardKPHUD != null) {
            if ((mRewardKPHUD.isShowing()) && !isFinishing() && !isDestroyed()) {
                mRewardKPHUD.dismiss();
            }

            mRewardKPHUD = null;
        }

        if (mNetKPHUGD != null) {
            if ((mNetKPHUGD.isShowing()) && !isFinishing() && !isDestroyed()) {
                mNetKPHUGD.dismiss();
            }

            mNetKPHUGD = null;
        }
        super.onPause();
    }

    @Override
    protected void onResume() {
        mIsFront = true;
        reflashUI();
        super.onResume();
        if (!CustomUtils.isPay()) {
            // todo
        }

        if (mIsTryPremium) {
            mIsTryPremium = false;
            if (CustomUtils.isPay()) {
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
        if (!RBillHelper.getBill().handleActivityResult(requestCode, resultCode, data)) {
            super.onActivityResult(requestCode, resultCode, data);
        }
        if (requestCode == REQUEST_TRYPAY_CODE) {
            reflashUI();
        }
    }

    @Override
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.faq_us:{
                FaqActivity.start(this);
            }
            break;
            case R.id.home_setting_iv: {
                SettingActivity.start(this);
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
            case R.id.start_game_btn: {
                if (!checkGameEnv()) {
                    return;
                }

                boolean isCapture = PermissionUtils.isEnableCapture();
                boolean isFloat = PermissionUtils.isEnableFloat(this);
                if (isFloat) {
                    ReportUtils.getInstance().report(Contant.permission_float_ok, null);
                } else {
                    boolean alreadyRequest = MMKVUtils.getBoolean(Contant.already_request_float, false);
                    if (alreadyRequest) {
                        Bundle bundle = new Bundle();
                        bundle.putString("model", Build.MODEL);
                        bundle.putString("brand", Build.BRAND);
                        bundle.putString("apiVer", String.valueOf(Build.VERSION.SDK_INT));
                        bundle.putString("verCode", String.valueOf(VersionUtils.getVersionCode(MainActivity.this)));
                        ReportUtils.getInstance().report(Contant.devices_info, bundle);
                    }
                }
                if (isCapture && isFloat) {
                    startGame();
                    return;
                } else if (!isFloat || !MMKVUtils.getBoolean(Contant.permission_capture_showed, false)) {
                    if (!MMKVUtils.getBoolean(Contant.permission_capture_showed, false)) {
                        MMKVUtils.putBoolean(Contant.permission_capture_showed, true);
                    }

                    View inflate = getLayoutInflater().inflate(R.layout.ae_allow_permissions, null);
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
                    ReportUtils.getInstance().report(Contant.grant_permissions_continue_button_click, null);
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
                RBillHelper.getBill().consumeOneTime(this, new RBillHelper.IBillingListener() {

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

    private void fcm() {
        if (BuildConfig.DEBUG) { // 用于自测fcm时拿到token
            FirebaseInstanceId.getInstance().getInstanceId()
                    .addOnCompleteListener(task -> {
                        if (!task.isSuccessful()) {
                            MLog.e("", "getInstanceId failed", task.getException());
                            return;
                        }

                        // Get new Instance ID token
                        String token = task.getResult().getToken();
                        if (!TextUtils.isEmpty(token)) {
                            MLog.e("", "token:" + token);
                        }
                    });
        }
    }

    private void payVip() {
        RBillHelper.getBill().payVip(this, new RBillHelper.IBillingListener() {
            @Override
            public void onPurchaseSuccessed(String productId) {
                if (BuildConfig.DEBUG) {
                    DlgCtrlUtils.showToast("购买回调：" + productId);
                }
                if (RemoteConfig.getInstance().getCheckSubsList().contains(productId)
                        || RemoteConfig.getInstance().getString(Contant.premium_onetime_id).equalsIgnoreCase(productId)) {
                    CustomUtils.setPay(true);
                    Bundle bundle = new Bundle();
                    bundle.putString("source", Contant.bill_from_main_page_bottom_button);
                    ReportUtils.getInstance().report(Contant.bill_subscribe_succeed, bundle);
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

    private void checkChannelOrAnti() {
        int iRet = 0;
        if (!CustomUtils.isChannelValid()) {
            DlgCtrlUtils.showToast(getString(R.string.channel_tip));
            iRet = 1;
        } else if (CustomUtils.isBadAntiPkgEnv()) {
            iRet = 2;
        } else if (CustomUtils.isBadAntiVAEnv()) {
            DlgCtrlUtils.showToast(getString(R.string.va_tip));
            iRet = 3;
        }
        if (iRet != 0) {
            int finalIRet = iRet;
            MainApp.getApp().postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(finalIRet));
                ReportUtils.getInstance().report(Contant.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    private boolean tryShowRate() {
        if (!MMKVUtils.getBoolean(Contant.recommend_rating, false)) {
            if (CustomUtils.isPay()
                    || (RemoteConfig.getInstance().getBoolean(Contant.enable_rewarded_user_vote) && MMKVUtils.getInt(Contant.rewarded_video_view_count, 0) > 2)) {
                int iLaunchCount = MMKVUtils.getInt(Contant.recommend_rating_launch_count, 0);
                if (iLaunchCount % 4 == 3) {
                    ReportUtils.getInstance().report(Contant.main_page_rate_me_button_show, null);
                    DlgCtrlUtils.showRateDlg(this);
                    return true;
                }
                MMKVUtils.putInt(Contant.recommend_rating_launch_count, iLaunchCount + 1);
            }
        }
        return false;
    }

    private boolean tryShowNotifSetting() {
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (!isEnable && MMKVUtils.getBoolean(Contant.show_notify_setting, true)) {
            MMKVUtils.putBoolean(Contant.show_notify_setting, false);
            View inflate = getLayoutInflater().inflate(R.layout.ae_allow_notification, null);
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
                        NotificationPageHelper.open(MainActivity.this);
                        //PermissionRequestInstance.getInstance().goNotificationSwitch(MainActivity);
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

    private void initAds() {
        if (MainApp.getApp().getAdsEngine() == null) {
            if (RemoteConfig.getInstance().getString(Contant.ads_engine).equalsIgnoreCase(Contant.AdMob)) {
                MainApp.getApp().setAdsEngine(new AdMobAdsEngine(this));
            } else {
                MainApp.getApp().setAdsEngine(new FbAdsEngine(this));
            }

            AdsEngine adsEngine = MainApp.getApp().getAdsEngine();
            adsEngine.mSet.add(new ReportAdsListener(adsEngine.getAdsName()));
            adsEngine.mSet.add(this);

            if (RemoteConfig.getInstance().getBoolean(Contant.support_reward_video)) {
                adsEngine.initAds();
            }
        } else {
            MainApp.getApp().getAdsEngine().mSet.add(this);
        }
    }

    private void initView() {
        mSubBtn = findViewById(R.id.bottom_tv);
        mOneTimeConsumeBtn = findViewById(R.id.onetime_consume_btn);
        mRateBtn = findViewById(R.id.rate_us);
        mShareBtn = findViewById(R.id.share_us);
        mSwitchButton = findViewById(R.id.switch_button);
        mPayDesc = findViewById(R.id.payment_description);
        mStartGameBtn = findViewById(R.id.start_game_btn);
        mSettingBtn = findViewById(R.id.home_setting_iv);
        mFaqBtn = findViewById(R.id.faq_us);
        mNotificationSwitch = findViewById(R.id.switch_notification);
        mNotificationTip = findViewById(R.id.notification_tip);

        mSubBtn.setOnClickListener(this);
        mOneTimeConsumeBtn.setOnClickListener(this);
        mRateBtn.setOnClickListener(this);
        mShareBtn.setOnClickListener(this);
        mStartGameBtn.setOnClickListener(this);
        mSwitchButton.setOnCheckedChangeListener(this);
        mSettingBtn.setOnClickListener(this);
        mFaqBtn.setOnClickListener(this);
        mNotificationSwitch.setOnCheckedChangeListener(this);
    }

    public void initGameBooster() {
        if (RemoteConfig.getInstance().getBoolean(Contant.gameboost_isenable)) {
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
        mRepackKPHUGD = new KProgressHUD(this);
        mRepackKPHUGD.setStyle(KProgressHUD.Style.BAR_DETERMINATE)
                .setMaxProgress(100)
                .setLabel(getString(R.string.wait))
                .setDetailsLabel(getString(R.string.repack_wait_detail))
                .setCancellable(true)
                .setBackgroundColor(android.R.color.white)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        if (!mRepackKPHUGD.isShowing()) {
            mRepackKPHUGD.show();
        }
        RepackTool.start(new IRepackListener() {
            @Override
            public void onProgress(int iProcess) {
                runOnUiThread(() -> {
                    if (mRepackKPHUGD != null) {
                        mRepackKPHUGD.setProgress(iProcess);
                    }
                });

            }

            @Override
            public void onSucessed() {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "repack success", Toast.LENGTH_SHORT).show();
                    if (mRepackKPHUGD != null) {
                        mRepackKPHUGD.dismiss();
                    }
                });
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
                String finalStrErr = strErr;
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, finalStrErr, Toast.LENGTH_SHORT).show();
                    if (mRepackKPHUGD != null) {
                        mRepackKPHUGD.dismiss();
                    }
                });
            }
        });



//        mBoostTextView
//                .setText(String.format(getResources().getString(R.string.boosting_app), new Object[]{getString(R.string.app_name)}));
//        mBoostTextView.setAlpha(0.0f);
//        mLottieBackground.setVisibility(View.VISIBLE);
//        AlphaAnimation alphaAnimation = new AlphaAnimation(0.0f, 1.0f);
//        alphaAnimation.setDuration(280);
//        alphaAnimation.setFillAfter(true);
//        alphaAnimation.setRepeatCount(0);
//        mLottieBackground.startAnimation(alphaAnimation);
//        mLottieBackground.postDelayed(() -> {
//            mBoostTextView.setAlpha(1.0f);
//            mBoostTextView.clearAnimation();
//            AlphaAnimation alphaAnimation1 = new AlphaAnimation(0.0f, 0.9f);
//            alphaAnimation1.setDuration(320);
//            alphaAnimation1.setFillAfter(true);
//            alphaAnimation1.setRepeatCount(0);
//            mBoostTextView.startAnimation(alphaAnimation1);
//        }, 280);
//        mLottieBackground.postDelayed(() -> {
//            mBoostTextView.clearAnimation();
//            AlphaAnimation alphaAnimation12 = new AlphaAnimation(0.9f, 0.0f);
//            alphaAnimation12.setDuration(300);
//            alphaAnimation12.setFillAfter(true);
//            alphaAnimation12.setRepeatCount(0);
//            mBoostTextView.startAnimation(alphaAnimation12);
//        }, 1900);
//        mLottieLoading.addAnimatorListener(new Animator.AnimatorListener() {
//            @Override
//            public void onAnimationStart(Animator animation) {
//                RamBoosting.getInstance().boostRom(mInstalledAppList, getPackageName());
//            }
//
//            @Override
//            public void onAnimationEnd(Animator animation) {
//                mLottieBackground.clearAnimation();
//                mLottieBackground.setVisibility(View.GONE);
//            }
//
//            @Override
//            public void onAnimationCancel(Animator animation) {
//                mLottieBackground.clearAnimation();
//                mLottieBackground.setVisibility(View.GONE);
//            }
//
//            @Override
//            public void onAnimationRepeat(Animator animation) {
//
//            }
//        });
//        mLottieLoading.playAnimation();
    }

    public void reflashUI() {
        if (mOneTimeConsumeBtn != null) {
            if (BuildConfig.DEBUG) {
                mOneTimeConsumeBtn.setVisibility(View.VISIBLE);
            } else {
                mOneTimeConsumeBtn.setVisibility(View.GONE);
            }
        }
        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        boolean isEnable = notificationManager.areNotificationsEnabled();
        if (isEnable) {
            mNotificationTip.setVisibility(View.GONE);
        } else {
            mNotificationTip.setVisibility(View.VISIBLE);
            mNotificationSwitch.setChecked(false);
        }
        if (CustomUtils.isPay()) { // 支付成功
            MainApp.getApp().getAppState().mIsVip = true;
            mSubBtn.setVisibility(View.GONE);
            mPayDesc.setVisibility(View.GONE);
            mSwitchButton.setChecked(true);
            mSwitchButton.setEnabled(false);
        } else {
            MainApp.getApp().getAppState().mIsVip = false;
            mSubBtn.setVisibility(View.VISIBLE);
            mPayDesc.setVisibility(View.VISIBLE);
            mSwitchButton.setChecked(false);
            mSwitchButton.setEnabled(true);
        }
        mSubBtn.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_button_text)));
        mPayDesc.setText(Html.fromHtml(RemoteConfig.getInstance().getString(Contant.premium_description)));
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contant.EBALL_PKGNAME);
        if (isGameInstall) {
            mStartGameBtn.setText(getString(R.string.start_game));
        } else {
            mStartGameBtn.setText(getString(R.string.install_game));
        }
    }

    @Override
    public void onCheckedChanged(SwitchButton view, boolean isChecked) {
        if (view == mSwitchButton) {
            if (isChecked && !CustomUtils.isPay()) {
                Intent intent = new Intent(this, VerticalPremiumActivity.class);
                intent.putExtra("source", Contant.main_page_switch);
                startActivity(intent);
            }
        } else if (view == mNotificationSwitch && isChecked) {
            NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
            boolean isEnable = notificationManager.areNotificationsEnabled();
            if (!isEnable) {
                NotificationPageHelper.open(MainActivity.this);
            }
        }
    }

    public void startGame() {
        AppState appState = MainApp.getApp().getAppState();
        if (CustomUtils.isPay()) {
            appState.setRefect(CustomUtils.isEnableBankShot());
            appState.mIsSupportThreeLines = CustomUtils.isEnableThreeLines();
            CustomUtils.updateGuideLineStyleAndState(true);
            if (!RemoteConfig.getInstance().isSupport3Line()) { // 远程隐藏3line
                appState.mIsSupportThreeLines = false;
                MMKVUtils.putBoolean(Contant.three_lines, false);
            }
            startGameInline();
        } else {
            MMKVUtils.putBoolean(Contant.three_lines, false);
            appState.setThreadLines(false);
            if (!isFinishing() && !isDestroyed()) {
                if (MainApp.getApp().getAdsEngine().isInitAds() || !isSupportRewardVideo()) { // todo，暂时不写首次奖励
                    CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
                    builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                    builder.setTitle(getString(R.string.enable_feature_title));
                    String strMsg;
                    if (!isSupportRewardVideo()) {
                        strMsg = getString(R.string.enable_feature_message);
                    } else {
                        if (appState.mIsRewardState) { // 在激励时间内
                            strMsg = String.format(getString(R.string.ad_rewarded_remind), RemoteConfig.getInstance().getRewardValidPeriod() / 60000L);
                        } else {
                            strMsg = getString(R.string.enable_feature_message);
                        }
                    }
                    builder.setMessage(Html.fromHtml(strMsg));
                    builder.addButton(getResources().getString(R.string.try_premium),
                            getResources().getColor(R.color.p_button_text_color),
                            getResources().getColor(R.color.p_button_bg_color),
                            CFAlertDialog.CFAlertActionStyle.POSITIVE,
                            CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                            (dialog, which) -> { // try_premium
                                mIsTryPremium = true;
                                Intent intent = new Intent(this, VerticalPremiumActivity.class);
                                intent.putExtra("source", Contant.main_page_launch_game);
                                startActivity(intent);
                                ReportUtils.getInstance().report(Contant.launch_continue_dialog_try_premium, null);
                            });

                    if (isSupportRewardVideo()) {
                        long rewardAdquota = RemoteConfig.getInstance().getLong(Contant.reward_ad_quota);
                        if (MainApp.getApp().getRewardAdquota() > rewardAdquota) { // 激励次数超限
                            builder.addButton(RemoteConfig.getInstance().getString(Contant.reward_btn_text),
                                    getResources().getColor(R.color.s_button_text_color),
                                    getResources().getColor(R.color.s_button_bg_color),
                                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                    (dialog, which) -> { // View ad to get a chance to use
                                        ReportUtils.getInstance().report(Contant.reward_reach_limit, null);
                                        DlgCtrlUtils.showToast(getString(R.string.out_of_reward));
                                    });
                        } else if (!appState.mIsRewardState) {
                            builder.addButton(RemoteConfig.getInstance().getString(Contant.reward_btn_text),
                                    getResources().getColor(R.color.s_button_text_color),
                                    getResources().getColor(R.color.s_button_bg_color),
                                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                    (dialog, which) -> { // View ad to get a chance to use
                                        dialog.dismiss();
                                        ReportUtils.getInstance().report(Contant.launch_continue_dialog_view_video, null);
                                        mHandler.postDelayed(new Runnable() { // 跳转到 z函数 jeb识别不出
                                            @Override
                                            public void run() { // 看激励广告
                                                showRewarded();
                                            }
                                        }, 200L);
                                    });
                        } else { // 这里后续加入首次，这时是继续看激励
                            builder.addButton(getResources().getString(R.string.btn_continue),
                                    getResources().getColor(R.color.s_button_text_color),
                                    getResources().getColor(R.color.s_button_bg_color),
                                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                    (dialog, which) -> { // View ad to get a chance to use
                                        dialog.dismiss();
                                        ReportUtils.getInstance().report(Contant.reward_continue_dialog_show, null);
                                        monitorRewardPeriod();
                                    });
                        }
                    }

                    builder.show();
                    ReportUtils.getInstance().report(Contant.launch_continue_dialog_show, null);
                } else { // 如果广告没加载
                    ReportUtils.getInstance().report(Contant.main_page_show_waiting_network_dialog, null);
                    mNetKPHUGD = new KProgressHUD(this);
                    mNetKPHUGD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                            .setDetailsLabel(getString(R.string.waiting_network))
                            .setLabel(getString(R.string.wait))
                            .setCancellable(true)
                            .setDimAmount(0.5f)
                            .setAnimationSpeed(2);
                    if (!mNetKPHUGD.isShowing()) {
                        mNetKPHUGD.show();
                    }
                    mHandler.postDelayed(() -> {
                        if (mNetKPHUGD != null && mNetKPHUGD.isShowing() && !isFinishing() && !isDestroyed()) {
                            mNetKPHUGD.dismiss();
                            DlgCtrlUtils.showToast(getString(R.string.time_invalid));
                            ReportUtils.getInstance().report(Contant.main_page_network_error, null);
                        }
                    }, 30000L);
                    mHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            loadingNet();
                        }
                    }, 3000L);

                }
            }
        }
    }

    public void startGameInline() {
        if (checkGameEnv()) {
            ResolveInfo resoveInfo = CustomUtils.getResoveInfo(Contant.EBALL_PKGNAME);
            if (resoveInfo != null) {
                String name = resoveInfo.activityInfo.name;
                Intent intent = new Intent(Intent.ACTION_MAIN);
                intent.addCategory(Intent.CATEGORY_LAUNCHER);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
                intent.setComponent(new ComponentName(Contant.EBALL_PKGNAME, name));
                try {
                    startActivity(intent);
                } catch (Throwable e) {
                    Bundle bundle = new Bundle();
                    bundle.putString("exception", e.getMessage());
                    ReportUtils.getInstance().report(Contant.main_page_launch_error, bundle);
                }
                mHandler.postDelayed(() -> {
                    // 默认游戏启动后肯定返回 ROTATION_90
                    int rotation = CustomUtils.getRotation(MainApp.getApp());
                    if (rotation == Surface.ROTATION_180 // 手机旋转180度
                            || rotation == Surface.ROTATION_0 // 手机处于正常状态
                    ) {
                        DlgCtrlUtils.showToast(getString(R.string.launch_app_error));
                        Bundle bundle = new Bundle();
                        bundle.putString("exception", "incorrect orientation.");
                        ReportUtils.getInstance().report(Contant.main_page_launch_error, bundle);
                        return;
                    }
                    GameService.reStart(MainActivity.this);
                    finish();
                }, 2000L);
            }
        } else {

        }
    }

    public boolean checkGameEnv() {
        boolean isGameInstall = CustomUtils.isAppInstalled(this, Contant.EBALL_PKGNAME);
        if (!isGameInstall) {
            ReportUtils.getInstance().report(Contant.eball_no_install, null);
            AlertDialog alertDialog = new AlertDialog.Builder(this)
                    .setMessage(getString(R.string.app_not_found))
                    .setPositiveButton(getString(R.string.download), (dialog, which) -> {
                        // 跳转到安装
                        CustomUtils.launchAppMarketAction(
                                MainActivity.this,
                                Contant.EBALL_PKGNAME,
                                "",
                                "");
                    })
                    .setNegativeButton(getString(R.string.cancel), null)
                    .create();
            alertDialog.show();
            return false;
        }
        return true;
    }

    public void showRewarded() {
        AdsEngine adsEngine = MainApp.getApp().getAdsEngine();
        if (null != adsEngine && adsEngine.isInitAds() && adsEngine.isInitRewarded()) {
            adsEngine.showRewardedAd();
            return;
        }
        ReportUtils.getInstance().report(Contant.reward_ad_not_loaded, null);
        mRewardKPHUD = new KProgressHUD(this);
        long process = RemoteConfig.getInstance().getLong(Contant.reward_no_ad_progress);
        mRewardKPHUD.setStyle(KProgressHUD.Style.ANNULAR_DETERMINATE)
                .setMaxProgress(new Long(process).intValue())
                .setLabel(getString(R.string.wait))
                .setDetailsLabel(getString(R.string.loading_ad_video))
                .setCancellable(true)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        mIKPHUIDProgress = 0;
        mRewardKPHUD.setProgress(mIKPHUIDProgress);
        if (!mRewardKPHUD.isShowing()) {
            mRewardKPHUD.show();
        }
        mHandler.postDelayed(() -> loadingRewarded(), 1000L);
    }

    public void loadingNet() {
        if (mNetKPHUGD != null && (mNetKPHUGD.isShowing()) && !isFinishing() && !isDestroyed()) {
            if (MainApp.getApp().getAdsEngine().isInitAds()) {
                mNetKPHUGD.dismiss();
                startGame();
                return;
            }

            new Handler().postDelayed(() -> loadingNet(), 3000L);
        }
    }

    public void loadingRewarded() {
        if (mRewardKPHUD != null && (mRewardKPHUD.isShowing())) {
            ++mIKPHUIDProgress;
            mRewardKPHUD.setProgress(mIKPHUIDProgress);
            long process = RemoteConfig.getInstance().getLong(Contant.reward_no_ad_progress);
            if (mIKPHUIDProgress >= process) {
                mRewardKPHUD.dismiss();
                ReportUtils.getInstance().report(Contant.rareward_no_ad_timeout, null);
                setInRewardState();
                startGame();
                return;
            }
            mHandler.postDelayed(() -> loadingRewarded(), 1000L);
        }
    }

    public boolean isSupportRewardVideo() {
        return RemoteConfig.getInstance().getBoolean(Contant.support_reward_video);
    }

    public void setInRewardState() {
        MainApp.getApp().getAppState().setRewardState(true);
        MainApp.getApp().addRewardAdquota(1L);
        MMKVUtils.putBoolean(Contant.lengthen_trackline, true);
        MMKVUtils.putBoolean(Contant.bank_shot, false);
    }

    public void monitorRewardPeriod() {
        long delayMillis = RemoteConfig.getInstance().getRewardValidPeriod()
                - RemoteConfig.getInstance().getLong(Contant.reward_invalid_remind_duration);
        mHandler.postDelayed(() ->
                DlgCtrlUtils.showToast(String.format(getString(R.string.ad_timeout_remind),
                        RemoteConfig.getInstance().getLong(Contant.reward_invalid_remind_duration) / 60000L)), delayMillis);
        mHandler.postDelayed(() -> {
            AppState appState = MainApp.getApp().getAppState();
            DlgCtrlUtils.showToast(getString(R.string.ad_timeout_notification));
            appState.setRewardState(false);
            MMKVUtils.putBoolean(Contant.lengthen_trackline, false);
            MMKVUtils.putBoolean(Contant.bank_shot, false);
            CustomUtils.setGuideLineStyle(Contant.thin);
            appState.setTraceline(false);
            appState.setRefect(false);
            appState.setLineStyle(0);
        }, RemoteConfig.getInstance().getRewardValidPeriod());

        // 这里启动游戏了，在前面设置超时
        AppState appState = MainApp.getApp().getAppState();
        appState.setRefect(false);
        appState.setThreadLines(false);
        appState.setLineStyle(0);
        startGameInline();
    }

    @Override
    public void onAdInitComplete() {
    }

    @Override
    public void onAdClosed() {
        if (MainApp.getApp().getAppState().mIsRewardState) {
            startGame();
        }
    }

    @Override
    public void onAdLoaded() {
        if (mRewardKPHUD != null) {
            if (mRewardKPHUD.isShowing() && !isFinishing() && !isDestroyed()) {
                mRewardKPHUD.dismiss();
                mHandler.postDelayed(() -> showRewarded(), 200L);
            }
            mRewardKPHUD = null;
        }
    }

    @Override
    public void onAdLoadFailed(int errorCode, String errorStr) {
        try {
            if (System.currentTimeMillis() - mAdLoadStartTime > 300000L) {
                mAdLoadStartTime = System.currentTimeMillis();
                mAdLoadFailedCount = 0;
            }

            if (mAdLoadFailedCount < 3) {
                mHandler.postDelayed(() -> {
                    if (MainApp.getApp().getAdsEngine().isInitAds()) {
                        MainApp.getApp().getAdsEngine().initRewardedAd();
                    }
                }, 1000L);
            }
            mAdLoadFailedCount++;
        } catch (Exception e) {
            //
        }
    }

    @Override
    public void onAdOpened() {
    }

    @Override
    public void onAdUserEarnedReward() {
        setInRewardState();
    }

    // gamebooster
    private class InstalledAppListTask extends AsyncTask<Void, Void, List<String>> {

        @Override
        protected List<String> doInBackground(Void... voids) {
            try {
                return RamBoosting.getInstance().getInstalledAppList();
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
}
