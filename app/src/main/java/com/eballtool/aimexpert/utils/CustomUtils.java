package com.eballtool.aimexpert.utils;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;

import com.eballtool.aimexpert.AppState;
import com.eballtool.aimexpert.BuildConfig;
import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.RemoteConfig;
import com.eballtool.aimexpert.newpermission.RomUtils;
import com.leon.channel.helper.ChannelReaderUtil;

import java.util.List;

public class CustomUtils {
    private static final String TAG = "CustomUtils";
    public static boolean isPay() {
        return MMKVUtils.getBoolean(Contant.pay_status, false);
    }

    public static void setPay(boolean isPay) {
        if (BuildConfig.DEBUG) {
            DlgCtrlUtils.showToast("setPay:" + isPay);
        }
        MMKVUtils.putBoolean(Contant.pay_status, isPay);
    }

    public static boolean isEnableBankShot() {
        return MMKVUtils.getBoolean(Contant.bank_shot, false);
    }

    public static boolean isEnableThreeLines() {
        return MMKVUtils.getBoolean(Contant.three_lines, false);
    }

    public static boolean isEnableTrackLine() {
        return MMKVUtils.getBoolean(Contant.lengthen_trackline, false);
    }

    public static void setGuideLineStyle(String style) {
        MMKVUtils.putString("guideline_style", style);
    }

    public static void updateGuideLineStyleAndState(boolean isVip) {
        AppState appState = MainApp.getApp().getAppState();
        if (getGuideLineStyle().equalsIgnoreCase(Contant.thick)) {
            if (isVip) {
                appState.setLineStyle(2);
            } else {
                setGuideLineStyle(Contant.thin);
                appState.setLineStyle(0);
            }
        } else if (getGuideLineStyle().equalsIgnoreCase(Contant.normal)) {
            if (isVip) {
                appState.setLineStyle(1);
            } else {
                setGuideLineStyle(Contant.thin);
                appState.setLineStyle(0);
            }
        } else {
            appState.setLineStyle(0);
        }
    }

    public static String getGuideLineStyle() {
        return MMKVUtils.getString("guideline_style", Contant.thin);
    }

    public static int getWidthPixels(Context context) {
        int ret = -1;
        if ((Build.BRAND.equalsIgnoreCase("asus"))
                || (Build.BRAND.equalsIgnoreCase("huawei"))
                || (Build.BRAND.equalsIgnoreCase("honor"))) {
            Display display = ((WindowManager) MainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
            try {
                if (Display.class.getDeclaredField("mDisplayInfo") != null) {
                    Display.class.getDeclaredField("mDisplayInfo").setAccessible(true);
                    Object displayInfo_obj = Display.class.getDeclaredField("mDisplayInfo").get(display);
                    ret = Class.forName("android.view.DisplayInfo").getDeclaredField("logicalWidth").getInt(displayInfo_obj);
                }
            } catch (Throwable e) {
                //
            }
        }

        if (-1 == ret && (RomUtils.checkIsVivoRom()) && (Build.MODEL.toLowerCase().contains("v1732a"))) {
            ret = context.getResources().getDisplayMetrics().widthPixels;
        }

        if (ret == -1) {
            try {
                Display display = ((WindowManager) MainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
                DisplayMetrics displayMetrics = new DisplayMetrics();
                display.getRealMetrics(displayMetrics);
                return displayMetrics.widthPixels;
            } catch (Exception e) {
                return 0;
            }
        }

        return ret;
    }

    public static int getHeightPixels(Context context) {
        int ret = -1;
        if ((Build.BRAND.equalsIgnoreCase("asus"))
                || (Build.BRAND.equalsIgnoreCase("huawei"))
                || (Build.BRAND.equalsIgnoreCase("honor"))) {
            Display display = ((WindowManager) MainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
            try {
                if (Display.class.getDeclaredField("mDisplayInfo") != null) {
                    Display.class.getDeclaredField("mDisplayInfo").setAccessible(true);
                    Object displayInfo_obj = Display.class.getDeclaredField("mDisplayInfo").get(display);
                    ret = Class.forName("android.view.DisplayInfo").getDeclaredField("logicalHeight").getInt(displayInfo_obj);
                }
            } catch (Throwable e) {
                //
            }
        }

        // 这里好像少了vivo的判断

        if (ret == -1) {
            try {
                Display display = ((WindowManager) MainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
                DisplayMetrics displayMetrics = new DisplayMetrics();
                display.getRealMetrics(displayMetrics);
                return displayMetrics.heightPixels;
            } catch (Exception e) {
                return 0;
            }
        }

        return ret;
    }

    public static boolean isBadAntiPkgEnv() {
        try {
            if (RemoteConfig.getInstance().getBoolean(Contant.antipkg_ischeck)) {
                List<String> strOrList = RemoteConfig.getInstance().getAntiPkgOrList();
                for (String orPkg : strOrList) {
                    MLog.e(TAG, "orpkg:" + orPkg);
                    PackageInfo pkgInfo = findAppInstalled(MainApp.getApp(), orPkg);
                    if (pkgInfo != null) {
                        ApplicationInfo ai = pkgInfo.applicationInfo;
                        CharSequence label = ai.loadLabel(MainApp.getApp().getPackageManager());
                        String strLabel = TextUtils.isEmpty(label) ? pkgInfo.packageName : (String) label;
                        String strToast = String.format(RemoteConfig.getInstance().getString(Contant.antipkg_tipformat), strLabel);
                        DlgCtrlUtils.showToast(strToast);
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            //
        }
        return false;
    }

    public static boolean isBadAntiVAEnv() {
        try {
            if (RemoteConfig.getInstance().getBoolean(Contant.antiva_ischeck)) {
                Object obj = Reflect.on("android.app.ActivityManagerNative").call("getDefault").get();
                String name = obj.getClass().getCanonicalName();
                boolean isNormalEnv = !TextUtils.isEmpty(name) && name.contains("android.app.IActivityManager");
                return false == isNormalEnv;
            }
        } catch (ReflectException e) {
            //
        }
        return false;
    }

    public static int getVerCode() {
        PackageManager pm = MainApp.getApp().getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(MainApp.getApp().getPackageName(), 0);
            return info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            MLog.e("", e.toString());
        }
        return -1;
    }

    public static int getRotation(Context context) {
        return ((WindowManager)context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRotation();
    }

    public static boolean isAppInstalled(Context context, String packageName) {
        return findAppInstalled(context, packageName) != null;
    }

    public static PackageInfo findAppInstalled(Context context, String packageName) {
        Context cxt = context;
        if (context == null) {
            cxt = MainApp.getApp();
        }
        if (TextUtils.isEmpty(packageName)) {
            return null;
        }
        PackageInfo pkgInfo;
        try {
            PackageManager pm = cxt.getPackageManager();
            pkgInfo = pm.getPackageInfo(packageName, 0);
        } catch (Throwable e) {
            return null;
        }
        return pkgInfo;
    }

    public static ResolveInfo getResoveInfo(String pkgName) {
        PackageInfo pif;
        try {
            pif = MainApp.getApp().getPackageManager().getPackageInfo(pkgName, 0);
        } catch (Throwable t) {
            pif = null;
        }

        if (pif == null) {
            return null;
        }

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setPackage(pif.packageName);
        List<ResolveInfo> queryIntentActivities = MainApp.getApp().getPackageManager().queryIntentActivities(intent, 0);
        if (queryIntentActivities == null || queryIntentActivities.size() == 0) {
            return null;
        }
        return queryIntentActivities.iterator().next();
    }

    public static int dip2px(Context context, float dpValue) {
        if(context == null) {
            context = MainApp.getApp();
        }
        return (int)(dpValue * context.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static StringBuilder append(String str) {
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        return sb;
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

    public static String getVersionName(Context context) {
        try {
            return context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return "";
    }

    public static void onShare(Context context) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_SUBJECT,
                    context.getResources().getString(R.string.app_name));
            intent.putExtra(Intent.EXTRA_TEXT, "\nLet me recommend you this application\n\n" +
                    "https://play.google.com/store/apps/details?id=" + context.getPackageName() + "\n\n");
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean isChannelValid() {
        try {
            if (BuildConfig.DEBUG || !RemoteConfig.getInstance().getBoolean(Contant.channel_ischeck)) {
                return true; // 有效
            }
            String channel = ChannelReaderUtil.getChannel(MainApp.getApp());
            if (!TextUtils.isEmpty(channel)) {
                if (channel.equals("office") || channel.equals("apkpure")) {
                    Bundle bundle = new Bundle();
                    bundle.putString("channel", channel);
                    ReportUtils.getInstance().report(Contant.channel_from, bundle);
                    return true;
                }
            }
        } catch (Exception e) {
            //
        }
        return false;
    }

    public static void tryForceCheckVip() {
        try {
            AppState appState = MainApp.getApp().getAppState();
            if (false == MMKVUtils.getBoolean(Contant.pay_status, false)) {
                appState.mIsVip = false;
                return; // 本来就是false，没必要开启了
            }
            if (RemoteConfig.getInstance().getBoolean(Contant.premium_forcecheck)) {
                long lSaveBeforeNum = MMKVUtils.getLong(Contant.save_forcecheck_beforenum, 1);
                // lBeforeNum未配置时默认为1
                long lBeforeNum = RemoteConfig.getInstance().getLong(Contant.premium_forcecheck_beforenum);
                Log.e("AIMRC", "fc：" + lBeforeNum + "-" + lSaveBeforeNum);
                if (lBeforeNum <= lSaveBeforeNum) {
                    Log.e("AIMRC", "ff");
                    MMKVUtils.putBoolean(Contant.pay_status, false);
                    appState.mIsVip = false;
                    MMKVUtils.putLong(Contant.save_forcecheck_beforenum, 0); // 开启force一次后重置MMKV
                }
            }
        } catch (Exception e) {
           //
        }
    }
}
