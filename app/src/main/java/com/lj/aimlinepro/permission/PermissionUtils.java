package com.lj.aimlinepro.permission;
import android.content.Context;
import com.lj.aimlinepro.newpermission.FloatWindowManager;


public class PermissionUtils {
    public static boolean isEnableCapture() {
        return CaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return FloatWindowManager.getInstance().checkFloatWindowPermission(context);
    }
}
