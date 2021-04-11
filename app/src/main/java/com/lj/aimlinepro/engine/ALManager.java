package com.lj.aimlinepro.engine;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.text.Html;
import android.text.TextUtils;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.NativeLibraryHelperCompat;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstalledAppInfo;

import com.aimline.pro.server.pm.PackageSetting;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinepro.R;
import com.lj.aimlinepro.MainApp;
import com.lj.aimlinepro.data.DataBase;
import com.lj.aimlinepro.utils.Contants;
import com.lj.aimlinepro.utils.CustomUtils;
import com.lj.aimlinepro.utils.MLog;
import com.lj.aimlinepro.activity.MainActivity;
import com.kaopiz.kprogresshud.KProgressHUD;
import com.lj.aimlinepro.utils.ReportUtils;

import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.aimline.pro.server.pm.PackageSetting.FLAG_RUN_32BIT;
import static com.aimline.pro.server.pm.PackageSetting.FLAG_RUN_64BIT;
import static com.aimline.pro.server.pm.PackageSetting.FLAG_RUN_BOTH_32BIT_64BIT;

public class ALManager {
    private static final String TAG = "APManager";
    private static volatile ALManager instance;
    public static ALManager getInstance() {
        if (instance == null) {
            synchronized (ALManager.class) {
                if (instance == null) {
                    instance = new ALManager();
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
        int flag = getSupportAbi(Contants.EBALL_PKGNAME, path).flag;
        boolean isCanRun = isCanRunOnCurrentProcess(flag);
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
                        ReportUtils.getInstance().report(Contants.vastart_bad_exit, null);
                    });
            builder.show();
            return false;
        }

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

    public static class Result {
        public boolean support64bit = false;
        public boolean support32bit = false;
        public int flag;
    }

    public static boolean isCanRunOnCurrentProcess(int flag) {
        boolean isRuntime64 = VirtualRuntime.is64bit();
        switch (flag) {
            case FLAG_RUN_32BIT:
                return !isRuntime64;
            case FLAG_RUN_64BIT:
                return isRuntime64;
            case FLAG_RUN_BOTH_32BIT_64BIT:
                return true;
            default:
                return false;
        }
    }

    public static Result getSupportAbi(String packageName, String apkPath) {
        String appLibPath = null;
        try {
            appLibPath = PCore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0).nativeLibraryDir;
        } catch (PackageManager.NameNotFoundException e) {
            //
        }
        Result result = new Result();
        Set<String> abiList = NativeLibraryHelperCompat.getSupportAbiList(apkPath);
        if (abiList.isEmpty()) {
            result.support64bit = true;
            result.support32bit = true;
        } else {
            if (NativeLibraryHelperCompat.contain64bitAbi(abiList)) {
                result.support64bit = true;
            }
            if (NativeLibraryHelperCompat.contain32bitAbi(abiList)) {
                result.support32bit = true;
            }
        }
        if (!abiList.isEmpty()) {
            if (result.support32bit) {
                if (result.support64bit) {
                    result.flag = FLAG_RUN_BOTH_32BIT_64BIT;
                } else {
                    result.flag = FLAG_RUN_32BIT;
                }
            } else {
                result.flag = FLAG_RUN_64BIT;
            }
        } else {
            result.flag = FLAG_RUN_32BIT;
            if (!TextUtils.isEmpty(appLibPath)) {
                if (appLibPath.contains("arm64")) {
                    result.flag = FLAG_RUN_64BIT;
                }
            }
        }
        return result;
    }
}

