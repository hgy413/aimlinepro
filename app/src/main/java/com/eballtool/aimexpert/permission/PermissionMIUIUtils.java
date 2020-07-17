package com.eballtool.aimexpert.permission;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class PermissionMIUIUtils {
    public static String getSystemProperty(String propName) {
        BufferedReader input = null;
        String line = null;
        try {
            Process p = Runtime.getRuntime().exec("getprop " + propName);
            input = new BufferedReader(new InputStreamReader(p.getInputStream()), 0x400);
            line = input.readLine();
            input.close();
        } catch (Throwable e) {
            //
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
        return line;
    }

    public static boolean isMIUI() {
        return !TextUtils.isEmpty(getSystemProperty("ro.miui.ui.version.name"));
    }

    public static boolean jumpToPermissionSettings(Activity act, int requestCode) {
        try {
            if (Build.VERSION.SDK_INT >= 23) {
                return PermissionUtils.jumpToPermissionSettings(act, requestCode);
            }
            Intent intent = new Intent("miui.intent.action.APP_PERM_EDITOR");
            intent.setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity");
            intent.putExtra("extra_pkgname", act.getPackageName());
            act.startActivityForResult(intent, requestCode);
            return true;
        } catch (Exception e) {
            act.finish();
            return false;
        }
    }
}
