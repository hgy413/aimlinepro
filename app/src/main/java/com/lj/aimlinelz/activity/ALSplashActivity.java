package com.lj.aimlinelz.activity;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;

import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.ext.RpHelper;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.ReportUtils;
import com.lj.aimlinelz.R;
import com.jaeger.library.StatusBarUtil;

import java.util.ArrayList;
import java.util.regex.Matcher;

public class ALSplashActivity extends ALBaseActivity {
    private static final String TAG = "APSplashActivity";
    private int miTryRemoteLoadCount = 0;
    private static final int REQUEST_CODE = 3;

    private RelativeLayout rp_rlWaitChildCheck;
    private TextView rp_tvWait;
    private ProgressBar rp_pbWait;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        if (handleNotify()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_splash);
        setFullScreenMode(this);
        if (!MainApp.getApp().isMainApp()) {
            rp_init();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !checkPermission()) {
                requestPermission(); // 只有主包才需要请求SD卡读写权限
            } else {
                init();
            }
        }
    }

    private boolean handleNotify() { // 返回true表示退出
        try {
            Intent intent = getIntent();
            if (intent != null) {
                if (intent.getAction().equalsIgnoreCase(Contants.action_stop)) {
                    Log.e(TAG, "action_stop");
                    Intent newIntent = new Intent();
                    newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    newIntent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    newIntent.setData(Uri.parse("package:" + getPackageName()));
                    MainApp.getApp().startActivity(newIntent);
                    return true;
                } else {

                }
            }
        } catch (Throwable e) {
            //
        }
        return false;
    }

    private void rp_init() {
        rp_rlWaitChildCheck = findViewById(R.id.rp_rl_wait_childcheck);
        rp_tvWait = rp_rlWaitChildCheck.findViewById(R.id.rp_tv_wait);
        rp_pbWait = rp_rlWaitChildCheck.findViewById(R.id.rp_pb_wait);
        rp_rlWaitChildCheck.setVisibility(View.VISIBLE);
        findViewById(R.id.rp_btn_exit).setOnClickListener(v -> {
            finish();
            System.exit(0);
        });
        new rpCheckTask().execute();
    }

    public void init() {
        RelativeLayout rlNotifyGuide = findViewById(R.id.rl_notify_guide);
        if (MMKVUtils.getBoolean(Contants.first_splash, true)) {
            MMKVUtils.putBoolean(Contants.first_splash, false);
        }
        if (MMKVUtils.getBoolean(Contants.show_notify_guide, true)) {
            rlNotifyGuide.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_guide_ok).setOnClickListener(v -> {
                rlNotifyGuide.setVisibility(View.GONE);
                new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
            });
            MMKVUtils.putBoolean(Contants.show_notify_guide, false);
        } else {
            rlNotifyGuide.setVisibility(View.GONE);
            checkRemoteLoad(); // 尝试8次等待远端配置拉取成功
        }
        ReportUtils.getInstance().report(Contants.app_start, null);
        ReportUtils.getInstance().report(Contants.splash_page_show, null);
    }

    public void checkRemoteLoad() {
        if (miTryRemoteLoadCount >= 8 || MainApp.getApp().getAppState().mIsRemoteLoad) {
            if (MainApp.getApp().getAppState().mIsRemoteLoad) {
                Bundle bundle = new Bundle();
                bundle.putString("count", String.valueOf(miTryRemoteLoadCount));
                ReportUtils.getInstance().report(Contants.app_remote_config_fast_loaded, bundle);
            } else {
                ReportUtils.getInstance().report(Contants.app_remote_config_failed_loaded, null);
                // 防止远程配置没有拉取成功的状态，也就是不会走addOnCompleteListener回调
                CustomUtils.tryForceCheckVip();
            }
            startMain();
            return;
        }

        miTryRemoteLoadCount++;
        new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
    }

    private void startMain() {
        startActivity(new Intent(ALSplashActivity.this, ALMainActivity.class));
        finish();
        overridePendingTransition(0, 0);
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (checkPermission()) {
            Log.i(TAG, "All required permissions were granted");
            init();
        } else if (shouldShowRequestPermissionRationale(Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            showDenyTips();
        } else {
            Toast.makeText(this, getString(R.string.perm_toast), Toast.LENGTH_LONG).show();
            new Handler().postDelayed(() -> finish(), 2000L);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private boolean checkPermission() {
        return checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED;
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void requestPermission() {
        int iRet = checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        ArrayList<String> permissionList = new ArrayList();
        if (iRet != PackageManager.PERMISSION_GRANTED) {
            permissionList.add(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        }
        if (!permissionList.isEmpty()) {
            requestPermissions(permissionList.toArray(new String[permissionList.size()]), REQUEST_CODE);
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void showDenyTips() {
        String strMsg = getString(R.string.perm_unknown);
        if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            strMsg = getString(R.string.perm_storage);
        }
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(getString(R.string.denied_title));
        builder.setMessage(strMsg);
        builder.setPositiveButton(getString(R.string.ask_again),
                (dialogInterface, i) -> requestPermission());

        builder.setNegativeButton(getString(R.string.dismiss),
                (dialogInterface, i) -> {
                    finish();
                    Log.w(TAG, "Required permissions were denied!");
                });
        builder.show();
    }

    enum rpState {OK, TIMOUT, NETTIME_ERROR, DATABASE_ERROR, EXPIRED_ERROR}

    rpState rp_checkState = rpState.OK;

    private class rpCheckTask extends AsyncTask<Void, Void, rpState> {
        boolean isLoopWait = true;

        @Override
        protected rpState doInBackground(Void... voids) {
            MLog.e(TAG, "[rpCheckTask] start");
            // 1.超时30秒自校验未完成主动退出
            Runnable timoutRunnable = () -> {
                rp_checkState = rpState.TIMOUT;
                updateWaitInfo("Self-checking Timeout...", true);
                isLoopWait = false;
            };
            MainApp.getApp().postDelayed(timoutRunnable, 30000); // 30s

            while (isLoopWait) {
                try {
                    Thread.sleep(800);

                    // 2.必须拉取成功远程配置，因为远程配置可以控制随机包强制退出
                    if (!MainApp.getApp().getAppState().mIsRemoteLoad) {
                        updateWaitInfo("Waiting for fetch remote config...", false);
                        continue;
                    }

                    // 	3.如果远程配置开启了网络时间校验，则必须拉取到网络时间，未开启就使用本地时间
                    if (RemoteConfig.getInstance().getBoolean(Contants.rp_check_time_net_isenable)) {
                        if (!RemoteConfig.getInstance().isInitNetTime) {
                            updateWaitInfo("Waiting for fetch net time...", false);
                            continue;
                        }

                        if (RemoteConfig.getInstance().mInitNetTime == 0) {
                            updateWaitInfo("Please keep network normal..", false);
                            rp_checkState = rpState.NETTIME_ERROR;
                            break;
                        }
                    }

                    // 4.如果远程配置开启了数据库校验，则必须拉取到远程数据库数据，拉取成功后比较token，包名，android 和远程数据库完全一致
                    if (RemoteConfig.getInstance().getBoolean(Contants.rp_check_datebase_isenable)) {
                        if (!ALDataBase.getInstance().mIsInitData) {
                            updateWaitInfo("Waiting for fetch remote datebase...", false);
                            continue;
                        }
                        if (!ALDataBase.getInstance().rp_checkValid()) {
                            updateWaitInfo("Remote datebase Check failed, will auto exit...", true);
                            rp_checkState = rpState.DATABASE_ERROR;
                            break;
                        }
                    }

                    //	5.校验随机包是否在有效期，优先使用网络时间，优先使用远程数据库的过期时间，否则使用本APP自带的过期时间
                    if (!checkValidTime()) {
                        updateWaitInfo("Expired...", true);
                        rp_checkState = rpState.EXPIRED_ERROR;
                        break;
                    }

                    MLog.e(TAG, "exit loop");
                    isLoopWait = false;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            return rp_checkState;
        }

        @Override
        protected void onPostExecute(rpState iRet) {
            MLog.e(TAG, "[rpCheckTask] end:" + iRet);
            switch (iRet) {
                case OK: {
                    rp_rlWaitChildCheck.setVisibility(View.GONE);
                    init();
                }
                break;
                case TIMOUT:
                case NETTIME_ERROR: {
                    MainApp.getApp().postDelayed(() -> {
                        finish();
                        System.exit(0);
                    }, 2000L);
                }
                break;
                case DATABASE_ERROR: {
                    RpHelper.uninstallPackageForResult(ALSplashActivity.this, MainApp.getApp().getPackageName(), 332);
                }
                break;
                case EXPIRED_ERROR: {
                    onHandleExpiredApp();
                }
                break;
                default:
                    break;
            }
        }

        private void updateWaitInfo(String strWait, boolean isHidePB) {
            MLog.e(TAG, strWait);
            runOnUiThread(() -> {
                if (isHidePB) {
                    rp_pbWait.setVisibility(View.GONE);
                }
                rp_tvWait.setText(strWait);
            });
        }

        private boolean checkValidTime() {
            try {
                long currTime = RemoteConfig.getInstance().mInitNetTime;
                if (RemoteConfig.getInstance().mInitNetTime == 0) { // 说明没有开网络时间强校验，否则这一步到不了
                    currTime = System.currentTimeMillis();
                }
                long expiredTime = 0;
                if (RemoteConfig.getInstance().getBoolean(Contants.rp_check_datebase_isenable)) {
                    MLog.e(TAG, "remoteTimeOut:" + ALDataBase.getInstance().mRPData.mTimeOut);
                    expiredTime = CustomUtils.convertBJTime(ALDataBase.getInstance().mRPData.mTimeOut);
                } else {
                    String localTimeOut = CustomUtils.encryptAndDencrypt(CustomUtils.getMetaData().getString("test3"), 'c');
                    MLog.e(TAG, "localTimeOut:" + localTimeOut);
                    expiredTime = CustomUtils.convertBJTime(localTimeOut);
                }
                if (currTime < expiredTime) {
                    return true;
                }
            } catch (Exception e) {
                MLog.e(TAG, e.toString());
            }
            return false;
        }
    }

    private void onHandleExpiredApp() {
        CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
        builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
        builder.setTitle(getString(R.string.rp_expired_title));
        builder.setMessage(Html.fromHtml(getString(R.string.rp_expired_message)));
        String mainPkgName = RemoteConfig.getInstance().getString(Contants.rp_mainapp_pkgname);
        MLog.e(TAG, "mainPkgName:" + mainPkgName);
        boolean isInstallMain = CustomUtils.isAppInstalled(this, mainPkgName);
        String strBtn = "Open MainApp to generate";
        if (!isInstallMain) {
            strBtn = "Download MainApp to generate";
        }
        builder.addButton(strBtn,
                getResources().getColor(R.color.p_button_text_color),
                getResources().getColor(R.color.p_button_bg_color),
                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                (dialog, which) -> {
                    dialog.dismiss();
                    if (isInstallMain) {
                        CustomUtils.openApp(this, mainPkgName);
                    } else {
                        String strDownLoadUrl = RemoteConfig.getInstance().getString(Contants.rp_mainapp_downurl);
                        if (!TextUtils.isEmpty(strDownLoadUrl)) {
                            Matcher matcher = Patterns.WEB_URL.matcher(strDownLoadUrl);
                            if (matcher.find()) {
                                Uri uri = Uri.parse(matcher.group());
                                Intent intent = new Intent(Intent.ACTION_VIEW, uri);
                                startActivity(intent);
                            } else {
                                CustomUtils.launchAppMarketAction(this, mainPkgName, "", "");
                            }
                        } else {
                            CustomUtils.launchAppMarketAction(this, mainPkgName, "", "");
                        }
                    }
                    MainApp.getApp().postDelayed(() -> {
                        // 砍掉立即卸载随机包的流程 改为覆盖升级
                        // RpHelper.uninstallPackageForResult(ALSplashActivity.this, MainApp.getApp().getPackageName(), 335);
                        finish();
                        System.exit(0);
                    }, 2000L);
                });
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (332 == requestCode) {
            switch (rp_checkState) {
                case DATABASE_ERROR: {
                    MainApp.getApp().postDelayed(() -> {
                        finish();
                        System.exit(0);
                    }, 2000L);
                }
                break;
                default:
                    break;
            }
        }
    }
}
