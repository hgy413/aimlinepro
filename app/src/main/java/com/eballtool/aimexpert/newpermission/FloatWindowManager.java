package com.eballtool.aimexpert.newpermission;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class FloatWindowManager {

    private static volatile FloatWindowManager instance;

    public static FloatWindowManager getInstance() {
        if (instance == null) {
            synchronized (FloatWindowManager.class) {
                if (instance == null) {
                    instance = new FloatWindowManager();
                }
            }
        }
        return instance;
    }

    public boolean checkFloatWindowPermission(Context context) {
        if (RomUtils.checkIsVivoRom()) {
            return VivoUtils.checkFloatWindowPermission(context);
        }
        if (Build.VERSION.SDK_INT < 23) {
            if (RomUtils.checkIsMiuiRom()) {
                return MiuiUtils.checkFloatWindowPermission(context);
            } else if (RomUtils.checkIsMeizuRom()) {
                return MeizuUtils.checkFloatWindowPermission(context);
            } else if (RomUtils.checkIsHuaweiRom()) {
                return HuaweiUtils.checkFloatWindowPermission(context);
            } else if (RomUtils.checkIs360Rom()) {
                return Qh360Utils.checkFloatWindowPermission(context);
            } else if (RomUtils.checkIsOppoRom()) {
                return OppoUtils.checkFloatWindowPermission(context);
            }
        }
        return commonROMPermissionCheck(context);
    }

    public void applyPermission(Activity activity, int requestCode) {
        if (RomUtils.checkIsVivoRom()) {
            VivoUtils.applyPermission(activity, requestCode);
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            commonROMPermissionApply(activity, requestCode);
        } else if (RomUtils.checkIsMiuiRom()) {
            MiuiUtils.applyPermission(activity, requestCode);
        } else if (RomUtils.checkIsMeizuRom()) {
            MeizuUtils.applyPermission(activity, requestCode);
        } else if (RomUtils.checkIsHuaweiRom()) {
            HuaweiUtils.applyPermission(activity);
        } else if (RomUtils.checkIs360Rom()) {
            Qh360Utils.applyPermission(activity, requestCode);
        } else if (RomUtils.checkIsOppoRom()) {
            OppoUtils.applyPermission(activity, requestCode);
        }
    }

    private boolean commonROMPermissionCheck(Context context) {
        if (RomUtils.checkIsMeizuRom()) {
            return MeizuUtils.checkFloatWindowPermission(context);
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
        if (RomUtils.checkIsMeizuRom()) {
            MeizuUtils.applyPermission(activity, requestCode);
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
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("package:" + activity.getPackageName()));
            activity.startActivityForResult(intent, requestCode);
        } catch (Exception e) {
            //
        }
    }
}
