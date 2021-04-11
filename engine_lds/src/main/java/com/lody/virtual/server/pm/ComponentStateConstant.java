package com.lody.virtual.server.pm;

import android.content.ComponentName;

import java.util.ArrayList;
import java.util.List;

// lds
public class ComponentStateConstant {
    public static final String FACEBOOK_PKGNAME = "com.facebook.orca";
    public static final List<ComponentName> COMPONENT_NAME_LIST;

    static {
        ArrayList arrayList = new ArrayList(1);
        COMPONENT_NAME_LIST = arrayList;
        arrayList.add(new ComponentName(FACEBOOK_PKGNAME, "com.facebook.messenger.intents.SecureIntentHandlerActivity"));
        COMPONENT_NAME_LIST.add(new ComponentName(FACEBOOK_PKGNAME, "com.facebook.messenger.intents.SecureSameTaskIntentHandlerActivity"));
    }
}
