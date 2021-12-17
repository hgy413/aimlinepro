package com.aimline.pro.client.hook.utils;

import android.os.Parcelable;
import android.text.TextUtils;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;

import java.util.Arrays;
import java.util.HashSet;

import mirror.android.content.AttributionSource;
import mirror.android.content.AttributionSourceState;

/**
 *
 */
public class MethodParameterUtils {
    private static final String TAG = "MethodParameterUtils";

    public static <T> T getFirstParam(Object[] args, Class<T> tClass) {
        if (args == null) {
            return null;
        }
        int index = ArrayUtils.indexOfFirst(args, tClass);
        if (index != -1) {
            return (T) args[index];
        }
        return null;
    }

    public static void replaceLastAppUid(Object[] args) {
        int index = ArrayUtils.indexOfLast(args, Integer.class);
        if (index != -1) {
            int uid = (int) args[index];
            if (uid == VUserHandle.myUserId()) {
                args[index] = PCore.get().myUserId();
            }
        }
    }

    public static String replaceFirstAppPkg(Object[] args) {
        if (args == null) {
            return null;
        }
        for (int i = 0; i < args.length; i++) {
            if (args[i] instanceof String) {
                String value = (String) args[i];
                if (PCore.get().isAppInstalled(value)) {
                    args[i] = PCore.get().getHostPkg();
                    return value;
                }
            }
        }
        return null;
    }

    public static String replaceLastAppPkg(Object[] args) {
        int index = ArrayUtils.indexOfLast(args, String.class);
        if (index != -1) {
            String pkg = (String) args[index];
            args[index] = PCore.get().getHostPkg();
            return pkg;
        }
        return null;
    }

    public static String replaceSequenceAppPkg(Object[] args, int sequence) {
        int index = ArrayUtils.indexOf(args, String.class, sequence);
        if (index != -1) {
            String pkg = (String) args[index];
            args[index] = PCore.get().getHostPkg();
            return pkg;
        }
        return null;
    }

    public static int getParamsIndex(Class[] args, Class<?> type) {
        for (int i = 0; i < args.length; i++) {
            Class obj = args[i];
            if (obj.equals(type)) {
                return i;
            }
        }
        return -1;
    }

    public static int getIndex(Object[] args, Class<?> type) {
        for (int i = 0; i < args.length; i++) {
            Object obj = args[i];
            if (obj != null && obj.getClass() == type) {
                return i;
            }
            if (type.isInstance(obj)) {
                return i;
            }
        }
        return -1;
    }

    public static Class<?>[] getAllInterface(Class clazz) {
        HashSet<Class<?>> classes = new HashSet<>();
        getAllInterfaces(clazz, classes);
        Class<?>[] result = new Class[classes.size()];
        classes.toArray(result);
        return result;
    }

    public static void getAllInterfaces(Class clazz, HashSet<Class<?>> interfaceCollection) {
        Class<?>[] classes = clazz.getInterfaces();
        if (classes.length != 0) {
            interfaceCollection.addAll(Arrays.asList(classes));
        }
        if (clazz.getSuperclass() != Object.class) {
            getAllInterfaces(clazz.getSuperclass(), interfaceCollection);
        }
    }

    public static Parcelable newInstance(Object token, int uid, boolean isInternal, String tag) { // 4.1.2
        Parcelable v0 = AttributionSource.newInstance(token);
        if (v0 == null) {
            VLog.e(TAG, "newInstance source null");
            return null;
        }

        Object v2 = AttributionSource.mAttributionSourceState(v0);
        if (v2 != null) {
            int v1 = AttributionSourceState.uid(v2);
            String pkgName = AttributionSource.getPackageName(v0);
            String hostPkg = PCore.get().getHostPkg();
            if (isInternal) {
                hostPkg = PClient.get().getCurrentPackage();
            }

            if (!TextUtils.equals(pkgName, hostPkg)) {
                AttributionSourceState.packageName(v2, hostPkg);
            }

            if (v1 != uid) {
                AttributionSourceState.uid(v2, uid);
            }

            int v8 = AttributionSourceState.uid(v2);
            VLog.e(TAG, tag + " " + uid + " processArgs " + pkgName + "->" + AttributionSource.getPackageName(v0) + ", " + v1 + "->" + v8 + ", equals " + AttributionSource.equals(token, v0));
            return v0;
        }

        return null;
    }

}
