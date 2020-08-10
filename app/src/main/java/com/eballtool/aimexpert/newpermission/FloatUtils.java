package com.eballtool.aimexpert.newpermission;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

public class FloatUtils {

    private static volatile FloatUtils instance;

    public static FloatUtils getInstance() {
        if (instance == null) {
            synchronized (FloatUtils.class) {
                if (instance == null) {
                    instance = new FloatUtils();
                }
            }
        }
        return instance;
    }

    public boolean checkFloatWindowPermission(Context context) {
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
        return checkFloatWindowPermissionAbove23(context);
    }

    public void applyPermission(Context context) {
        if (Build.VERSION.SDK_INT >= 23) {
            applyPermissionAbove23(context);
        } else if (RomUtils.checkIsMiuiRom()) {
            MiuiUtils.applyPermission(context);
        } else if (RomUtils.checkIsMeizuRom()) {
            MeizuUtils.applyPermission(context);
        } else if (RomUtils.checkIsHuaweiRom()) {
            HuaweiUtils.applyPermission(context);
        } else if (RomUtils.checkIs360Rom()) {
            Qh360Utils.applyPermission(context);
        } else if (RomUtils.checkIsOppoRom()) {
            OppoUtils.applyPermission(context);
        }
    }

    private boolean checkFloatWindowPermissionAbove23(Context context) {
        Boolean isEnable;
        if (RomUtils.checkIsMeizuRom()) {
            return MeizuUtils.checkFloatWindowPermission(context);
        }
        try {
            isEnable = (Boolean) Settings.class.getDeclaredMethod("canDrawOverlays", new Class[]{Context.class}).invoke(null, new Object[]{context});
        } catch (Exception e) {
            isEnable = true; // xrecoder这里默认返回true
        }
        return isEnable.booleanValue();
    }

    private void applyPermissionAbove23(Context context) {
        if (RomUtils.checkIsMeizuRom()) {
            MeizuUtils.applyPermission(context);
        } else if (Build.VERSION.SDK_INT >= 23) {
            try {
                jumpToPermissionSettings(context);
            } catch (Exception unused) {
            }
        }
    }

    public static void jumpToPermissionSettings(Context context) {
        try {
            Intent intent = new Intent(Settings.class.getDeclaredField(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).get(null).toString());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            context.startActivity(intent);
        } catch (Exception e) {
            //
        }
    }

}
