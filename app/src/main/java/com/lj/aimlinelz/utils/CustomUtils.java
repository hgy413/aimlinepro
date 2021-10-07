package com.lj.aimlinelz.utils;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Process;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.Html;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.Display;
import android.view.WindowManager;

import com.aimline.pro.client.stub.HiddenForeNotification;
import com.crowdfire.cfalertdialog.CFAlertDialog;
import com.lj.aimlinelz.AppState;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.ext.RpHelper;
import com.lj.aimlinelz.BuildConfig;
import com.lj.aimlinelz.R;
import com.lj.aimlinelz.activity.ALMainActivity;
import com.lj.aimlinelz.newpermission.RomUtils;
import com.lj.aimlinelz.process.service.GameService;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

public class CustomUtils {
    private static final String TAG = "APCustomUtils";

    public static boolean isPay() {
        return MMKVUtils.getBoolean(Contants.pay_status, false);
    }

    public static void setPay(boolean isPay) {
        if (BuildConfig.DEBUG) {
            DlgCtrlUtils.showToast("setPay:" + isPay);
        }
        MMKVUtils.putBoolean(Contants.pay_status, isPay);
    }

    public static boolean isEnableBankShot() {
        return MMKVUtils.getBoolean(Contants.bank_shot, false);
    }

    public static boolean isEnableThreeLines() {
        return MMKVUtils.getBoolean(Contants.three_lines, false);
    }

    public static boolean isEnableTrackLine() {
        return MMKVUtils.getBoolean(Contants.lengthen_trackline, false);
    }

    public static void setGuideLineStyle(String style) {
        MMKVUtils.putString(Contants.guideline_style, style);
    }

    public static void updateGuideLineStyleAndState(boolean isVip) {
        AppState appState = MainApp.getApp().getAppState();
        if (getGuideLineStyle().equalsIgnoreCase(Contants.thick)) {
            if (isVip) {
                appState.setLineStyle(2);
            } else {
                setGuideLineStyle(Contants.thin);
                appState.setLineStyle(0);
            }
        } else if (getGuideLineStyle().equalsIgnoreCase(Contants.normal)) {
            if (isVip) {
                appState.setLineStyle(1);
            } else {
                setGuideLineStyle(Contants.thin);
                appState.setLineStyle(0);
            }
        } else {
            appState.setLineStyle(0);
        }
    }

    public static String getGuideLineStyle() {
        return MMKVUtils.getString(Contants.guideline_style, Contants.thin);
    }

    public static int mWidthPixels = -1;
    public static int mHeightPixels = -1;

    public static int getWidthPixels(Context context) {
        if (mWidthPixels == -1) {
            mWidthPixels = CustomUtils.getWidthPixelsInner(context);
        }
        if (mHeightPixels == -1) {
            mHeightPixels = CustomUtils.getHeightPixelsInner(context);
        }
        return Math.max(mWidthPixels, mHeightPixels);
    }

    public static int getHeightPixels(Context context) {
        if (mWidthPixels == -1) {
            mWidthPixels = CustomUtils.getWidthPixelsInner(context);
        }
        if (mHeightPixels == -1) {
            mHeightPixels = CustomUtils.getHeightPixelsInner(context);
        }
        return Math.min(mWidthPixels, mHeightPixels);
    }

    private static int getWidthPixelsInner(Context context) {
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

    private static int getHeightPixelsInner(Context context) {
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

    public static void checkBadAntiCountryEnv(Activity activity) {
        boolean isMatch = false;
        try {
            String curCountry1 = Locale.getDefault().getCountry().toLowerCase();
            String curCountry2 = "";
            TelephonyManager teleMgr = (TelephonyManager) MainApp.getApp().getSystemService(Context.TELEPHONY_SERVICE);
            if (teleMgr != null) {
                curCountry2 = teleMgr.getSimCountryIso();
                if (!TextUtils.isEmpty(curCountry2)) {
                    curCountry2 = curCountry2.toLowerCase();
                }
            }
            List<String> strCountryList = RemoteConfig.getInstance().getAntiCountryList();
            for (String country : strCountryList) {
                if (!TextUtils.isEmpty(country) && country.length() >= 2) {
                    country = country.toLowerCase();
                    if (!TextUtils.isEmpty(curCountry1) && curCountry1.contains(country)) {
                        isMatch = true;
                        break;
                    }
                    if (!TextUtils.isEmpty(curCountry2) && curCountry2.contains(country)) {
                        isMatch = true;
                        break;
                    }
                }
            }

        } catch (Throwable e) {
            //
        }
        if (isMatch) {
            DlgCtrlUtils.showToast(MainApp.getApp().getString(R.string.order_tip));
            MainApp.getApp().postDelayed(() -> {
                if (null != activity && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(4));
                ReportUtils.getInstance().report(Contants.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    public static void deleteBadEnv() {
        if (BuildConfig.DEBUG) {
            try {
                File Dir = Environment.getExternalStorageDirectory();
                File file1 = new File(Dir.getAbsolutePath(), ".nodelete.pak");
                File file2 = new File(Dir.getAbsolutePath(), "/Android/.important.dat");
                File file3 = new File(MainApp.getApp().getFilesDir(), ".lock.pak");
                file1.delete();
                file2.delete();
                file3.delete();
            } catch (Exception e) {
                //
            }
        }
    }

    public static void checkBadAntiOrderEnv(Activity activity, String currentOrder) {
        boolean isMatch = false;
        try {
            //deleteBadEnv();
            File Dir = Environment.getExternalStorageDirectory();
            File file1 = new File(Dir.getAbsolutePath(), ".nodelete.pak");
            File file2 = new File(Dir.getAbsolutePath(), "/Android/.important.dat");
            File file3 = new File(MainApp.getApp().getFilesDir(), ".lock.pak");
            if (file1.exists() || file2.exists() || file3.exists()) {
                MLog.e(TAG, "checkBadAntiOrderEnv file find");
                isMatch = true;
            } else {
                if (TextUtils.isEmpty(currentOrder)) {
                    return;
                }
                currentOrder = currentOrder.toLowerCase();
                List<String> strOrderList = RemoteConfig.getInstance().getAntiOrderList();
                for (String order : strOrderList) {
                    if (!TextUtils.isEmpty(order) && order.length() > 4 && currentOrder.contains(order.toLowerCase())) {
                        MLog.e(TAG, "checkBadAntiOrderEnv order match");
                        isMatch = true;
                        break;
                    }
                }
            }

            if (!isMatch) { // lucky patch
                try {
                    if (!currentOrder.startsWith("gpa.")
                            || currentOrder.charAt(8) != '-'
                            || currentOrder.charAt(13) != '-'
                            || currentOrder.charAt(18) != '-') {
                        MLog.e(TAG, "checkBadAntiOrderEnv order match lucky patch");
                        isMatch = true;
                    }
                } catch (Throwable e) {
                    MLog.e(TAG, "checkBadAntiOrderEnv order match lucky patch");
                    isMatch = true;
                }
            }

            if (isMatch) {
                try { // 防止部分文件被清掉
                    file1.createNewFile();
                    file2.createNewFile();
                    file3.createNewFile();
                } catch (Throwable e) {
                    //
                }
            }
        } catch (Throwable e) {
            //
        }

        if (isMatch) {
            DlgCtrlUtils.showToast(MainApp.getApp().getString(R.string.order_tip));
            MainApp.getApp().postDelayed(() -> {
                if (null != activity && !activity.isFinishing() && !activity.isDestroyed()) {
                    activity.finish();
                }
                Bundle bundle = new Bundle();
                bundle.putString("ret", String.valueOf(4));
                ReportUtils.getInstance().report(Contants.bad_exit, bundle);
                System.exit(0);
            }, 3000);
        }
    }

    public static boolean checkBadAntiPkgEnv(ALMainActivity activity) {
        try {
            if (RemoteConfig.getInstance().getBoolean(Contants.antipkg_ischeck)) {
                List<String> strOrList = RemoteConfig.getInstance().getAntiPkgOrList();
                for (String orPkg : strOrList) {
                    MLog.e(TAG, "orpkg:" + orPkg);
                    PackageInfo pkgInfo = findAppInstalled(MainApp.getApp(), orPkg);
                    if (pkgInfo != null) {
                        ApplicationInfo ai = pkgInfo.applicationInfo;
                        CharSequence label = ai.loadLabel(MainApp.getApp().getPackageManager());
                        String strLabel = TextUtils.isEmpty(label) ? pkgInfo.packageName : (String) label;
                        String strContent = String.format(RemoteConfig.getInstance().getString(Contants.antipkg_tipformat), strLabel);

                        CFAlertDialog.Builder builder = new CFAlertDialog.Builder(activity);
                        builder.setDialogStyle(CFAlertDialog.CFAlertStyle.ALERT);
                        builder.setCancelable(false);
                        builder.setTitle("Warning");
                        builder.setMessage(Html.fromHtml(strContent));
                        builder.addButton(
                                "UnInstall it",
                                MainApp.getApp().getResources().getColor(R.color.p_button_text_color),
                                MainApp.getApp().getResources().getColor(R.color.p_button_bg_color),
                                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                (dialog, which) -> {
                                    dialog.dismiss();
                                    RpHelper.uninstallPackage(activity, orPkg);
                                });
                        builder.addButton(
                                "Exit aimlinely",
                                MainApp.getApp().getResources().getColor(R.color.p_button_text_color),
                                MainApp.getApp().getResources().getColor(R.color.light_gray),
                                CFAlertDialog.CFAlertActionStyle.POSITIVE,
                                CFAlertDialog.CFAlertActionAlignment.JUSTIFIED,
                                (dialog, which) -> {
                                    dialog.dismiss();
                                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                                        activity.finish();
                                    }
                                    Bundle bundle = new Bundle();
                                    bundle.putString("ret", String.valueOf(2));
                                    ReportUtils.getInstance().report(Contants.bad_exit, bundle);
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
            if (RemoteConfig.getInstance().getBoolean(Contants.antiva_ischeck)) {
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

    public static int getVerCode(String pkgName) {
        PackageManager pm = MainApp.getApp().getPackageManager();
        try {
            PackageInfo info = pm.getPackageInfo(pkgName, 0);
            return info.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            MLog.e("", e.toString());
        }
        return -1;
    }

    public static int getRotation(Context context) {
        return ((WindowManager) context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRotation();
    }

    public static enum RpPkgState {RpPkg_NoInstall, RpPkg_NeedUpdate, RpPkg_Ok};
    public static RpPkgState RpPkgStateCheck(Context context, String rpPkgName) {
        if (!isAppInstalled(context, rpPkgName)) {
            return RpPkgState.RpPkg_NoInstall;
        }

        int rpVerCode = getVerCode(rpPkgName);
        int mainVerCode = getVerCode();
        MLog.e(TAG, "[RpPkgStateCheck] rpVerCode:" + rpVerCode + "mainVerCode:" + mainVerCode);
        if (rpVerCode < mainVerCode) {
            return RpPkgState.RpPkg_NeedUpdate;
        }
        return  RpPkgState.RpPkg_Ok;
    }

    public static String getAppName(Context context, String packageName) {
        try {
            PackageInfo pkgInfo = findAppInstalled(context, packageName);
            if (pkgInfo != null) {
                CharSequence label = pkgInfo.applicationInfo.loadLabel(context.getPackageManager());
                if (label != null) {
                    return label.toString();
                }
            }
        } catch (Exception e) {
            //
        }
        return null;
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
        if (context == null) {
            context = MainApp.getApp();
        }
        return (int) (dpValue * context.getResources().getDisplayMetrics().density + 0.5f);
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
        PackageInfo packageInfo = findAppInstalled(context, Contants.EBALL_PKGNAME);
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
                    "https://play.google.com/store/apps/details?id=" + "com.lj.aimlinepro" + "\n\n");
            context.startActivity(Intent.createChooser(intent, context.getString(R.string.share)));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void tryForceCheckVip() {
        try {
            AppState appState = MainApp.getApp().getAppState();
            MMKVUtils.putBoolean(Contants.pay_status, false);
            appState.mIsVip = false;
        } catch (Exception e) {
           //
        }
    }

    public static boolean rp_isBadMatchAndroidID(Context context) {
        boolean isExit = true;
        if (!MainApp.getApp().isMainApp()) {
            try {
                String strAndroidId = getAndroidId(context);
                String matchKey = String.format("%08x", strAndroidId.hashCode()).toLowerCase();
                String checkKey = MD5Utils.getMD5String(matchKey);
                String metaKey = getMetaData().getString("test1");
                MLog.e(TAG, "[child_tryCheckMatchAndroidID]checkKey:%s, metaKey:%s", checkKey, metaKey);
                if (TextUtils.equals(checkKey, metaKey)) {
                    isExit = false;
                    MLog.e(TAG, "[child_tryCheckMatchAndroidID] check ok");
                }
            } catch (Exception e) {
                MLog.e(TAG, e.toString());
            }
        } else {
            isExit = false;
        }
        return isExit;
    }

    public static String getAndroidId(Context context) {
        String ANDROID_ID = Settings.System.getString(context.getContentResolver(), Settings.System.ANDROID_ID);
        MLog.e(TAG, "ANDROID_ID:" + ANDROID_ID);
        return ANDROID_ID;
    }

    public static Bundle getMetaData(String pkgName) {
        try {
            ApplicationInfo applicationInfo = MainApp.getApp().getPackageManager().getApplicationInfo(pkgName, PackageManager.GET_META_DATA);
            return applicationInfo.metaData;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    public static Bundle getMetaData() {
        try {
            ApplicationInfo applicationInfo = MainApp.getApp().getPackageManager().getApplicationInfo(MainApp.getApp().getPackageName(), PackageManager.GET_META_DATA);
            return applicationInfo.metaData;
        } catch (PackageManager.NameNotFoundException e) {
            return null;
        }
    }

    public static long convertBJTime(String strTime) { // "yyyy-MM-dd-HH:mm:ss" 北京时间
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss");
            dateFormat.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            return dateFormat.parse(strTime).getTime();
        } catch (ParseException e) {
            MLog.e(TAG, e.toString());
        }
        return 0;
    }

    public static String BJTimeConvert(long time) {
        Date date = new Date(time);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss", Locale.CHINA);
        String dateString = dateFormat.format(date);
        return dateString;
    }

    public static String TimeConvert(long time) {
        Date date = new Date(time);
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss", Locale.getDefault());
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
            MLog.e(TAG, "openApp:" + pkgName);
            ResolveInfo resoveInfo = CustomUtils.getResoveInfo(pkgName);
            String name = resoveInfo.activityInfo.name;
            Intent intent = new Intent(Intent.ACTION_MAIN);
            intent.addCategory(Intent.CATEGORY_LAUNCHER);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            intent.setComponent(new ComponentName(pkgName, name));
            activity.startActivity(intent);
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
        }
    }

    private static final String FACEBOOK_PACKAGE_NAME = "com.facebook.katana";
    private static final String AIMASSIST_FB_PAGE = "https://www.facebook.com/aimline.id/";

    public static void showFbFollow(Activity activity) {
        PackageManager pm = activity.getPackageManager();
        try {
            int code = pm.getPackageInfo(FACEBOOK_PACKAGE_NAME, 0).versionCode;
            String url = "fb://facewebmodal/f?href=" + AIMASSIST_FB_PAGE;
            if (code < 32850) {
                url = "fb://page/" + AIMASSIST_FB_PAGE;
            }
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                activity.startActivity(intent);
            } catch (Exception e) {
                //
            }
        } catch (Throwable e) {
            try { // 网页跳转
                Uri uri = Uri.parse(AIMASSIST_FB_PAGE);
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(uri);
                activity.startActivity(intent);
            } catch (Exception ex) {
                //
            }
        }
    }

    public static boolean isSupportVAFullMode() {
        boolean isSupportVAFullMode = false;
        if (MainApp.getApp().isMainApp()) {
            isSupportVAFullMode = RemoteConfig.getInstance().getBoolean(Contants.vafullmode_isenable);
        } else {
            isSupportVAFullMode = RemoteConfig.getInstance().getBoolean(Contants.rp_vafullmode_isenable);
        }
        return isSupportVAFullMode;
    }

    public static void restartAppProcess(Context context) {
        try {
            Intent intent = new Intent(context, ALMainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setAction("android.intent.action.MAIN");
            intent.addCategory("android.intent.category.LAUNCHER");

            AlarmManager mAlarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            PendingIntent restartIntent = PendingIntent.getActivity(context.getApplicationContext(),
                    0, intent, PendingIntent.FLAG_ONE_SHOT);
            mAlarmManager.set(AlarmManager.RTC, System.currentTimeMillis()+100, restartIntent);

            Process.killProcess(Process.myPid());
            System.exit(0);
            System.gc();
        } catch (Exception e) {
            //
        }
    }

    public static void forceStopSelf(Context context) {
        new Thread(() -> {
            try {
                GameService.stopForce();
                NotificationUtils.getNotificationManager().cancel(HiddenForeNotification.ID);
            } catch (Throwable e) {
                //
            }

            try {
                //注意：不能先杀掉主进程，否则逻辑代码无法继续执行，需先杀掉相关进程最后杀掉主进程
                ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
                List<ActivityManager.RunningAppProcessInfo> currentAppList = am.getRunningAppProcesses();
                for (ActivityManager.RunningAppProcessInfo runningAppProcessInfo : currentAppList) {
                    if (runningAppProcessInfo.pid != android.os.Process.myPid()) {
                        String command = "kill -9 "+ runningAppProcessInfo.pid;
                        Runtime.getRuntime().exec(command);
                    }
                }
                int pid = android.os.Process.myPid();
                String command = "kill -9 " + pid;
                Runtime.getRuntime().exec(command);
                System.exit(0);
            } catch (Throwable e) {
                Intent newIntent = new Intent();
                newIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                newIntent.setAction(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                newIntent.setData(Uri.parse("package:" + context.getPackageName()));
                MainApp.getApp().startActivity(newIntent);
            }
        }).start();
    }

    public static boolean isTablet() { // 和8球保持一致
        int ret = MainApp.getApp().getResources().getConfiguration().screenLayout & Configuration.SCREENLAYOUT_SIZE_MASK;
        return ret == Configuration.SCREENLAYOUT_SIZE_LARGE || ret == Configuration.SCREENLAYOUT_SIZE_XLARGE;
    }

    public static boolean checkFacebookEnv(Activity activity) {
        boolean isFBInstall = CustomUtils.isAppInstalled(activity,  Contants.FACEBOOK_PKGNAME);
        if (!isFBInstall) {
            DlgCtrlUtils.tryShowFaceBookInstall(activity, view -> {
                // startGame(); // 取消就继续运行
            });
            return false;
        }
        return true;
    }
}



