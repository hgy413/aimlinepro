package com.aimassist.pro.helper.utils;


import com.aimassist.pro.helper.compat.BuildCompat;

import java.lang.reflect.Method;

public class ReflectionUtils {
    static Method addWhiteListMethod;
    public static Method forNameMethod;
    public static Method getMethodMethod;
    static Object vmRuntime;
    static Class vmRuntimeClass;

    static {
        try {
            ReflectionUtils.getMethodMethod = Class.class.getDeclaredMethod("getDeclaredMethod", String.class, Class[].class);
            Class[] v3 = new Class[]{String.class};
            ReflectionUtils.forNameMethod = Class.class.getDeclaredMethod("forName", v3);
            ReflectionUtils.vmRuntimeClass = (Class) Class.class.getDeclaredMethod("forName", v3).invoke(null, "dalvik.system.VMRuntime");

            Method v0_1 = ReflectionUtils.getMethodMethod;
            Class v1 = ReflectionUtils.vmRuntimeClass;
            Object[] v4 = new Object[]{"setHiddenApiExemptions", null};
            v4[1] = new Class[]{String[].class};
            ReflectionUtils.addWhiteListMethod = (Method) v0_1.invoke(v1, v4);
            ReflectionUtils.vmRuntime = ((Method) ReflectionUtils.getMethodMethod.invoke(ReflectionUtils.vmRuntimeClass, "getRuntime", null)).invoke(null);
        } catch (Exception ignore) {
            //
        }
    }

    public static void addReflectionWhiteList(String[] arg4) {
        try {
            ReflectionUtils.addWhiteListMethod.invoke(ReflectionUtils.vmRuntime, (Object) arg4);
        } catch (Throwable e) {
            //
        }
    }

    public static void passApiCheck() {
        if (BuildCompat.isR()) {
            ReflectionUtils.addReflectionWhiteList(new String[]{"L"});
        }
    }
}

