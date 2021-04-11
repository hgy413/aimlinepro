package com.lj.aimlinepro.utils;

import android.os.Build;
import android.util.Log;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

public class APReflectionUtils {
    static Method addWhiteListMethod;
    public static Method forNameMethod;
    public static Method getMethodMethod;
    static Object vmRuntime;
    static Class vmRuntimeClass;

    static {
        try {
            APReflectionUtils.getMethodMethod =
                    Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
            Class[] v3 = new Class[]{String.class};
            APReflectionUtils.forNameMethod = Class.class.getDeclaredMethod("forName", v3);
            APReflectionUtils.vmRuntimeClass = (Class) Class.class.getDeclaredMethod("forName", v3)
                    .invoke(null, "dalvik.system.VMRuntime");
            Method v0_1 = APReflectionUtils.getMethodMethod;
            Class v1 = APReflectionUtils.vmRuntimeClass;
            Object[] v4 = new Object[]{"setHiddenApiExemptions", null};
            v4[1] = new Class[]{String[].class};
            APReflectionUtils.addWhiteListMethod = (Method) v0_1.invoke(v1, v4);
            APReflectionUtils.vmRuntime = ((Method) APReflectionUtils.getMethodMethod
                    .invoke(APReflectionUtils.vmRuntimeClass, "getRuntime", null)).invoke(null);
        } catch (Exception v0) {
            Log.e("APReflectionUtils", "error get methods", v0);
        }
    }

    public static void addReflectionWhiteList(String[] arg4)
            throws InvocationTargetException, IllegalAccessException {
        APReflectionUtils.addWhiteListMethod.invoke(APReflectionUtils.vmRuntime, (Object) arg4);
    }

    public static int getPreviewSDKInt() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                return Build.VERSION.PREVIEW_SDK_INT;
            } catch (Throwable e) {
                // ignore
            }
        }
        return 0;
    }

    public static boolean isR() {
        return Build.VERSION.SDK_INT > 29 || (Build.VERSION.SDK_INT == 29 && getPreviewSDKInt() > 0);
    }

    public static boolean isEMUI() {
        if (Build.DISPLAY.toUpperCase().startsWith("EMUI")) {
            return true;
        }
        String property = APSystemPropertiesCompat.get("ro.build.version.emui");
        return property != null && property.contains("EmotionUI");
    }

    public static int passApiCheck() {
        try {
            if (isEMUI()) {
                APReflectionUtils.addReflectionWhiteList(
                        new String[]{"Landroid/", "Lcom/android/", "Ljava/lang/", "Ldalvik/system/",
                                "Llibcore/", "Lhuawei/", "Lsun/security/"});
            } else {
                APReflectionUtils.addReflectionWhiteList(
                        new String[]{"Landroid/", "Lcom/android/", "Ljava/lang/", "Ldalvik/system/",
                                "Llibcore/", "Lsun/security/"});
            }
            return 0;
        } catch (Throwable v0) {
            v0.printStackTrace();
            return 0;
        }
     }
}