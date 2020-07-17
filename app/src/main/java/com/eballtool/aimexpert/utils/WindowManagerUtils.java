package com.eballtool.aimexpert.utils;

import android.os.Build;
import android.view.WindowManager;

public class WindowManagerUtils {
    public static int getType() {
        return Build.VERSION.SDK_INT < 26 ? WindowManager.LayoutParams.TYPE_PHONE : WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
    }
}
