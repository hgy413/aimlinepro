package com.lj.aimlinepro.permission;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;


import androidx.annotation.Nullable;

import com.lj.aimlinepro.activity.APBaseActivity;
import com.lj.aimlinepro.newpermission.APRomUtils;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APMMKVUtils;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.newpermission.APFloatWindowManager;

public class APRequestOverlayActivity extends APBaseActivity {

    public static int REQUESTOVERLAY_CODE = 101;
    public Handler handler = new Handler();

    public static void start(Context context) {
        Intent intent = new Intent(context, APRequestOverlayActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        APReportUtils.getInstance().report(APContant.permission_float_start, null);
        APMMKVUtils.putBoolean(APContant.already_request_float, true);
        APFloatWindowManager.getInstance().applyPermission(this, REQUESTOVERLAY_CODE);
//        int iMIUIVersion = -1;
//        if (PermissionMIUIUtils.isMIUI()) {
//            // https://smarxpan.github.io/2017/04/13/MIUI%E8%B7%B3%E8%BD%AC%E8%87%B3%E6%9D%83%E9%99%90%E8%AE%BE%E7%BD%AE%E9%A1%B5%E9%9D%A2/
//            String line = PermissionMIUIUtils.getSystemProperty("ro.miui.ui.version.name");
//            if (!TextUtils.isEmpty(line)) {
//                try {
//                    iMIUIVersion = Integer.parseInt(line.substring(1));
//                } catch (Throwable e) {
//                    iMIUIVersion = -1;
//                }
//                if (-1 != iMIUIVersion) {
//                    if (iMIUIVersion == 5) {
//                        try {
//                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
//                            intent.setData(Uri.fromParts("package", getPackageName(), null));
//                            startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                        } catch (Exception e) {
//                            finish();
//                        }
//                    } else if (iMIUIVersion == 6 || iMIUIVersion == 7) {
//                        try {
//                            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
//                            intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.AppPermissionsEditorActivity");
//                            intent.putExtra("extra_pkgname", this.getPackageName());
//                            startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                        } catch (Exception e) {
//                            //
//                        }
//                    } else if (iMIUIVersion == 8 || iMIUIVersion == 9) {
//                        PermissionMIUIUtils.jumpToPermissionSettings(this, REQUESTOVERLAY_CODE);
//                    } else {
//                        APPermissionUtils.jumpToPermissionSettings(this, REQUESTOVERLAY_CODE);
//                    }
//                }
//            }
//        } else if (DeviceUtils.manufacturer.equalsIgnoreCase("huawei")) {
//            if (Build.VERSION.SDK_INT >= 23) {
//                APPermissionUtils.jumpToPermissionSettings(this, REQUESTOVERLAY_CODE);
//            } else {
//                try {
//                    Intent intent = new Intent();
//                    intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.addviewmonitor.AddViewMonitorActivity"));
//                    if (APCustomUtils.isEMUI() != 3.1) {
//                        intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.notificationmanager.ui.NotificationManagmentActivity"));
//                    }
//                    startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                } catch (SecurityException e) {
//                    Intent intent = new Intent();
//                    intent.setComponent(new ComponentName("com.huawei.systemmanager", "com.huawei.permissionmanager.ui.APMainActivity"));
//                    startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                } catch (ActivityNotFoundException e) {
//                    Intent intent = new Intent();
//                    intent.setComponent(new ComponentName("com.Android.settings", "com.android.settings.permission.TabItem"));
//                    startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                } catch (Exception e) {
//                    //
//                }
//            }
//        } else if (DeviceUtils.isViVO()) {
//            Intent intent = new Intent();
//            intent.putExtra("packagename", getPackageName());
//            intent.putExtra("title", getString(R.string.app_name));  // string:app_name "Aiming Master"
//            try {
//                intent.setComponent(ComponentName.unflattenFromString("com.vivo.permissionmanager/.activity.SoftPermissionDetailActivity"));
//                startActivityForResult(intent, REQUESTOVERLAY_CODE);
//            } catch (Exception e) {
//                try {
//                    intent.setComponent(ComponentName.unflattenFromString("com.iqoo.secure/.safeguard.SoftPermissionDetailActivity"));
//                    startActivityForResult(intent, REQUESTOVERLAY_CODE);
//                } catch (Exception ex) {
//                    APPermissionUtils.jumpToPermissionSettings(this, REQUESTOVERLAY_CODE);
//                }
//            }
//        } else if (DeviceUtils.isOppo()) {
//            try {
//                Intent intent = new Intent();
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                ComponentName comp = new ComponentName("com.coloros.safecenter", "com.coloros.safecenter.sysfloatwindow.FloatWindowListActivity");
//                intent.setComponent(comp);
//                startActivityForResult(intent, REQUESTOVERLAY_CODE);
//            } catch(Exception e){
//                //
//            }
//        } else {
//            APPermissionUtils.jumpToPermissionSettings(this, REQUESTOVERLAY_CODE);
//        }
        long delayMillis = 1000L;
        if (!APRomUtils.checkIsMiuiRom() && !APRomUtils.checkIsVivoRom()) {
            delayMillis = 700L;
        }
        handler.postDelayed(() -> {
            // 这里二选一，可以远端控制
            APOverlayAnimationActivity.start(APRequestOverlayActivity.this);
            //OverlayGuideActivity.start(APRequestOverlayActivity.this);
            overridePendingTransition(0, 0);
        }, delayMillis);
        check();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUESTOVERLAY_CODE) {
            if (APPermissionUtils.isEnableFloat(this)) {
                if (APPermissionRequestInstance.getInstance().callBack != null) {
                    APPermissionRequestInstance.getInstance().callBack.onOk();
                }
            } else {
                if (APPermissionRequestInstance.getInstance().callBack != null) {
                    APPermissionRequestInstance.getInstance().callBack.onFailed();
                }
            }
        }

        finish();
        overridePendingTransition(0, 0);
    }

    // 循环检测
    public void check() {
        if (!isFinishing() && !isDestroyed()) {
            if (APPermissionUtils.isEnableFloat(this)) {
                finishActivity(REQUESTOVERLAY_CODE);
                return;
            }

            new Handler().postDelayed(() -> check(), 300L);
        }
    }
}
