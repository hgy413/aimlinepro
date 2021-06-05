package com.aimline.pro.client.env;

import android.Manifest;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;

import com.aimline.pro.client.core.PCore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Set;

/**
 *
 */
public final class SpecialComponentList {

    private static final List<ComponentName> GMS_BLOCK_COMPONENT = Arrays.asList(
            new ComponentName("com.google.android.gms", "com.google.android.gms.update.SystemUpdateService"),
            new ComponentName("com.google.android.gsf", "com.google.android.gsf.update.SystemUpdateService")
    );

    private static final List<String> GMS_BLOCK_ACTION_LIST = Arrays.asList(
            "com.google.android.gms.update.START_SERVICE"
    );

    private static final List<String> ACTION_BLACK_LIST = new ArrayList<String>(2);
    private static final Map<String, String> PROTECTED_ACTION_MAP = new HashMap<>(5);
    private static final HashSet<String> WHITE_PERMISSION = new HashSet<>(3);
    private static final HashSet<String> BROADCAST_START_WHITE_LIST = new HashSet<>();
    private static final HashSet<String> INSTRUMENTATION_CONFLICTING = new HashSet<>(2);
    private static final HashSet<String> SPEC_SYSTEM_APP_LIST = new HashSet<>(3);
    private static final Set<String> SYSTEM_BROADCAST_ACTION = new HashSet<>(7);
    private static final Set<String> PRE_INSTALL_PACKAGES = new HashSet<>(7);
    private static final List<String> SOCIAL_APP_LIST = new ArrayList<String>(1);
    private static final Map<String, List<Integer>> WHATSAPP_MAP = new HashMap<>();
    public static final List<String> FACEBOOK_APP_LIST = new ArrayList(2);
    private static final Set<String> INSTAGRAM_APP_SET = new HashSet(1);
    private static final String PROTECT_ACTION_PREFIX = "_VA_protected_";

    static {
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_SCREEN_ON);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_SCREEN_OFF);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_NEW_OUTGOING_CALL);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_TIME_TICK);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_TIME_CHANGED);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_TIMEZONE_CHANGED);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_BATTERY_CHANGED);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_BATTERY_LOW);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_BATTERY_OKAY);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_POWER_CONNECTED);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_POWER_DISCONNECTED);
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_USER_PRESENT);
        SYSTEM_BROADCAST_ACTION.add("android.provider.Telephony.SMS_RECEIVED");
        SYSTEM_BROADCAST_ACTION.add("android.provider.Telephony.SMS_DELIVER");
        SYSTEM_BROADCAST_ACTION.add("android.net.wifi.STATE_CHANGE");
        SYSTEM_BROADCAST_ACTION.add("android.net.wifi.SCAN_RESULTS");
        SYSTEM_BROADCAST_ACTION.add("android.net.wifi.WIFI_STATE_CHANGED");
        SYSTEM_BROADCAST_ACTION.add("android.net.conn.CONNECTIVITY_CHANGE");
        SYSTEM_BROADCAST_ACTION.add("android.intent.action.ANY_DATA_STATE");
        SYSTEM_BROADCAST_ACTION.add("android.intent.action.SIM_STATE_CHANGED");
        SYSTEM_BROADCAST_ACTION.add("android.location.PROVIDERS_CHANGED");
        SYSTEM_BROADCAST_ACTION.add("android.location.MODE_CHANGED");
        SYSTEM_BROADCAST_ACTION.add(Intent.ACTION_HEADSET_PLUG);
        SYSTEM_BROADCAST_ACTION.add("android.media.VOLUME_CHANGED_ACTION");
        SYSTEM_BROADCAST_ACTION.add("android.intent.action.CONFIGURATION_CHANGED");
        SYSTEM_BROADCAST_ACTION.add("android.intent.action.DYNAMIC_SENSOR_CHANGED");
        SYSTEM_BROADCAST_ACTION.add("dynamic_sensor_change");

        ACTION_BLACK_LIST.add("android.appwidget.action.APPWIDGET_UPDATE");
        ACTION_BLACK_LIST.add("android.appwidget.action.APPWIDGET_CONFIGURE");
        ACTION_BLACK_LIST.add("com.sina.weibo.action.BACK_TO_FORGROUND");
        ACTION_BLACK_LIST.add("com.sina.weibo.action.BACK_TO_BACKGROUND");
        ACTION_BLACK_LIST.add("android.provider.Telephony.SMS_RECEIVED");
        ACTION_BLACK_LIST.add("android.intent.action.NEW_OUTGOING_CALL");
        ACTION_BLACK_LIST.add("com.facebook.GET_PHONE_ID");
        ACTION_BLACK_LIST.add("android.intent.action.SCREEN_ON");
        ACTION_BLACK_LIST.add("com.facebook.zero.ACTION_ZERO_REFRESH_TOKEN");

        WHITE_PERMISSION.add("com.google.android.gms.settings.SECURITY_SETTINGS");
        WHITE_PERMISSION.add("com.google.android.apps.plus.PRIVACY_SETTINGS");
        WHITE_PERMISSION.add(Manifest.permission.ACCOUNT_MANAGER);

        PROTECTED_ACTION_MAP.put(Intent.ACTION_PACKAGE_ADDED, Constants.ACTION_PACKAGE_ADDED);
        PROTECTED_ACTION_MAP.put(Intent.ACTION_PACKAGE_REMOVED, Constants.ACTION_PACKAGE_REMOVED);
        PROTECTED_ACTION_MAP.put(Intent.ACTION_PACKAGE_CHANGED, Constants.ACTION_PACKAGE_CHANGED);
        PROTECTED_ACTION_MAP.put("android.intent.action.USER_ADDED", Constants.ACTION_USER_ADDED);
        PROTECTED_ACTION_MAP.put("android.intent.action.USER_REMOVED", Constants.ACTION_USER_REMOVED);

        //update images/videos by media provider
        PROTECTED_ACTION_MAP.put(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);

        INSTRUMENTATION_CONFLICTING.add("com.qihoo.magic");
        INSTRUMENTATION_CONFLICTING.add("com.qihoo.magic_mutiple");
        INSTRUMENTATION_CONFLICTING.add("com.facebook.katana");

        SPEC_SYSTEM_APP_LIST.add("android");
        SPEC_SYSTEM_APP_LIST.add("com.google.android.webview");

        // if (Build.VERSION.SDK_INT >= 24) {
        //     try {
        //         String getCurrentWebViewPackageName = IWebViewUpdateService.getCurrentWebViewPackageName.call(WebViewFactory.getUpdateService.call());
        //         SPEC_SYSTEM_APP_LIST.add(getCurrentWebViewPackageName);
        //     } catch (Throwable e) {
        //         //
        //     }
        // }
        PRE_INSTALL_PACKAGES.add("com.huawei.hwid");

        SOCIAL_APP_LIST.add("com.snapchat.android");
        SOCIAL_APP_LIST.add("com.google.android.youtube");
        SOCIAL_APP_LIST.add("com.google.android.gm");
        SOCIAL_APP_LIST.add("com.google.android.apps.plus");

        WHATSAPP_MAP.put("com.whatsapp", Arrays.asList(19));

        FACEBOOK_APP_LIST.add("com.facebook.katana");
        FACEBOOK_APP_LIST.add("com.facebook.orca");
        FACEBOOK_APP_LIST.add("com.facebook.lite");

        INSTAGRAM_APP_SET.add("com.instagram.android");
    }

    public static Set<String> getPreInstallPackages() {
        return PRE_INSTALL_PACKAGES;
    }

    public static void addStaticBroadCastWhiteList(String pkg) {
        BROADCAST_START_WHITE_LIST.add(pkg);
    }

    public static boolean isSpecSystemPackage(String pkg) {
        return SPEC_SYSTEM_APP_LIST.contains(pkg);
    }

    public static boolean isConflictingInstrumentation(String packageName) {
        return INSTRUMENTATION_CONFLICTING.contains(packageName);
    }

    public static boolean shouldBlockIntent(Intent intent) {
        if (intent == null) {
            return false;
        }
        ComponentName component = intent.getComponent();
        if (component != null && GMS_BLOCK_COMPONENT.contains(component)) {
            return true;
        }
        String action = intent.getAction();
        if (action != null) {
            if (GMS_BLOCK_ACTION_LIST.contains(action)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Check if the action in the BlackList.
     *
     * @param action Action
     */
    public static boolean isActionInBlackList(String action) {
        return ACTION_BLACK_LIST.contains(action);
    }

    /**
     * Add an action to the BlackList.
     *
     * @param action action
     */
    public static void addBlackAction(String action) {
        ACTION_BLACK_LIST.add(action);
    }

    public static void protectIntentFilter(IntentFilter filter) {
        if (filter != null) {
            List<String> actions = mirror.android.content.IntentFilter.mActions.get(filter);
            ListIterator<String> iterator = actions.listIterator();
            while (iterator.hasNext()) {
                String action = iterator.next();
                if (isActionInBlackList(action)) {
                    iterator.remove();
                    continue;
                }
                String newAction = SpecialComponentList.protectAction(action);
                if (newAction != null) {
                    iterator.set(newAction);
                }
            }
        }
    }

    public static void protectIntent(Intent intent) {
        String protectAction = protectAction(intent.getAction());
        if (protectAction != null) {
            intent.setAction(protectAction);
        }
    }

    public static void unprotectIntent(Intent intent) {
        String unprotectAction = unprotectAction(intent.getAction());
        if (unprotectAction != null) {
            intent.setAction(unprotectAction);
        }
    }

    public static String protectAction(String originAction) {
        if (SYSTEM_BROADCAST_ACTION.contains(originAction)) {
            return originAction;
        }
        if (originAction == null) {
            return null;
        }
        if (originAction.startsWith("_VA_")) {
            return originAction;
        }
        String newAction = PROTECTED_ACTION_MAP.get(originAction);
        if (newAction == null) {
            newAction = PROTECT_ACTION_PREFIX + originAction;
        }
        return newAction;
    }

    public static String unprotectAction(String action) {
        if (action == null) {
            return null;
        }
        if (action.startsWith(PROTECT_ACTION_PREFIX)) {
            return action.substring(PROTECT_ACTION_PREFIX.length());
        }
        for (Map.Entry<String, String> next : PROTECTED_ACTION_MAP.entrySet()) {
            String modifiedAction = next.getValue();
            if (modifiedAction.equals(action)) {
                return next.getKey();
            }
        }
        return null;
    }

    public static boolean isWhitePermission(String permission) {
        return WHITE_PERMISSION.contains(permission);
    }

    public static boolean allowedStartFromBroadcast(String str) {
        return BROADCAST_START_WHITE_LIST.contains(str);
    }

    // lds
    public static boolean isWhatsAppMapContains(String key, int value) {
        return WHATSAPP_MAP.get(key) != null && WHATSAPP_MAP.get(key).contains(value);
    }

    // lds
    public static boolean isGmsOrSocialAppListContains(String packageName) {
        return "com.google.android.gms".equals(packageName) ||
                isSocialAppListContains(packageName);
    }

    // lds
    public static boolean isSocialAppListContains(String packageName) {
        return isEnableGms();
        //return SOCIAL_APP_LIST.contains(packageName);
    }

    private static SharedPreferences sharedPreferences = null;
    public static boolean isEnableGms() {
        if (sharedPreferences == null) {
            sharedPreferences = PCore.get().getContext().getSharedPreferences("GMS",
                    Context.MODE_PRIVATE);
        }
        return sharedPreferences.getBoolean("enable", true);
    }

    public static void setEnableGms(boolean enable) {
        if (sharedPreferences == null) {
            sharedPreferences = PCore.get().getContext().getSharedPreferences("GMS",
                    Context.MODE_PRIVATE);
        }
        sharedPreferences.edit().putBoolean("enable", enable).apply();
    }

    // lds
    public static boolean isInstargamAppSetContains(String packageName) {
        return packageName != null && INSTAGRAM_APP_SET.contains(packageName);
    }
}
