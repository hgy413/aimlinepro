package com.lj.aimlinelz.utils;

import android.content.Context;

import androidx.annotation.Nullable;

import com.tencent.mmkv.MMKV;

import java.util.Set;

public class MMKVUtils {
    private static MMKV mmkv;
    public static void init(Context context) {
        try {
            MMKV.initialize(context);
            mmkv = MMKV.mmkvWithID("aimlinely",  MMKV.MULTI_PROCESS_MODE);
        } catch (Exception e) {
            MLog.e("", e.toString());
        }
    }

    public static boolean getBoolean(String key, boolean defValue) {
        if (null != mmkv) {
            return mmkv.getBoolean(key, defValue);
        }
        return defValue;
    }

    public static String getString(String key, @Nullable String defValue) {
        if (null != mmkv) {
            return mmkv.getString(key, defValue);
        }
        return defValue;
    }

    public static Set<String> getStringSet(String key) {
        if (null != mmkv) {
            return mmkv.getStringSet(key, null);
        }
        return null;
    }

    public static long getLong(String key, long defValue) {
        if (null != mmkv) {
            return mmkv.getLong(key, defValue);
        }
        return defValue;
    }

    public static int getInt(String key, int defValue) {
        if (null != mmkv) {
            return mmkv.getInt(key, defValue);
        }
        return defValue;
    }

    public static boolean putBoolean(String key, boolean value) {
        if (null != mmkv) {
            return mmkv.putBoolean(key, value).commit();
        }
        return false;
    }

    public static boolean putString(String key, @Nullable String value) {
        if (null != mmkv) {
            return mmkv.putString(key, value).commit();
        }
        return false;
    }

    public static boolean putLong(String key, long value) {
        if (null != mmkv) {
            return mmkv.putLong(key, value).commit();
        }
        return false;
    }

    public static boolean putInt(String key, int value) {
        if (null != mmkv) {
            return mmkv.putInt(key, value).commit();
        }
        return false;
    }

    public static boolean contains(String key) {
        if (null != mmkv) {
            return mmkv.contains(key);
        }
        return false;
    }
}
