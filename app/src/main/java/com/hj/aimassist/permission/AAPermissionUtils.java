package com.hj.aimassist.permission;
import android.content.Context;
import com.hj.aimassist.newpermission.AAFloatWindowManager;


public class AAPermissionUtils {
    public static boolean isEnableCapture() {
        return AACaptureHolder.INSTANCE.captureIntent != null;
    }

    public static boolean isEnableFloat(Context context) {
        return AAFloatWindowManager.getInstance().checkFloatWindowPermission(context);
    }
}
