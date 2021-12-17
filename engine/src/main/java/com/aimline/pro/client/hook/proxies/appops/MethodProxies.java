package com.aimline.pro.client.hook.proxies.appops;

import android.annotation.TargetApi;
import android.app.SyncNotedAppOp;
import android.app.AppOpsManager;
import android.os.Build;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.helper.Keep;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;


import java.lang.reflect.Method;

import mirror.android.content.AttributionSource;

/**
 *
 */
@TargetApi(Build.VERSION_CODES.KITKAT)
@Keep
public class MethodProxies {

    private static void replaceUidAndPackage(Object[] args, int pkgIndex) {
        args[pkgIndex] = PCore.get().getHostPkg();
        int uidIndex = pkgIndex - 1;
        if (args[pkgIndex - 1] instanceof Integer) {
            args[uidIndex] = PCore.get().myUid();
        }
    }

    public static Object checkAudioOperation(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 3);
        return method.invoke(who, args);
    }

    public static Object checkOperation(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 2);
        return method.invoke(who, args);
    }

    public static Object checkPackage(Object who, Method method, Object[] args) throws Throwable {
        String pkg = (String) args[1];
        if (GmsSupport.isGoogleAppOrService(pkg)) {
            return AppOpsManager.MODE_ALLOWED;
        }
        replaceUidAndPackage(args, 1);
        return method.invoke(who, args);
    }


    public static Object getOpsForPackage(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 1);
        return method.invoke(who, args);
    }

    public static Object getPackagesForOps(Object who, Method method, Object[] args) throws Throwable {
        return method.invoke(who, args);
    }

    public static Object noteOperation(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 2);
        try {
            return method.invoke(who, args);
        } catch (Throwable ignore) {
            return null;
        }
    }

    public static Object noteProxyOperation(Object who, Method method, Object[] args) throws Throwable {
        if (BuildCompat.isS()) { // 4.1.2
            int index = ArrayUtils.indexOfLast(args, AttributionSource.TYPE, 0);
            return index < 0 ? 0 : new SyncNotedAppOp(0, AttributionSource.getAttributionTag(args[index]));
        }
        return 0;
    }

    public static Object resetAllModes(Object who, Method method, Object[] args) throws Throwable {
        // force userId to 0
        args[0] = 0;
        args[1] = PCore.get().getHostPkg();
        return method.invoke(who, args);
    }

    public static Object startOperation(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 3);
        return method.invoke(who, args);
    }

    public static Object finishOperation(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 3);
        return method.invoke(who, args);
    }

    //Android Q
    public static Object checkOperationRaw(Object who, Method method, Object[] args) throws Throwable {
        replaceUidAndPackage(args, 2);
        return method.invoke(who, args);
    }

}
