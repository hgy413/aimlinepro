package com.aimexpert.engine.helper.utils;

import android.os.Bundle;
import android.util.Log;

import com.aimexpert.engine.BuildConfig;
import com.aimexpert.engine.ILog;

import java.util.Set;

public class VLog {

    public static boolean OPEN_LOG = BuildConfig.DEBUG;

    private static ILog sLog;

    public static void setILog(ILog log) {
        sLog = log;
    }

    public static void i(String tag, String msg, Object... format) {
        if (OPEN_LOG) {
            if (sLog != null) {
                sLog.i(tag, msg, format);
            } else {
                Log.i(tag, String.format(msg, format));
            }
        }
    }

    public static void d(String tag, String msg, Object... format) {
        if (OPEN_LOG) {
            if (sLog != null) {
                sLog.d(tag, msg, format);
            } else {
                Log.d(tag, String.format(msg, format));
            }
        }
    }

    public static void w(String tag, String msg, Object... format) {
        if (OPEN_LOG) {
            if (sLog != null) {
                sLog.w(tag, msg, format);
            } else {
                Log.w(tag, String.format(msg, format));
            }
        }
    }

    public static void e(String tag, String msg, Object... format) {
        if (OPEN_LOG) {
            if (sLog != null) {
                sLog.e(tag, msg, format);
            } else {
                Log.e(tag, String.format(msg, format));
            }
        }
    }

    public static void v(String tag, String msg, Object... format) {
        if (OPEN_LOG) {
            if (sLog != null) {
                sLog.v(tag, msg, format);
            } else {
                Log.v(tag, String.format(msg, format));
            }
        }
    }

    public static String toString(Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        if (Reflect.on(bundle).get("mParcelledData") != null) {
            Set<String> keys = bundle.keySet();
            StringBuilder stringBuilder = new StringBuilder("Bundle[");
            if (keys != null) {
                for (String key : keys) {
                    stringBuilder.append(key);
                    stringBuilder.append("=");
                    stringBuilder.append(bundle.get(key));
                    stringBuilder.append(",");
                }
            }
            stringBuilder.append("]");
            return stringBuilder.toString();
        }
        return bundle.toString();
    }

    public static String getStackTraceString(Throwable tr) {
        return Log.getStackTraceString(tr);
    }

    public static void printStackTrace(String tag) {
        if (sLog != null) {
            sLog.e(tag, getStackTraceString(new Exception()));
        } else {
            Log.e(tag, getStackTraceString(new Exception()));
        }
    }

    public static void e(String tag, Throwable e) {
        if (sLog != null) {
            sLog.e(tag, getStackTraceString(e));
        } else {
            Log.e(tag, getStackTraceString(e));
        }
    }
}
