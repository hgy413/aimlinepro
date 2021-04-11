package com.lj.aimlinepro.permission;
import android.content.Context;
import com.lj.aimlinepro.newpermission.APFloatWindowManager;


public class APPermissionUtils {
    public static boolean isEnableCapture() {
        return APCaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return APFloatWindowManager.getInstance().checkFloatWindowPermission(context);
    }
}
