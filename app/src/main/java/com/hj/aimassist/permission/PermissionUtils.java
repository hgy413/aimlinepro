package com.hj.aimassist.permission;
import android.content.Context;
import com.hj.aimassist.newpermission.FloatWindowManager;


public class PermissionUtils {
    public static boolean isEnableCapture() {
        return CaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return FloatWindowManager.getInstance().checkFloatWindowPermission(context);
    }
}
