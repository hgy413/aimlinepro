package com.eballtool.aimexpert.permission;
import android.content.Context;
import com.eballtool.aimexpert.newpermission.FloatWindowManager;


public class PermissionUtils {
    public static boolean isEnableCapture() {
        return CaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return FloatWindowManager.getInstance().checkFloatWindowPermission(context);
    }
}
