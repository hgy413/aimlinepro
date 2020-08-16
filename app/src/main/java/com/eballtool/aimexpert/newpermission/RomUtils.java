package com.eballtool.aimexpert.newpermission;

import android.os.Build;
import android.text.TextUtils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class RomUtils {
    public static Boolean isVivo = null;

    public static double getEmuiVersion() {
        try {
            String emuiVersion = getSystemProperty("ro.build.version.emui");
            String version = emuiVersion.substring(emuiVersion.indexOf("_") + 1);
            return Double.parseDouble(version);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 4.0;
    }

    public static boolean checkIsHuaweiRom() {
        return Build.MANUFACTURER.contains("HUAWEI");
    }

    public static boolean checkIsMiuiRom() {
        return !TextUtils.isEmpty(getSystemProperty("ro.miui.ui.version.name"));
    }

    public static boolean checkIsMeizuRom() {
        String property = getSystemProperty("ro.build.display.id");
        if (TextUtils.isEmpty(property)) {
            return false;
        }
        if (property.contains("flyme") || property.toLowerCase().contains("flyme")) {
            return true;
        }
        return false;
    }

    public static boolean checkIs360Rom() {
        return Build.MANUFACTURER.contains("QiKU") || Build.MANUFACTURER.contains("360");
    }

    public static boolean checkIsOppoRom() {
        return Build.MANUFACTURER.contains("OPPO") || Build.MANUFACTURER.contains("oppo");
    }

    public static boolean checkIsVivoRom() {
        if (isVivo == null) { // checkIsVivoRom可能会被循环调用，所以这里加个判断
            if (!TextUtils.isEmpty(getSystemProperty("ro.vivo.os.version"))){
                isVivo = new Boolean(true);
                return isVivo.booleanValue();
            }
            isVivo = new Boolean(Build.MANUFACTURER.toUpperCase().equals("VIVO"));
        }
        return isVivo.booleanValue();
    }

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
}
