package com.aimline.pro.client.hook.providers;

import android.content.ContentValues;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.hook.base.MethodBox;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.remote.VDeviceConfig;

import java.lang.ref.SoftReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 *
 */

public class SettingsProviderHook extends ExternalProviderHook {

    private static final String TAG = SettingsProviderHook.class.getSimpleName();

    private static final int METHOD_GET = 0;
    private static final int METHOD_PUT = 1;

    private static final Map<String, String> PRE_SET_VALUES = new HashMap<>();
    private static final Set<String> mSet = new HashSet();

    // 4.0.2
    public static final String TEXTCLASSIFIER = "textclassifier";
    public static final String RUNTIME = "runtime";
    public static final List<String> mList = Arrays.asList(TEXTCLASSIFIER, RUNTIME);

    static {
        PRE_SET_VALUES.put("user_setup_complete", "1");
        PRE_SET_VALUES.put("install_non_market_apps", "1");
        mSet.add("device_provisioned");
        mSet.add("location_providers_allowed");
    }


    public SettingsProviderHook(Object base) {
        super(base);
    }

    private static int getMethodType(String method) {
        if (method.startsWith("GET_")) {
            return METHOD_GET;
        }
        if (method.startsWith("PUT_")) {
            return METHOD_PUT;
        }
        return -1;
    }

    private static boolean isSecureMethod(String method) {
        return method.endsWith("secure");
    }


    @Override
    public Bundle call(MethodBox methodBox, String method, String arg, Bundle extras) throws InvocationTargetException { // 4.0.2
        if (!PClient.get().isAppRunning()) {
            return methodBox.call();
        }
        int methodType = getMethodType(method);
        int segmentType = getSegmentType(method);
        if (segmentType == -1) {
            return (Bundle) methodBox.call();
        }

        if (Build.VERSION.SDK_INT >= 30 && (TextUtils.equals(method, "SET_ALL_config"))) {
            return new Bundle();
        }

        if ((BuildCompat.isS()) && (TextUtils.equals(method, "LIST_config"))) { // 4.1.2
            return null;
        }

        if ((method instanceof String) && (arg instanceof String)) {
            if (METHOD_GET == methodType) {
                if (TextUtils.equals("android_id", arg)) {
                    VDeviceConfig config = PClient.get().getDeviceConfig();
                    if (config.enable && config.androidId != null) {
                        return wrapBundle("android_id", config.androidId);
                    }
                }

                if (!TextUtils.isEmpty(arg) && mSet.contains(arg)) {
                    return (Bundle) methodBox.call();
                }

                if ((segmentType != 0 || !Sub.isContains(arg)) && isGApps()) {
                    String presetValue = PRE_SET_VALUES.get(arg);
                    if (presetValue != null) {
                        return wrapBundle(arg, presetValue);
                    }
                    return this.wrapBundle(arg, VActivityManager.get().getSettingsString(segmentType, arg));
                }
            } else if (extras instanceof Bundle) {
                if ((segmentType != 0 || !Sub.isContains(arg)) && isGApps()) {
                    String string = extras.getString("value");
                    if (string != null && !mSet.contains(arg)) {
                        VActivityManager.get().putSettingsString(segmentType, arg, string);
                    }
                    return new Bundle();
                }
            }
        }
        try {
            return methodBox.call();
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof SecurityException) {
                return null;
            }
            throw e;
        }
    }

    private Bundle wrapBundle(String name, String value) {
        Bundle bundle = new Bundle();
        if (Build.VERSION.SDK_INT >= 24) {
            bundle.putString("name", name);
            bundle.putString("value", value);
        } else {
            bundle.putString(name, value);
        }
        return bundle;
    }

    @Override
    protected void processArgs(Method method, Object... args) {
        super.processArgs(method, args);
    }


    // 4.0.2
    public static boolean isGApps() {
        return GmsSupport.getGApps().contains(PClient.get().getCurrentPackage());
    }

    @Override
    public Uri insert(MethodBox methodBox, Uri url, ContentValues initialValues) throws InvocationTargetException {
        if (url != null && initialValues != null) {
            int segmentType = SettingsProviderHook.getSegmentType(url.getLastPathSegment());
            if (segmentType == -1) {
                return (Uri) methodBox.call();
            }

            Set<Map.Entry<String, Object>> set = initialValues.valueSet();
            if (set != null) {
                for (Map.Entry<String, Object> entry : set) {
                    String key = entry.getKey();
                    if (segmentType == 0 && (Sub.isContains(key)) || !SettingsProviderHook.isGApps()) {
                        continue;
                    }

                    String v1 = initialValues.getAsString(key);
                    if (v1 == null) {
                        continue;
                    }
                    VActivityManager.get().putSettingsString(segmentType, key, v1);
                }
            }
            return null;
        }
        return (Uri) methodBox.call();
    }

    static int getSegmentType(String segment) {
        if (segment.contains("secure")) {
            return 1;
        }

        if (segment.contains("system")) {
            return 0;
        }

        if (segment.contains("global")) {
            return 2;
        }

        return segment.contains("config") ? 3 : -1;
    }


    static class Sub {
        private static SoftReference<HashSet<String>> softRef;

        Sub() {
        }

        static boolean isContains(String key) {
            SoftReference<HashSet<String>> softReference = softRef;
            HashSet<String> hashSet = softReference != null ? softReference.get() : null;
            if (hashSet == null) {
                synchronized (Sub.class) {
                    if (softRef != null) {
                        hashSet = softRef.get();
                    }
                    if (hashSet == null) {
                        hashSet = new HashSet<>();
                        add(hashSet);
                        softRef = new SoftReference<>(hashSet);
                    }
                }
            }
            return hashSet.contains(key);
        }

        private static void add(Set set) {
            try {
                Field[] declaredFields = Settings.System.class.getDeclaredFields();
                if (declaredFields != null) {
                    for (Field field : declaredFields) {
                        if (!((field.getModifiers() & 1) == 0 || (field.getModifiers() & 8) == 0 || (field.getModifiers() & 16) == 0 || field.getType() != String.class)) {
                            set.add(field.get(null));
                        }
                    }
                }
            } catch (Exception e2) {
                e2.printStackTrace();
            }
        }
    }

}

