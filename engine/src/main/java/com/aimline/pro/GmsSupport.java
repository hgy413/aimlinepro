package com.aimline.pro;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.stub.ChooseTypeAndAccountActivity;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;

import java.util.HashSet;
import java.util.Set;

/**
 *
 */
public class GmsSupport {
    public class GmsState { // 4.0.2
        public static final int DISABLE_GMS = 0x0;
        public static final int ENABLE_GMS_ALLUSER = 0x01;
        public static final int ENABLE_GMS_CURUSER = 0x02;
    }

    private static final String TAG = "GmsSupport";
    public static final HashSet<String> GOOGLE_APP = new HashSet<>();
    public static final HashSet<String> GOOGLE_SERVICE = new HashSet<>();
    private static final HashSet<String> GOOGLE_GMS = new HashSet<>(); // todo ludashi
    public static final String GMS_PKG = "com.google.android.gms";
    public static final String GSF_PKG = "com.google.android.gsf";
    public static final String VENDING_PKG = "com.android.vending";
    public static final String ACCOUNT_TYPE = "com.google";
    static {
        GOOGLE_APP.add(VENDING_PKG);
        GOOGLE_APP.add("com.google.android.play.games");
        GOOGLE_APP.add("com.google.android.wearable.app");
        GOOGLE_APP.add("com.google.android.wearable.app.cn");

        // GMS must install at first
       GOOGLE_SERVICE.add("com.google.android.gms");
       GOOGLE_SERVICE.add("com.google.android.gsf");
       GOOGLE_SERVICE.add("com.google.android.gsf.login");
       GOOGLE_SERVICE.add("com.google.android.backuptransport");
       GOOGLE_SERVICE.add("com.google.android.backup");
       GOOGLE_SERVICE.add("com.google.android.configupdater");
       GOOGLE_SERVICE.add("com.google.android.syncadapters.contacts");
       GOOGLE_SERVICE.add("com.google.android.feedback");
       GOOGLE_SERVICE.add("com.google.android.onetimeinitializer");
       GOOGLE_SERVICE.add("com.google.android.partnersetup");
       GOOGLE_SERVICE.add("com.google.android.setupwizard");
       GOOGLE_SERVICE.add("com.google.android.syncadapters.calendar");

       GOOGLE_GMS.add("com.google.android.gms"); // todo ludashi add
       GOOGLE_GMS.add("com.google.android.gsf");
    }

    public static boolean isGoogleFrameworkInstalled() {
        return PCore.get().isAppInstalled(GMS_PKG);
    }

    public static boolean isGoogleService(String packageName) {
        return GOOGLE_SERVICE.contains(packageName);
    }

    public static boolean isGoogleAppOrService(String str) {
        return GOOGLE_APP.contains(str) || GOOGLE_SERVICE.contains(str);
    }

    public static boolean isOutsideGoogleFrameworkExist() {
        return PCore.get().isOutsideInstalled(GMS_PKG);
    }

    private static void installPackages(Set<String> list, int userId) {
        PCore core = PCore.get();
        for (String packageName : list) {
            if (core.isAppInstalledAsUser(userId, packageName)) {
                continue;
            }
            ApplicationInfo info;
            try {
                info = PCore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
            } catch (PackageManager.NameNotFoundException e) {
                // Ignore
                continue;
            }
            if (userId == 0) {
                InstallResult result = core.installPackageSync(info.sourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK); // lds
                if (result.isSuccess) {
                    VLog.w(TAG, "install gms pkg success:" + info.packageName);
                } else {
                    VLog.w(TAG, "install gms pkg fail:" + info.packageName + ",error : " + result.error);
                }
            } else {
                core.installPackageAsUser(userId, packageName);
            }
        }
    }

    public static void installGApps(int userId) {
        installPackages(GOOGLE_SERVICE, userId);
        installPackages(GOOGLE_APP, userId);
    }

    public static void remove(String packageName) {
        GOOGLE_SERVICE.remove(packageName);
        GOOGLE_APP.remove(packageName);
    }

    public static boolean isInstalledGoogleService() {
        return PCore.get().isAppInstalled(GMS_PKG);
    }

    // lds
    public static void installGms(int userId) {
       installPackages(GmsSupport.GOOGLE_GMS, userId);
    }

    public static void signIn(Context context) {
        String gplayPkgName = "com.google.android.play.games";
        if (!PCore.get().isOutsideInstalled(gplayPkgName)) {
            launchAppMarketAction(context, gplayPkgName, "", "");
            return;
        }

        if (context == null) {
            return;
        }
        Intent intent = new Intent(context, ChooseTypeAndAccountActivity.class);
        if (!(context instanceof Activity)) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        }
        intent.putExtra(ChooseTypeAndAccountActivity.KEY_USER_ID, 0);
        intent.putExtra(ChooseTypeAndAccountActivity.EXTRA_ADD_ACCOUNT_AUTH_TOKEN_TYPE_STRING,
                "androidmarket");
        String accountTypes[] = new String[]{ACCOUNT_TYPE};
        intent.putExtra(ChooseTypeAndAccountActivity.EXTRA_ALLOWABLE_ACCOUNT_TYPES_STRING_ARRAY,
                accountTypes);
        context.startActivity(intent);
    }

    public static boolean isGmsApp(String pkgName) { // 4.0.2
        return pkgName == null ? false : GmsSupport.GOOGLE_GMS.contains(pkgName);
    }

    public static HashSet<String> getGApps() { // 4.0.2
        HashSet<String> hashSet = new HashSet();
        hashSet.addAll(GmsSupport.GOOGLE_SERVICE);
        hashSet.addAll(GmsSupport.GOOGLE_APP);
        return hashSet;
    }

    public static void launchAppMarketAction(Context context, String packageName,
                                             String marketPkg, String searchGameName) {
        if (packageName.isEmpty()) {
            return;
        }

        // 游戏名对应多包名为跳转应用商店搜索
        Uri uri = null;
        if (searchGameName.isEmpty()) {
            uri = Uri.parse("market://details?id=" + packageName);
        } else {
            uri = Uri.parse("market://search?q=" + searchGameName);
        }
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        try {
            //默认使用GP打开
            intent.setPackage("com.android.vending");
            context.startActivity(intent);
        } catch (Exception e) {
            try {
                //无GP时，让用户选择指定app市场打开
                intent.setPackage(marketPkg);
                context.startActivity(intent);
            } catch (Exception ex) {
                //无App市场，使用网页打开gp
                Uri browerUri = null;
                if (searchGameName.isEmpty()) {
                    browerUri =
                            Uri.parse(
                                    "https://play.google.com/store/apps/details?id=" + packageName);
                } else {
                    browerUri = Uri.parse(
                            "https://play.google.com/store/search?q=" + searchGameName + "&c=apps");
                }

                Intent browerIntent = new Intent(Intent.ACTION_VIEW, browerUri);
                browerIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                try {
                    context.startActivity(browerIntent);
                } catch (Exception ex2) {
                    //
                }
            }
        }
    }
}