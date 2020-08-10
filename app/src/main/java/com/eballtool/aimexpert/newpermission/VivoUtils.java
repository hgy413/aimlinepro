package com.eballtool.aimexpert.newpermission;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.AppOpsManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Binder;
import android.os.Build;
import android.provider.Settings;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.permission.PermissionUtils;
import com.eballtool.aimexpert.utils.MLog;

import java.lang.reflect.Method;

public class VivoUtils {

    private static final String TAG = "VivoUtils";

    public static boolean checkFloatWindowPermission(Context context) {
        final int version = Build.VERSION.SDK_INT;
        if (version >= 23) { // https://github.com/zhaozepeng/FloatWindowPermission/issues/41
            return 0 == getFloatPermissionStatusVivo(context);
        } else if (version >= 19) {
            return checkOp(context, 24); //OP_SYSTEM_ALERT_WINDOW = 24;
        }
        return true;
    }

    public static void applyPermission(Activity activity, int requestCode) { // 来自 Aiming Master
        if (((Build.MODEL.contains("Y85")) && (!Build.MODEL.contains("Y85A"))) || (Build.MODEL.contains("vivo Y53L"))) { // https://blog.csdn.net/juan_131/article/details/92626467
            try {
                Intent localIntent = new Intent();
                localIntent.setClassName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.PurviewTabActivity");
                localIntent.putExtra("packagename", activity.getPackageName());
                localIntent.putExtra("tabId", "1");
                activity.startActivityForResult(localIntent, requestCode);
            } catch (Exception e) {
                //
            }
        } else {
            Intent intent = new Intent();
            intent.putExtra("packagename", activity.getPackageName());
            intent.putExtra("title", activity.getString(R.string.app_name));
            try {
                intent.setComponent(ComponentName.unflattenFromString("com.vivo.permissionmanager/.activity.SoftPermissionDetailActivity"));
                activity.startActivityForResult(intent, requestCode);
            } catch (Exception e) {
                try {
                    intent.setComponent(ComponentName.unflattenFromString("com.iqoo.secure/.safeguard.SoftPermissionDetailActivity"));
                    activity.startActivityForResult(intent, requestCode);
                } catch (Exception ex) {
                    try {
                        activity.startActivityForResult(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + activity.getPackageName())), requestCode);
                    } catch (Exception e1) {
                    }
                }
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
                return AppOpsManager.MODE_ALLOWED == (int)method.invoke(manager, op, Binder.getCallingUid(), context.getPackageName());
            } catch (Exception e) {
                MLog.e(TAG, e.getMessage());
            }
        } else {
            MLog.e(TAG, "Below API 19 cannot invoke!");
        }
        return false;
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
}
