package com.lj.aimlinepro.engine;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.text.Html;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstalledAppInfo;

import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.data.APDataBase;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APCustomUtils;
import com.lj.aimlinepro.utils.APMLog;
import com.lj.aimlinepro.utils.APReportUtils;
import com.lj.aimlinepro.activity.APMainActivity;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.concurrent.atomic.AtomicBoolean;

public class APManager {
    private static final String TAG = "APManager";
    private static volatile APManager instance;
    public static APManager getInstance() {
        if (instance == null) {
            synchronized (APManager.class) {
                if (instance == null) {
                    instance = new APManager();
                }
            }
        }
        return instance;
    }

    public void startGameInVbox(APMainActivity activity) {
        if (installGameInVbox(activity)) {
            APDataBase.getInstance().tryFetchNRData();
            VActivityManager.get().launchApp(0, APContant.EBALL_PKGNAME);
            Bundle bundle = new Bundle();
            bundle.putString("method", "initParam");
            VActivityManager.get().invokeVApp(APContant.EBALL_PKGNAME, 0, bundle);
        }
    }

    private boolean installGameInVbox(APMainActivity activity) {
        Context context = APMainApp.getApp();
        InstalledAppInfo installedAppInfo = PCore.get().getInstalledAppInfo(APContant.EBALL_PKGNAME, 0);
        if (null != installedAppInfo) {
            return true;
        }
        PackageInfo packageInfo = APCustomUtils.findAppInstalled(context, APContant.EBALL_PKGNAME);
        ApplicationInfo ai = packageInfo.applicationInfo;
        String path = ai.publicSourceDir != null ? ai.publicSourceDir : ai.sourceDir;
        if (path == null) {
            APMLog.e(TAG, "eball path is null!!");
            return false;
        }
//        boolean isCanRun = Bit64Utils.isCanRunOnCurrentProcess(APContant.EBALL_PKGNAME, path);
//        if (!isCanRun) {
//            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
//            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
//            if (VirtualRuntime.is64bit()) {
//                builder.setMessage(Html.fromHtml(context.getString(R.string.error_aim64_eball32)));
//            } else {
//                builder.setMessage(Html.fromHtml(context.getString(R.string.error_aim32_eball64)));
//            }
//            builder.setCancelable(false);
//            builder.addButton(context.getString(R.string.error_exit),
//                    context.getResources().getColor(R.color.p_button_text_color),
//                    context.getResources().getColor(R.color.p_button_bg_color),
//                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
//                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
//                    (dialog, which) -> { // try_premium
//                        if (!activity.isFinishing() && !activity.isDestroyed()) {
//                            activity.finish();
//                        }
//                        System.exit(0);
//                        APReportUtils.getInstance().report(APContant.vastart_bad_exit, null);
//                    });
//            builder.show();
//            return false;
//        }

        KProgressHUD kProgressHUD = new KProgressHUD(activity);
        kProgressHUD.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
                .setDetailsLabel(context.getString(R.string.waiting_va_environment))
                .setLabel(context.getString(R.string.wait))
                .setCancellable(true)
                .setDimAmount(0.5f)
                .setAnimationSpeed(2);
        if (!kProgressHUD.isShowing()) {
            kProgressHUD.show();
        }

        AtomicBoolean isInstall = new AtomicBoolean(false);
        ConditionVariable condition = new ConditionVariable();
        new Thread(() -> {
            isInstall.set(PCore.get().installPackageSync(path, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.COMPARE_VERSION).isSuccess);
            APMLog.e(TAG, "condition.open");
            condition.open();
        }).start();
        condition.block(5000);
        APMLog.e(TAG, "condition.block end");
        kProgressHUD.dismiss();
        return isInstall.get();
    }
}

