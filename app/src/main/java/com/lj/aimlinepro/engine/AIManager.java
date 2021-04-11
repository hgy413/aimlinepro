package com.lj.aimlinepro.engine;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.ConditionVariable;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstalledAppInfo;

import com.lj.aimlinepro.R;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.data.DataBase;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.MLog;
import com.lj.aimlinepro.activity.MainActivity;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.concurrent.atomic.AtomicBoolean;

public class AIManager {
    private static final String TAG = "APManager";
    private static volatile AIManager instance;
    public static AIManager getInstance() {
        if (instance == null) {
            synchronized (AIManager.class) {
                if (instance == null) {
                    instance = new AIManager();
                }
            }
        }
        return instance;
    }

    public void startGameInVbox(MainActivity activity) {
        if (installGameInVbox(activity)) {
            DataBase.getInstance().tryFetchNRData();
            VActivityManager.get().launchApp(0, Contants.EBALL_PKGNAME);
            Bundle bundle = new Bundle();
            bundle.putString("method", "initParam");
            VActivityManager.get().invokeVApp(Contants.EBALL_PKGNAME, 0, bundle);
        }
    }

    private boolean installGameInVbox(MainActivity activity) {
        Context context = MainApp.getApp();
        InstalledAppInfo installedAppInfo = PCore.get().getInstalledAppInfo(Contants.EBALL_PKGNAME, 0);
        if (null != installedAppInfo) {
            return true;
        }
        PackageInfo packageInfo = CustomUtils.findAppInstalled(context, Contants.EBALL_PKGNAME);
        ApplicationInfo ai = packageInfo.applicationInfo;
        String path = ai.publicSourceDir != null ? ai.publicSourceDir : ai.sourceDir;
        if (path == null) {
            MLog.e(TAG, "eball path is null!!");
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
            MLog.e(TAG, "condition.open");
            condition.open();
        }).start();
        condition.block(5000);
        MLog.e(TAG, "condition.block end");
        kProgressHUD.dismiss();
        return isInstall.get();
    }
}

