package com.hj.aimassist.utils;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.Html;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;

import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.hj.aimassist.AAAppState;
import com.gy.aimassist.BuildConfig;
import com.hj.aimassist.AAMainApp;
import com.gy.aimassist.R;
import com.hj.aimassist.AARemoteConfig;
import com.hj.aimassist.activity.AAMainActivity;
import com.hj.aimassist.ext.RpHelper;
import com.hj.aimassist.newpermission.AARomUtils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class AACustomUtils {
    private static final String TAG = "AACustomUtils";

    public static boolean isPay() {
        return AAMMKVUtils.getBoolean(AAContant.pay_status, false);
    }

    public static void setPay(boolean isPay) {
        if (BuildConfig.DEBUG) {
            AADlgCtrlUtils.showToast("setPay:" + isPay);
        }
        AAMMKVUtils.putBoolean(AAContant.pay_status, isPay);
    }

    public static boolean isEnableBankShot() {
        return AAMMKVUtils.getBoolean(AAContant.bank_shot, false);
    }

    public static boolean isEnableThreeLines() {
        return AAMMKVUtils.getBoolean(AAContant.three_lines, false);
    }

    public static boolean isEnableTrackLine() {
        return AAMMKVUtils.getBoolean(AAContant.lengthen_trackline, false);
    }

    public static void setGuideLineStyle(String style) {
        AAMMKVUtils.putString(AAContant.guideline_style, style);
    }

    public static void updateGuideLineStyleAndState(boolean isVip) {
        AAAppState appState = AAMainApp.getApp().getAppState();
        if (getGuideLineStyle().equalsIgnoreCase(AAContant.thick)) {
            if (isVip) {
                appState.setLineStyle(2);
            } else {
                setGuideLineStyle(AAContant.thin);
                appState.setLineStyle(0);
            }
        } else if (getGuideLineStyle().equalsIgnoreCase(AAContant.normal)) {
            if (isVip) {
                appState.setLineStyle(1);
            } else {
                setGuideLineStyle(AAContant.thin);
                appState.setLineStyle(0);
            }
        } else {
            appState.setLineStyle(0);
        }
    }

    public static String getGuideLineStyle() {
        return AAMMKVUtils.getString(AAContant.guideline_style, AAContant.thin);
    }

    public static int getWidthPixels(Context context) {
        int ret = -1;
        if ((Build.BRAND.equalsIgnoreCase("asus"))
                || (Build.BRAND.equalsIgnoreCase("huawei"))
                || (Build.BRAND.equalsIgnoreCase("honor"))) {
            Display display = ((WindowManager) AAMainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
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

        if (-1 == ret && (AARomUtils.checkIsVivoRom()) && (Build.MODEL.toLowerCase().contains("v1732a"))) {
            ret = context.getResources().getDisplayMetrics().widthPixels;
        }

        if (ret == -1) {
            try {
                Display display = ((WindowManager) AAMainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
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
            Display display = ((WindowManager) AAMainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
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
                Display display = ((WindowManager) AAMainApp.getApp().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay();
                DisplayMetrics displayMetrics = new DisplayMetrics();
                display.getRealMetrics(displayMetrics);
                return displayMetrics.heightPixels;
            } catch (Exception e) {
                return 0;
            }
        }

        return ret;
    }

    public static boolean checkBadAntiPkgEnv(AAMainActivity activity) {
        try {
            if (AARemoteConfig.getInstance().getBoolean(AAContant.antipkg_ischeck)) {
                List<String> strOrList = AARemoteConfig.getInstance().getAntiPkgOrList();
                for (String orPkg : strOrList) {
                    AAMLog.e(TAG, "orpkg:" + orPkg);
                    PackageInfo pkgInfo = findAppInstalled(AAMainApp.getApp(), orPkg);
                    if (pkgInfo != null) {
                        ApplicationInfo ai = pkgInfo.applicationInfo;
                        CharSequence label = ai.loadLabel(AAMainApp.getApp().getPackageManager());
                        String strLabel = TextUtils.isEmpty(label) ? pkgInfo.packageName : (String) label;
                        String strContent = String.format(AARemoteConfig.getInstance().getString(AAContant.antipkg_tipformat), strLabel);

                        CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
                        builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                        builder.setTitle("Warning");
                        builder.setMessage(Html.fromHtml(strContent));
                        builder.addButton(
                                "UnInstall it",
                                AAMainApp.getApp().getResources().getColor(R.color.p_button_text_color),
                                AAMainApp.getApp().getResources().getColor(R.color.p_button_bg_color),
                                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                (dialog, which) -> {
                                    dialog.dismiss();
                                    RpHelper.uninstallPackage(activity, orPkg);
                                });
                        builder.addButton(
                                "Exit AimAssist",
                                AAMainApp.getApp().getResources().getColor(R.color.p_button_text_color),
                                AAMainApp.getApp().getResources().getColor(R.color.light_gray),
                                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                (dialog, which) -> {
                                    dialog.dismiss();
                                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                                        activity.finish();
                                    }
                                    Bundle bundle = new Bundle();
                                    bundle.putString("ret", String.valueOf(2));
                                    AAReportUtils.getInstance().report(AAContant.bad_exit, bundle);
                                    System.exit(0);
                                });
                        builder.show();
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
            if (AARemoteConfig.getInstance().getBoolean(AAContant.antiva_ischeck)) {
                Object obj = AAReflect.on("android.app.ActivityManagerNative").call("getDefault").get();
                String name = obj.getClass().getCanonicalName();
                boolean isNormalEnv = !TextUtils.isEmpty(name) && name.contains("android.app.IActivityManager");
                return false == isNormalEnv;
            }
        } catch (AAReflectException e) {
            //
        }
        return false;
    }

    public static int getVerCode() {
        PackageManager pm = AAMainApp.getApp().getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(AAMainApp.getApp().getPackageName(), 0);
            return info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            AAMLog.e("", e.toString());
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
            cxt = AAMainApp.getApp();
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
            pif = AAMainApp.getApp().getPackageManager().getPackageInfo(pkgName, 0);
        } catch (Throwable t) {
            pif = null;
        }

        if (pif == null) {
            return null;
        }

        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        intent.setPackage(pif.packageName);
        List<ResolveInfo> queryIntentActivities = AAMainApp.getApp().getPackageManager().queryIntentActivities(intent, 0);
        if (queryIntentActivities == null || queryIntentActivities.size() == 0) {
            return null;
        }
        return queryIntentActivities.iterator().next();
    }

    public static int dip2px(Context context, float dpValue) {
        if(context == null) {
            context = AAMainApp.getApp();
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

    public static String getEBallVersionName(Context context) {
        PackageInfo packageInfo = findAppInstalled(context, AAContant.EBALL_PKGNAME);
        if (packageInfo != null) {
            return packageInfo.versionName.replace('.', '_'); //5_2_2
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
                    "https://play.google.com/store/apps/details?id=" + "com.gy.aimassist" + "\n\n");
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void tryForceCheckVip() {
        try {
            AAAppState appState = AAMainApp.getApp().getAppState();
            if (false == AAMMKVUtils.getBoolean(AAContant.pay_status, false)) {
                appState.mIsVip = false;
                return; // 本来就是false，没必要开启了
            }
            if (AARemoteConfig.getInstance().getBoolean(AAContant.premium_forcecheck)) {
                long lSaveBeforeNum = AAMMKVUtils.getLong(AAContant.save_forcecheck_beforenum, 1);
                // lBeforeNum未配置时默认为1
                long lBeforeNum = AARemoteConfig.getInstance().getLong(AAContant.premium_forcecheck_beforenum);
                Log.e("AIMRC", "fc：" + lBeforeNum + "-" + lSaveBeforeNum);
                if (lBeforeNum <= lSaveBeforeNum) {
                    Log.e("AIMRC", "ff");
                    AAMMKVUtils.putBoolean(AAContant.pay_status, false);
                    appState.mIsVip = false;
                    AAMMKVUtils.putLong(AAContant.save_forcecheck_beforenum, 0); // 开启force一次后重置MMKV
                }
            }
        } catch (Exception e) {
           //
        }
    }

    public static boolean rp_isBadMatchAndroidID(Context context) {
        boolean isExit = true;
        if (!AAMainApp.getApp().isMainApp()) {
            try {
                String strAndroidId = getAndroidId(context);
                String matchKey = String.format("%08x", strAndroidId.hashCode()).toLowerCase();
                String checkKey = AAMD5Utils.getMD5String(matchKey);
                String metaKey = getMetaData().getString("test1");
                AAMLog.e(TAG, "[child_tryCheckMatchAndroidID]checkKey:%s, metaKey:%s", checkKey, metaKey);
                if (TextUtils.equals(checkKey, metaKey)) {
                    isExit = false;
                    AAMLog.e(TAG, "[child_tryCheckMatchAndroidID] check ok");
                }
            } catch (Exception e) {
                AAMLog.e(TAG, e.toString());
            }
        } else {
            isExit = false;
        }
        return isExit;
    }

    public static String getAndroidId(Context context) {
        String ANDROID_ID = Settings.System.getString(context.getContentResolver(), Settings.System.ANDROID_ID);
        AAMLog.e(TAG, "ANDROID_ID:" + ANDROID_ID);
        return ANDROID_ID;
    }

    public static Bundle getMetaData() {
        try {
            ApplicationInfo applicationInfo = AAMainApp.getApp().getPackageManager().getApplicationInfo(AAMainApp.getApp().getPackageName(), PackageManager.GET_META_DATA);
            return applicationInfo.metaData;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    public static long convertBJTime(String strTime) { // "yyyy-MM-dd-HH:mm:ss" 北京时间
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss");
            dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            return  dateFormat.parse(strTime).getTime();
        } catch (ParseException e) {
            AAMLog.e(TAG, e.toString());
        }
        return 0;
    }

    public static String BJTimeConvert(long time) {
        Date date = new Date(time);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss", Locale.CHINA);
        String dateString = dateFormat.format(date);
        return dateString;
    }

    public static String encryptAndDencrypt(String value, char secret) {
        byte[] bt = value.getBytes(); // 将需要加密的内容转换为字节数组
        for (int i = 0; i < bt.length; i++) {
            bt[i] = (byte) (bt[i] ^ (int) secret); // 通过异或运算进行加密
        }
        String newresult = new String(bt, 0, bt.length); // 将加密后的字符串保存到 newresult 变量中
        return newresult;
    }

    public static void openApp(Activity activity, String pkgName) {
        try {
            AAMLog.e(TAG, "openApp:" + pkgName);
            ResolveInfo resoveInfo = AACustomUtils.getResoveInfo(pkgName);
            String name = resoveInfo.activityInfo.name;
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            intent.setComponent(new ComponentName(pkgName, name));
            activity.startActivity(intent);
        } catch (Exception e) {
            AAMLog.e(TAG, e.toString());
        }
    }

    public static boolean isSupportVAFullMode() {
        boolean isSupportVAFullMode = false;
        if (AAMainApp.getApp().isMainApp()) {
            isSupportVAFullMode = AARemoteConfig.getInstance().getBoolean(AAContant.vafullmode_isenable);
        } else {
            isSupportVAFullMode = AARemoteConfig.getInstance().getBoolean(AAContant.rp_vafullmode_isenable);
        }
        return isSupportVAFullMode;
    }
}



