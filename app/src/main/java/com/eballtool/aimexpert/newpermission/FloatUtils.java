package com.eballtool.aimexpert.newpermission;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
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


    public static boolean jumpToPermissionSettings(Context context) {
        try {
            Intent intent = new Intent(Settings.class.getDeclaredField(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).get(null).toString());
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            context.startActivity(intent);
            return true;
        }
        catch(Exception e) {
            return false;
        }
    }

    private boolean getHuaweFloatPermission(Context context) {
        return HuaweiUtils.checkFloatWindowPermission(context);
    }



}
