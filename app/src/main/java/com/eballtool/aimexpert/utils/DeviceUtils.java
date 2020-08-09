package com.eballtool.aimexpert.utils;

import android.content.Context;
import android.os.Build;
import android.text.TextUtils;
import android.view.WindowManager;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class DeviceUtils {
    public static String model;
    public static String manufacturer;
    public static String upper_manufacturer;
    public static String display;

    static {
        DeviceUtils.model = Build.MODEL.toLowerCase();
        DeviceUtils.manufacturer = Build.MANUFACTURER.toLowerCase();
        DeviceUtils.display = Build.DISPLAY.toLowerCase();
    }

    public static int getRotation(Context context) {
        return ((WindowManager)context.getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getRotation();
    }

    public static boolean isSamsung() {
        return DeviceUtils.manufacturer.contains("samsung");
    }

    public static boolean isOppo() {
        return Build.MANUFACTURER.contains("OPPO") || Build.MANUFACTURER.contains("oppo");
    }

    public static boolean isViVO() {
        if (upper_manufacturer != null) { // 开始不初始化
            return upper_manufacturer.equals("VIVO");
        }
        BufferedReader input  = null;
        String line = null;

        try {
            Process p = Runtime.getRuntime().exec("getprop ro.vivo.os.version");
            input = new BufferedReader(new InputStreamReader(p.getInputStream()), 1024);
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

        if(!TextUtils.isEmpty(line)) {
            upper_manufacturer = "VIVO";
            return true;
        }
        upper_manufacturer = Build.MANUFACTURER.toUpperCase();
        return upper_manufacturer.equals("VIVO");
    }
}
