package com.lj.test;

import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.os.ConditionVariable;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstalledAppInfo;
import com.kaopiz.kprogresshud.KProgressHUD;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;
import com.lj.aimlinelz.utils.MLog;

import java.util.concurrent.atomic.AtomicBoolean;

public class VBoxManager {

    private static final String TAG = "VbestManager";
    private static volatile VBoxManager instance;

    public static VBoxManager getInstance() {
        if (instance == null) {
            synchronized (VBoxManager.class) {
                if (instance == null) {
                    instance = new VBoxManager();
                }
            }
        }
        return instance;
    }

    public void startGameInVbest(TestActivity activity) {
        if (installGameInVbest(activity)) {
            VActivityManager.get().launchApp(0, Contants.EBALL_PKGNAME);
        }
    }

    private boolean installGameInVbest(TestActivity activity) {
        Context context = MyApp.getApp();
        InstalledAppInfo installedAppInfo = PCore.get().getInstalledAppInfo(Contants.EBALL_PKGNAME, 0);
        if (null != installedAppInfo) {
            return true;
        }
        PackageInfo packageInfo = CustomUtils.findAppInstalled(context, Contants.EBALL_PKGNAME);
        ApplicationInfo ai = packageInfo.applicationInfo;
        String path = ai.publicSourceDir != null ? ai.publicSourceDir : ai.sourceDir;
        if (path == null) {
            MLog.e(TAG, "free fire path is null!!");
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
            isInstall.set(PCore.get().installPackageSync(path, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.COMPARE_VERSION).isSuccess); // todo ludashi modify
            MLog.e(TAG, "condition.open");
            condition.open();
        }).start();
        condition.block(5000);
        MLog.e(TAG, "condition.block end");
        kProgressHUD.dismiss();
        return isInstall.get();
    }
}
