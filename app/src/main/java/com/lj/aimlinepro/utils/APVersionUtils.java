package com.lj.aimlinepro.utils;

import android.content.Context;
import android.content.pm.PackageManager;

public class APVersionUtils {
    public static int getVersionCode(Context context) {
        int verCode = 0;
        try {
            verCode = context.getPackageManager().getPackageInfo(context.getPackageName(), 0).versionCode;
        } catch (PackageManager.NameNotFoundException ignore) {
            //
        }
        return verCode;
    }
}
