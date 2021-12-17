package com.aimline.pro.client.fixer;

import android.content.pm.ApplicationInfo;
import android.content.pm.ComponentInfo;
import android.text.TextUtils;

import com.aimline.pro.client.env.Constants;
import com.aimline.pro.server.pm.PackageSetting;

/**
 *
 */

public class ComponentFixer {

    public static String fixComponentClassName(String pkgName, String className) {
        if (className != null) {
            if (className.charAt(0) == '.') {
                return pkgName + className;
            }
            return className;
        }
        return null;
    }

    public static void fixComponentInfo(PackageSetting ps, ComponentInfo info, int userId) { // 4.2.1
        if(info != null) {
            if(TextUtils.isEmpty(info.processName)) {
                info.processName = info.packageName;
            }

            info.name = ComponentFixer.fixComponentClassName(info.packageName, info.name);
            if(info.processName == null) {
                info.processName = info.applicationInfo.processName;
            }
        }
    }

    public static void fixOutsideComponentInfo(ComponentInfo info) {
        if (info != null) {
            fixOutsideApplicationInfo(info.applicationInfo);
        }
    }

    public static void fixOutsideApplicationInfo(ApplicationInfo info) {
        if (info != null) {
            info.uid = Constants.OUTSIDE_APP_UID;
        }
    }

}
