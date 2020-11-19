package com.aimexpert.engine;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.stub.ChooseTypeAndAccountActivity;
import com.aimexpert.engine.helper.utils.VLog;
import com.aimexpert.engine.remote.InstallOptions;
import com.aimexpert.engine.remote.InstallResult;

import java.util.HashSet;
import java.util.Set;

public class GmsSupport {
    private static final String TAG = GmsSupport.class.getSimpleName();
    public static final HashSet<String> GOOGLE_APP = new HashSet<>();
    public static final HashSet<String> GOOGLE_SERVICE = new HashSet<>();

    public static final String ACCOUNT_TYPE = "com.google";
    public static final String GMS_PKG = "com.google.android.gms";
    public static final String GSF_PKG = "com.google.android.gsf";
    public static final String VENDING_PKG = "com.android.vending";

    static {
        GOOGLE_APP.add(VENDING_PKG);
        GOOGLE_APP.add("com.google.android.play.games");
        // GOOGLE_APP.add("com.tencent.mm");
        // GOOGLE_APP.add("com.google.android.wearable.app");
        // GOOGLE_APP.add("com.google.android.wearable.app.cn");

        // GMS must install at first
        GOOGLE_SERVICE.add(GMS_PKG);
        GOOGLE_SERVICE.add(GSF_PKG);
        GOOGLE_SERVICE.add("com.google.android.gsf.login");
        // GOOGLE_SERVICE.add("com.google.android.backuptransport");
        // GOOGLE_SERVICE.add("com.google.android.backup");
        // GOOGLE_SERVICE.add("com.google.android.configupdater");
        // GOOGLE_SERVICE.add("com.google.android.syncadapters.contacts");
        // GOOGLE_SERVICE.add("com.google.android.feedback");
        // GOOGLE_SERVICE.add("com.google.android.onetimeinitializer");
        // GOOGLE_SERVICE.add("com.google.android.partnersetup");
        // GOOGLE_SERVICE.add("com.google.android.setupwizard");
        // GOOGLE_SERVICE.add("com.google.android.syncadapters.calendar");
    }

    public static boolean isGoogleFrameworkInstalled() {
        return ACore.get().isAppInstalled(GMS_PKG);
    }

    public static boolean isGoogleService(String packageName) {
        return GOOGLE_SERVICE.contains(packageName);
    }

    public static boolean isGoogleAppOrService(String str) {
        return GOOGLE_APP.contains(str) || GOOGLE_SERVICE.contains(str);
    }

    public static boolean isOutsideGoogleFrameworkExist() {
        return ACore.get().isOutsideInstalled(GMS_PKG);
    }

    private static void installPackages(Set<String> list, int userId) {
        ACore core = ACore.get();
        for (String packageName : list) {
            ApplicationInfo info;
            try {
                info = ACore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
            } catch (PackageManager.NameNotFoundException e) {
                // Ignore
                continue;
            }
            if (userId == 0) {
                InstallOptions options = InstallOptions.makeOptions(true, true,
                        InstallOptions.UpdateStrategy.COMPARE_VERSION);
                InstallResult result = core.installPackageSync(info.sourceDir, options);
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

    public static void installOthers(int userId) {
        HashSet<String> set = new HashSet<>();
        set.add("com.google.android.backuptransport");
        set.add("com.google.android.backup");
        set.add("com.google.android.configupdater");
        set.add("com.google.android.syncadapters.contacts");
        set.add("com.google.android.feedback");
        set.add("com.google.android.onetimeinitializer");
        set.add("com.google.android.partnersetup");
        set.add("com.google.android.setupwizard");
        set.add("com.google.android.syncadapters.calendar");
        installPackages(set, userId);
    }

    public static void remove(String packageName) {
        GOOGLE_SERVICE.remove(packageName);
        GOOGLE_APP.remove(packageName);
    }

    public static void signIn(Context context) {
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


}