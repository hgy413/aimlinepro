package com.hj.aimassist.activity;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.util.Log;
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
import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.ext.RpHelper;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAMMKVUtils;
import com.hj.aimassist.utils.AAReportUtils;
import com.jaeger.library.StatusBarUtil;

import java.util.ArrayList;

import static com.hj.aimassist.ext.RpHelper.UNINSTALL_CODE;

public class AASplashActivity extends AABaseActivity {
    private static final String TAG = "AASplashActivity";
    private int miTryRemoteLoadCount = 0;
    private static final int REQUEST_CODE = 3;

    private RelativeLayout rp_rlWaitChildCheck;
    private TextView rp_tvWait;
    private ProgressBar rp_pbWait;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        StatusBarUtil.setTranslucent(this);
        setContentView(R.layout.aa_activity_splash);
        setFullScreenMode(this);
        if (!AAMainApp.getApp().isMainApp()) {
            rp_init();
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !checkPermission()) {
                requestPermission(); // 只有主包才需要请求SD卡读写权限
            } else {
                init();
            }
        }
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
                        RpHelper.uninstallPackageForResult(this, mainPkgName, 331);
                    });
            builder.show();

        } else {
            new rpCheckTask().execute();
        }
    }

    public void init() {
        RelativeLayout rlNotifyGuide = findViewById(R.id.rl_notify_guide);
        if (AAMMKVUtils.getBoolean(AAContant.first_splash, true)) {
            AAMMKVUtils.putBoolean(AAContant.first_splash, false);
        }
        if (AAMMKVUtils.getBoolean(AAContant.show_notify_guide, true)) {
            rlNotifyGuide.setVisibility(View.VISIBLE);
            findViewById(R.id.btn_guide_ok).setOnClickListener(v -> {
                rlNotifyGuide.setVisibility(View.GONE);
                new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
            });
            AAMMKVUtils.putBoolean(AAContant.show_notify_guide, false);
        } else {
            rlNotifyGuide.setVisibility(View.GONE);
            checkRemoteLoad(); // 尝试8次等待远端配置拉取成功
        }
        AAReportUtils.getInstance().report(AAContant.app_start, null);
        AAReportUtils.getInstance().report(AAContant.splash_page_show, null);
    }

    public void checkRemoteLoad() {
        if (miTryRemoteLoadCount >= 8 || AAMainApp.getApp().getAppState().mIsRemoteLoad) {
            if (AAMainApp.getApp().getAppState().mIsRemoteLoad) {
                Bundle bundle = new Bundle();
                bundle.putString("count", String.valueOf(miTryRemoteLoadCount));
                AAReportUtils.getInstance().report(AAContant.app_remote_config_fast_loaded, bundle);
            } else {
                AAReportUtils.getInstance().report(AAContant.app_remote_config_failed_loaded, null);
                // 防止远程配置没有拉取成功的状态，也就是不会走addOnCompleteListener回调
                AACustomUtils.tryForceCheckVip();
            }
            startMain();
            return;
        }

        miTryRemoteLoadCount++;
        new Handler().postDelayed(() -> checkRemoteLoad(), 1000L);
    }

    private void startMain() {
        startActivity(new Intent(AASplashActivity.this, AAMainActivity.class));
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
            AAMLog.e(TAG, "[rpCheckTask] start");
            // 1.超时30秒自校验未完成主动退出
            Runnable timoutRunnable = () -> {
                rp_checkState = rpState.TIMOUT;
                updateWaitInfo("Self-checking Timeout...", true);
                isLoopWait = false;
            };
            AAMainApp.getApp().postDelayed(timoutRunnable, 30000); // 30s

            while (isLoopWait) {
                try {
                    Thread.sleep(800);

                    // 2.必须拉取成功远程配置，因为远程配置可以控制随机包强制退出
                    if (!AAMainApp.getApp().getAppState().mIsRemoteLoad) {
                        updateWaitInfo("Waiting for fetch remote config...", false);
                        continue;
                    }

                    // 	3.如果远程配置开启了网络时间校验，则必须拉取到网络时间，未开启就使用本地时间
                    if (AARemoteConfig.getInstance().getBoolean(AAContant.rp_check_time_net_isenable)) {
                        if (!AARemoteConfig.getInstance().isInitNetTime) {
                            updateWaitInfo("Waiting for fetch net time...", false);
                            continue;
                        }

                        if (AARemoteConfig.getInstance().mInitNetTime == 0) {
                            updateWaitInfo("Please keep network normal..", false);
                            rp_checkState = rpState.NETTIME_ERROR;
                            break;
                        }
                    }

                    // 4.如果远程配置开启了数据库校验，则必须拉取到远程数据库数据，拉取成功后比较token，包名，android 和远程数据库完全一致
                    if (AARemoteConfig.getInstance().getBoolean(AAContant.rp_check_datebase_isenable)) {
                        if (!AADataBase.getInstance().mIsInitData) {
                            updateWaitInfo("Waiting for fetch remote datebase...", false);
                            continue;
                        }
                        if (!AADataBase.getInstance().rp_checkValid()) {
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

                    AAMLog.e(TAG, "exit loop");
                    isLoopWait = false;
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            return rp_checkState;
        }

        @Override
        protected void onPostExecute(rpState iRet) {
            AAMLog.e(TAG, "[rpCheckTask] end:" + iRet);
            switch (iRet) {
                case OK: {
                    rp_rlWaitChildCheck.setVisibility(View.GONE);
                    init();
                }
                break;
                case TIMOUT:
                case NETTIME_ERROR: {
                    AAMainApp.getApp().postDelayed(() -> {
                        finish();
                        System.exit(0);
                    }, 2000L);
                }
                break;
                case DATABASE_ERROR: {
                    RpHelper.uninstallPackageForResult(AASplashActivity.this, AAMainApp.getApp().getPackageName(), 332);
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
            AAMLog.e(TAG, strWait);
            runOnUiThread(() -> {
                if (isHidePB) {
                    rp_pbWait.setVisibility(View.GONE);
                }
                rp_tvWait.setText(strWait);
            });
        }

        private boolean checkValidTime() {
            try {
                long currTime = AARemoteConfig.getInstance().mInitNetTime;
                if (AARemoteConfig.getInstance().mInitNetTime == 0) { // 说明没有开网络时间强校验，否则这一步到不了
                    currTime = System.currentTimeMillis();
                }
                long expiredTime = 0;
                if (AARemoteConfig.getInstance().getBoolean(AAContant.rp_check_datebase_isenable)) {
                    AAMLog.e(TAG, "remoteTimeOut:" + AADataBase.getInstance().mRPData.mTimeOut);
                    expiredTime = AACustomUtils.convertBJTime(AADataBase.getInstance().mRPData.mTimeOut);
                } else {
                    String localTimeOut = AACustomUtils.encryptAndDencrypt(AACustomUtils.getMetaData().getString("test3"), 'c');
                    AAMLog.e(TAG, "localTimeOut:" + localTimeOut);
                    expiredTime = AACustomUtils.convertBJTime(localTimeOut);
                }
                if (currTime < expiredTime) {
                    return true;
                }
            } catch (Exception e) {
                AAMLog.e(TAG, e.toString());
            }
            return false;
        }
    }

    private void onHandleExpiredApp() {
        CFAlertDialog.Builder builder = new CFAlertDialog.Builder(this);
        builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
        builder.setTitle(getString(R.string.rp_expired_title));
        builder.setMessage(Html.fromHtml(getString(R.string.rp_expired_message)));
        String mainPkgName = AARemoteConfig.getInstance().getString(AAContant.rp_mainapp_pkgname);
        AAMLog.e(TAG, "mainPkgName:" + mainPkgName);
        boolean isInstallMain = AACustomUtils.isAppInstalled(this, mainPkgName);
        String strBtn = "OPen Main App";
        if (!isInstallMain) {
            strBtn = "Download Main App";
        }
        builder.addButton(strBtn,
                getResources().getColor(R.color.p_button_text_color),
                getResources().getColor(R.color.p_button_bg_color),
                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                (dialog, which) -> {
                    dialog.dismiss();
                    if (isInstallMain) {
                        AACustomUtils.openApp(this, mainPkgName);
                    } else {
                        AACustomUtils.launchAppMarketAction(this, mainPkgName, "", "");
                    }
                    AAMainApp.getApp().postDelayed(() -> {
                        finish();
                        System.exit(0);
                    }, 2000L);
                });
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (331 == requestCode) {
            AAMLog.e(TAG, "331:" + resultCode);
            if (resultCode != RESULT_OK) {
                AAMainApp.getApp().postDelayed(() -> {
                    finish();
                    System.exit(0);
                }, 2000L);
            } else {
                new rpCheckTask().execute();
            }
        }
        if (332 == requestCode) {
            switch (rp_checkState) {
                case DATABASE_ERROR: {
                    AAMainApp.getApp().postDelayed(() -> {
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
