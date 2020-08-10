package com.eballtool.aimexpert.permission;

import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.provider.Settings;
import android.text.TextUtils;

import com.eballtool.aimexpert.newpermission.FloatWindowManager;
import com.eballtool.aimexpert.utils.DeviceUtils;

import java.lang.reflect.Method;

public class PermissionUtils {
    public static boolean isEnableCapture() {
        return CaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return FloatWindowManager.getInstance().checkFloatWindowPermission(context);
//
//        if (Build.MANUFACTURER.toUpperCase().contains("HUAWEI")) {
//            return getFloatPermissionStatusNormal(context);
//        }
//
//        if ((DeviceUtils.isViVO()) && Build.VERSION.SDK_INT >= 23) {
//            return 0 == getFloatPermissionStatusVivo(context);
//        }
//
//        String property;
//        boolean isMenuRom = true;
//        if (!DeviceUtils.display.contains("miui") && !DeviceUtils.display.contains("mione")) {
//            try {
//                property = (String) Class.forName("android.os.SystemProperties")
//                        .getMethod("get", String.class)
//                        .invoke(null, "ro.miui.ui.version.name");
//            } catch (Throwable e) {
//                property = null;
//            }
//            isMenuRom = TextUtils.isEmpty(property) ? false : true;
//        }
//
//        if (!isMenuRom && !DeviceUtils.manufacturer.equals("oppo")) {
//            if (Build.VERSION.SDK_INT >= 23) {
//                return Settings.canDrawOverlays(context);
//            }
//            return getFloatPermissionStatusNormal(context);
//        }
//        return getFloatPermissionStatusNormal(context);
    }

    public static boolean jumpToPermissionSettings(Activity act, int requestCode) {
        try {
            act.startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + act.getPackageName())), requestCode);
            return true;
        }
        catch(Exception e) {
            return false;
        }
    }


    // https://github.com/zhaozepeng/FloatWindowPermission/issues/41
    // 1或其他是没有打开，0是打开
    private static int getFloatPermissionStatusVivo(Context context) {
        String packageName = context.getPackageName();
        Uri uri = Uri.parse("content://com.iqoo.secure.provider.secureprovider/allowfloatwindowapp");
        String selection = "pkgname = ?";
        String[] selectionArgs = new String[]{packageName};
        try {
            Cursor cursor = context
                    .getContentResolver()
                    .query(uri, null, selection, selectionArgs, null);
            if (cursor != null) {
                cursor.getColumnNames();
                if (cursor.moveToFirst()) {
                    int currentmode = cursor.getInt(cursor.getColumnIndex("currentlmode"));
                    cursor.close();
                    return currentmode;
                } else {
                    cursor.close();
                    return getFloatPermissionStatusVivo2(context);
                }
            } else {
                return getFloatPermissionStatusVivo2(context);
            }
        } catch (Exception e) {
            return getFloatPermissionStatusVivo2(context);
        }
    }

    private static int getFloatPermissionStatusVivo2(Context context) {
        String packageName = context.getPackageName();
        Uri uri2 = Uri.parse("content://com.vivo.permissionmanager.provider.permission/float_window_apps");
        String selection = "pkgname = ?";
        String[] selectionArgs = new String[]{packageName};
        try {
            Cursor cursor = context
                    .getContentResolver()
                    .query(uri2, null, selection, selectionArgs, null);
            if (cursor != null) {
                if (cursor.moveToFirst()) {
                    int currentmode = cursor.getInt(cursor.getColumnIndex("currentmode"));
                    cursor.close();
                    return currentmode;
                } else {
                    cursor.close();
                    return 1;
                }
            }
        } catch (Exception e) {
            //
        }
        return 1;
    }

    private static boolean getFloatPermissionStatusNormal(Context context) {
        try {
            AppOpsManager appOpsManager = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
            Method checkOpNoThrowMethod = AppOpsManager.class.getMethod("checkOp", Integer.TYPE, Integer.TYPE, String.class);
            // OP_SYSTEM_ALERT_WINDOW = 24 hide
            return 0 == (int) checkOpNoThrowMethod.invoke(appOpsManager, 24, Binder.getCallingUid(), context.getPackageName());
        } catch (Throwable e) {
        }
        return false;
    }

}
