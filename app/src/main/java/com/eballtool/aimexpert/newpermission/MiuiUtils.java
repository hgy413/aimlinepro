package com.eballtool.aimexpert.newpermission;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AppOpsManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.provider.Settings;

import com.eballtool.aimexpert.utils.MLog;

import java.lang.reflect.Method;

public class MiuiUtils {
    private static final String TAG = "MiuiUtils";

    public static boolean checkFloatWindowPermission(Context context) {
        final int version = Build.VERSION.SDK_INT;
        if (version >= 19) {
            return checkOp(context, 24); //OP_SYSTEM_ALERT_WINDOW = 24;
        }
        return true;
    }

    public static void applyPermission(Activity activity, int requestCode) {
        try {
            int iMIUIVersion = getMiuiVersion();
            if (iMIUIVersion == 5) {
                goToMiuiPermissionActivity_V5(activity, requestCode);
            } else if (iMIUIVersion == 6) {
                goToMiuiPermissionActivity_V6(activity, requestCode);
            } else if (iMIUIVersion == 7) {
                goToMiuiPermissionActivity_V7(activity, requestCode);
            } else if (iMIUIVersion == 8) {
                goToMiuiPermissionActivity_V8(activity, requestCode);
            } else {
                goToMiuiPermissionActivity_V8(activity, requestCode);
            }
        } catch (Exception e) {
            //
        }
    }

    private static void goToMiuiPermissionActivity_V5(Activity activity, int requestCode) {
        String packageName = activity.getPackageName();
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", packageName, (String) null));
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (isIntentAvailable(intent, activity)) {
            activity.startActivityForResult(intent, requestCode);
        }
    }

    private static void goToMiuiPermissionActivity_V6(Activity activity, int requestCode) {
        Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
        intent.setClassName("com.miui.securitycenter",
                "com.miui.permcenter.permissions.AppPermissionsEditorActivity");
        intent.putExtra("extra_pkgname", activity.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (isIntentAvailable(intent, activity)) {
            activity.startActivityForResult(intent, requestCode);
        }
    }

    private static void goToMiuiPermissionActivity_V7(Activity activity, int requestCode) {
        Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
        intent.setClassName("com.miui.securitycenter",
                "com.miui.permcenter.permissions.AppPermissionsEditorActivity");
        intent.putExtra("extra_pkgname", activity.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (isIntentAvailable(intent, activity)) {
            activity.startActivityForResult(intent, requestCode);
        }
    }

    private static void goToMiuiPermissionActivity_V8(Activity activity, int requestCode) {
        Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
        intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity");
        intent.putExtra("extra_pkgname", activity.getPackageName());
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

        if (isIntentAvailable(intent, activity)) {
            activity.startActivityForResult(intent, requestCode);
        } else {
            intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.setPackage("com.miui.securitycenter");
            intent.putExtra("extra_pkgname", activity.getPackageName());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

            if (isIntentAvailable(intent, activity)) {
                activity.startActivityForResult(intent, requestCode);
            }
        }
    }

    @TargetApi(Build.VERSION_CODES.KITKAT)
    private static boolean checkOp(Context context, int op) {
        final int version = Build.VERSION.SDK_INT;
        if (version >= 19) {
            AppOpsManager manager = (AppOpsManager) context.getSystemService(Context.APP_OPS_SERVICE);
            try {
                Class clazz = AppOpsManager.class;
                Method method = clazz.getDeclaredMethod("checkOp", int.class, int.class, String.class);
                return AppOpsManager.MODE_ALLOWED == (int) method.invoke(manager, op, Binder.getCallingUid(), context.getPackageName());
            } catch (Exception e) {
                MLog.e(TAG, e.getMessage());
            }
        } else {
            MLog.e(TAG, "Below API 19 cannot invoke!");
        }
        return false;
    }

    private static int getMiuiVersion() {
        String property = RomUtils.getSystemProperty("ro.miui.ui.version.name");
        if (property == null) {
            return -1;
        }
        try {
            return Integer.parseInt(property.substring(1));
        } catch (Exception unused) {
            return -1;
        }
    }

    private static boolean isIntentAvailable(Intent intent, Context context) {
        return intent != null && context.getPackageManager().queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY).size() > 0;
    }
}
