package com.lj.aimlinepro.newpermission;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class APFloatWindowManager {

    private static volatile APFloatWindowManager instance;

    public static APFloatWindowManager getInstance() {
        if (instance == null) {
            synchronized (APFloatWindowManager.class) {
                if (instance == null) {
                    instance = new APFloatWindowManager();
                }
            }
        }
        return instance;
    }

    public boolean checkFloatWindowPermission(Context context) {
        if (APRomUtils.checkIsVivoRom()) {
            return APVivoUtils.checkFloatWindowPermission(context);
        }
        if (Build.VERSION.SDK_INT < 23) {
            if (APRomUtils.checkIsMiuiRom()) {
                return APMiuiUtils.checkFloatWindowPermission(context);
            } else if (APRomUtils.checkIsMeizuRom()) {
                return APMeizuUtils.checkFloatWindowPermission(context);
            } else if (APRomUtils.checkIsHuaweiRom()) {
                return APHuaweiUtils.checkFloatWindowPermission(context);
            } else if (APRomUtils.checkIs360Rom()) {
                return APQh360Utils.checkFloatWindowPermission(context);
            } else if (APRomUtils.checkIsOppoRom()) {
                return APOppoUtils.checkFloatWindowPermission(context);
            }
        }
        return commonROMPermissionCheck(context);
    }

    public void applyPermission(Activity activity, int requestCode) {
        if (APRomUtils.checkIsVivoRom()) {
            APVivoUtils.applyPermission(activity, requestCode);
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            commonROMPermissionApply(activity, requestCode);
        } else if (APRomUtils.checkIsMiuiRom()) {
            APMiuiUtils.applyPermission(activity, requestCode);
        } else if (APRomUtils.checkIsMeizuRom()) {
            APMeizuUtils.applyPermission(activity, requestCode);
        } else if (APRomUtils.checkIsHuaweiRom()) {
            APHuaweiUtils.applyPermission(activity);
        } else if (APRomUtils.checkIs360Rom()) {
            APQh360Utils.applyPermission(activity, requestCode);
        } else if (APRomUtils.checkIsOppoRom()) {
            APOppoUtils.applyPermission(activity, requestCode);
        }
    }

    private boolean commonROMPermissionCheck(Context context) {
        if (APRomUtils.checkIsMeizuRom()) {
            return APMeizuUtils.checkFloatWindowPermission(context);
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
        if (APRomUtils.checkIsMeizuRom()) {
            APMeizuUtils.applyPermission(activity, requestCode);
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
