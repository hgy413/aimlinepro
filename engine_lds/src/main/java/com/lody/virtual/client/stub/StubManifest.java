package com.lody.virtual.client.stub;

import java.util.Locale;

/**
 *
 */

public class StubManifest {

    public static String PACKAGE_NAME = null;
    public static String PACKAGE_NAME_32BIT = null;

    public static String STUB_ACTIVITY = ShadowActivity.class.getName();
    public static String STUB_ACTIVITY_PIP =  ShadowActivityPIP.class.getName(); // lds
    public static String STUB_DIALOG = ShadowDialogActivity.class.getName();
    public static String STUB_CP = ShadowContentProvider.class.getName();
    public static String STUB_JOB = ShadowJobService.class.getName();
    public static String STUB_SERVICE = ShadowService.class.getName();

    public static String RESOLVER_ACTIVITY = ResolverActivity.class.getName();

    public static String STUB_CP_AUTHORITY = null;
    public static String STUB_CP_AUTHORITY_32BIT = null;

    public static String PROXY_CP_AUTHORITY = null;
    public static String PROXY_CP_AUTHORITY_32BIT = null;


    public static int STUB_COUNT = 100;
    public static String[] PRIVILEGE_APPS = new String[]{
            // EMPTY NOW
    };


    public static String getStubActivityName(int index) {
        return String.format(Locale.ENGLISH, "%s$P%d", STUB_ACTIVITY, index);
    }

    public static String getStubActivityPIPName(int index) { // lds
        return String.format(Locale.ENGLISH, "%s$P%d", StubManifest.STUB_ACTIVITY_PIP, index);
    }

    public static String getStubDialogName(int index) {
        return String.format(Locale.ENGLISH, "%s$P%d", STUB_DIALOG, index);
    }

    public static String getStubContentProviderName(int index) {
        return String.format(Locale.ENGLISH, "%s$P%d", STUB_CP, index);
    }

    public static String getStubServiceName(int index) {
        return String.format(Locale.ENGLISH, "%s$P%d", STUB_SERVICE, index);
    }

    public static String getStubAuthority(int index, boolean is32bit) {
        return String.format(Locale.ENGLISH, "%s%d", is32bit ? STUB_CP_AUTHORITY_32BIT : STUB_CP_AUTHORITY, index);
    }

    public static String getProxyAuthority(boolean is32bit) {
        return is32bit ? PROXY_CP_AUTHORITY_32BIT : PROXY_CP_AUTHORITY;
    }

    public static String getStubPackageName(boolean is32bit) {
        return is32bit ? PACKAGE_NAME_32BIT : PACKAGE_NAME;
    }

    public static boolean isHostPackageName(String packageName) {
        return PACKAGE_NAME.equals(packageName)
                || PACKAGE_NAME_32BIT.equals(packageName);
    }

    public static boolean is32bitPackageName(String packageName) {
        if (PACKAGE_NAME_32BIT == null) {
            return false;
        }
        return PACKAGE_NAME_32BIT.equals(packageName);
    }

    public static final String[] REQUIRED_FRAMEWORK = {
            "com.android.location.provider"
    };

}
