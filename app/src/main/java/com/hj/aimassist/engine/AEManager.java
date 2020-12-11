package com.hj.aimassist.engine;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.text.Html;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.env.VirtualRuntime;
import com.aimassist.pro.client.ipc.VActivityManager;
import com.aimassist.pro.remote.InstallOptions;
import com.aimassist.pro.remote.InstalledAppInfo;
import com.aimassist.pro.server.bit64.Bit64Utils;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.gy.aimassist.R;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.data.AADataBase;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AACustomUtils;
import com.hj.aimassist.utils.AAMLog;
import com.hj.aimassist.utils.AAReportUtils;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.util.concurrent.atomic.AtomicBoolean;

public class AEManager {
    private static final String TAG = "AEManager";
    private static volatile AEManager instance;
    public static AEManager getInstance() {
        if (instance == null) {
            synchronized (AEManager.class) {
                if (instance == null) {
                    instance = new AEManager();
                }
            }
        }
        return instance;
    }

    public void startGameInVbox(AAMainActivity activity) {
        if (installGameInVbox(activity)) {
            AADataBase.getInstance().tryFetchNRData();
            VActivityManager.get().launchApp(0, AAContant.EBALL_PKGNAME);
            Bundle bundle = new Bundle();
            bundle.putString("method", "initParam");
            VActivityManager.get().invokeVApp(AAContant.EBALL_PKGNAME, 0, bundle);
        }
    }

    private boolean installGameInVbox(AAMainActivity activity) {
        Context context = AAMainApp.getApp();
        InstalledAppInfo installedAppInfo = AAEngine.get().getInstalledAppInfo(AAContant.EBALL_PKGNAME, 0);
        if (null != installedAppInfo) {
            return true;
        }
        PackageInfo packageInfo = AACustomUtils.findAppInstalled(context, AAContant.EBALL_PKGNAME);
        ApplicationInfo ai = packageInfo.applicationInfo;
        String path = ai.publicSourceDir != null ? ai.publicSourceDir : ai.sourceDir;
        if (path == null) {
            AAMLog.e(TAG, "eball path is null!!");
            return false;
        }
        boolean isCanRun = Bit64Utils.isCanRunOnCurrentProcess(AAContant.EBALL_PKGNAME, path);
        if (!isCanRun) {
            CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
            builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
            if (VirtualRuntime.is64bit()) {
                builder.setMessage(Html.fromHtml(context.getString(R.string.error_aim64_eball32)));
            } else {
                builder.setMessage(Html.fromHtml(context.getString(R.string.error_aim32_eball64)));
            }
            builder.setCancelable(false);
            builder.addButton(context.getString(R.string.error_exit),
                    context.getResources().getColor(R.color.p_button_text_color),
                    context.getResources().getColor(R.color.p_button_bg_color),
                    CFAlertDialog.CFAlertActionStyle.POSITIVE,
                    CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                    (dialog, which) -> { // try_premium
                        if (!activity.isFinishing() && !activity.isDestroyed()) {
                            activity.finish();
                        }
                        System.exit(0);
                        AAReportUtils.getInstance().report(AAContant.vastart_bad_exit, null);
                    });
            builder.show();
            return false;
        }

        InstallOptions options = InstallOptions.makeOptions(true, false, InstallOptions.UpdateStrategy.COMPARE_VERSION);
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
            isInstall.set(AAEngine.get().installPackageSync(path, options).isSuccess);
            AAMLog.e(TAG, "condition.open");
            condition.open();
        }).start();
        condition.block(5000);
        AAMLog.e(TAG, "condition.block end");
        kProgressHUD.dismiss();
        return isInstall.get();
    }
}

