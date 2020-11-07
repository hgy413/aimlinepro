package com.hj.aimassist.utils;

import android.text.TextUtils;

public class AASystemPropertiesCompat {

    public static String get(String key, String def) {
        try {
            return (String) AAReflect.on("android.os.SystemProperties").call("get", key, def).get();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return def;
    }

    public static String get(String key) {
        try {
            return (String) AAReflect.on("android.os.SystemProperties").call("get", key).get();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean isExist(String key) {
        return !TextUtils.isEmpty(get(key));
    }

    public static int getInt(String key, int def) {
        try {
            return (int) AAReflect.on("android.os.SystemProperties").call("getInt", key, def).get();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return def;
    }

}
