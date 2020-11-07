package com.hj.aimassist.newpermission;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class AAFloatWindowManager {

    private static volatile AAFloatWindowManager instance;

    public static AAFloatWindowManager getInstance() {
        if (instance == null) {
            synchronized (AAFloatWindowManager.class) {
                if (instance == null) {
                    instance = new AAFloatWindowManager();
                }
            }
        }
        return instance;
    }

    public boolean checkFloatWindowPermission(Context context) {
        if (AARomUtils.checkIsVivoRom()) {
            return AAVivoUtils.checkFloatWindowPermission(context);
        }
        if (Build.VERSION.SDK_INT < 23) {
            if (AARomUtils.checkIsMiuiRom()) {
                return AAMiuiUtils.checkFloatWindowPermission(context);
            } else if (AARomUtils.checkIsMeizuRom()) {
                return AAMeizuUtils.checkFloatWindowPermission(context);
            } else if (AARomUtils.checkIsHuaweiRom()) {
                return AAHuaweiUtils.checkFloatWindowPermission(context);
            } else if (AARomUtils.checkIs360Rom()) {
                return AAQh360Utils.checkFloatWindowPermission(context);
            } else if (AARomUtils.checkIsOppoRom()) {
                return AAOppoUtils.checkFloatWindowPermission(context);
            }
        }
        return commonROMPermissionCheck(context);
    }

    public void applyPermission(Activity activity, int requestCode) {
        if (AARomUtils.checkIsVivoRom()) {
            AAVivoUtils.applyPermission(activity, requestCode);
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            commonROMPermissionApply(activity, requestCode);
        } else if (AARomUtils.checkIsMiuiRom()) {
            AAMiuiUtils.applyPermission(activity, requestCode);
        } else if (AARomUtils.checkIsMeizuRom()) {
            AAMeizuUtils.applyPermission(activity, requestCode);
        } else if (AARomUtils.checkIsHuaweiRom()) {
            AAHuaweiUtils.applyPermission(activity);
        } else if (AARomUtils.checkIs360Rom()) {
            AAQh360Utils.applyPermission(activity, requestCode);
        } else if (AARomUtils.checkIsOppoRom()) {
            AAOppoUtils.applyPermission(activity, requestCode);
        }
    }

    private boolean commonROMPermissionCheck(Context context) {
        if (AARomUtils.checkIsMeizuRom()) {
            return AAMeizuUtils.checkFloatWindowPermission(context);
        } else {
            Boolean result = true;
            if (Build.VERSION.SDK_INT >= 23) {
                try {
                    Class clazz = Settings.class;
                    Method canDrawOverlays = clazz.getDeclaredMethod("canDrawOverlays", Context.class);
                    result = (Boolean) canDrawOverlays.invoke(null, context);
                } catch (Exception e) {
                    //
                }
            }
            return result;
        }
    }

    private void commonROMPermissionApply(Activity activity, int requestCode) {
        if (AARomUtils.checkIsMeizuRom()) {
            AAMeizuUtils.applyPermission(activity, requestCode);
        } else if (Build.VERSION.SDK_INT >= 23) {
            try {
                commonROMPermissionApplyInternal(activity, requestCode);
            } catch (Exception unused) {
            }
        }
    }

    public static void commonROMPermissionApplyInternal(Activity activity, int requestCode) {
        try {
            Class clazz = Settings.class;
            Field field = clazz.getDeclaredField("ACTION_MANAGE_OVERLAY_PERMISSION");
            Intent intent = new Intent(field.get(null).toString());
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivityForResult(intent, requestCode);
        } catch (Exception e) {
            //
        }
    }
}
