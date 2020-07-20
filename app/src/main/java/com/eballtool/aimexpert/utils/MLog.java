package com.eballtool.aimexpert.utils;

import android.util.Log;

import com.eballtool.aimexpert.BuildConfig;

public class MLog {

    private static final boolean OPEN_LOG = BuildConfig.DEBUG;

    private static final String TAG = "AimExpert";

    public static void v(String obj, String format, Object... args) {
        if (OPEN_LOG) {
            Log.v(TAG, obj + ": " +  createMessage(format, args));
        }
    }

    public static void d(String obj, String format, Object... args) {
        if (OPEN_LOG) {
            Log.d(TAG, obj + ": " +  createMessage(format, args));
        }
    }

    public static void i(String obj, String format, Object... args) {
        if (OPEN_LOG) {
            Log.i(TAG, obj + ": " +  createMessage(format, args));
        }
    }


    public static void w(String obj, String format, Object... args) {
        if (OPEN_LOG) {
            Log.w(TAG, obj + ": " +  createMessage(format, args));
        }
    }

    public static void e(String obj, String format, Object... args) {
        if (OPEN_LOG) {
            Log.e(TAG, obj + ": " +  createMessage(format, args));
        }
    }

    public static void e(String obj, String format, Throwable error) {
        if (OPEN_LOG) {
            Log.w(TAG, obj + ": " + error);
        }
    }

    private static String createMessage(String messageFormat, Object... args) {
        try {
            return args == null
                    || args.length == 0 ? messageFormat : String.format(messageFormat, args);
        } catch (Exception e) {
            e.printStackTrace();
            return messageFormat;
        }
    }

}
