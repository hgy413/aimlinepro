package com.aimline.pro.client.hook.proxies.content;


import android.content.ContentResolver;
import android.content.pm.ProviderInfo;
import android.database.IContentObserver;
import android.net.Uri;
import android.os.Build;

import com.aimline.pro.client.ipc.VContentManager;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.Keep;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.server.content.VContentService;

import java.lang.reflect.Method;

/**
 *
 */
@Keep
public class MethodProxies {

    private static boolean isAppUri(Uri uri) {
        ProviderInfo info = VPackageManager.get().resolveContentProvider(uri.getAuthority(), 0, VUserHandle.myUserId());
        return info != null;
    }

    public static Object registerContentObserver(Object who, Method method, Object[] args) throws Throwable {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (args.length >= 5) {
                args[4] = Build.VERSION_CODES.LOLLIPOP_MR1;
            }
        }
        Uri uri = (Uri) args[0];
        boolean notifyForDescendents = (boolean) args[1];
        IContentObserver observer = (IContentObserver) args[2];
        if (isAppUri(uri)) {
            VContentService.get().registerContentObserver(uri, notifyForDescendents, observer, VUserHandle.myUserId()); // lds
            return 0;
        } else {
            return method.invoke(who, args);
        }
    }

    public static Object unregisterContentObserver(Object who, Method method, Object[] args) throws Throwable {
        IContentObserver observer = (IContentObserver) args[0];
        VContentService.get().unregisterContentObserver(observer);
        return method.invoke(who, args);
    }

    public static Object setSyncAutomaticallyAsUser(Object who, Method method, Object[] args) {
        try {
            return method.invoke(who, args);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static Object setIsSyncable(Object who, Method method, Object[] args) {
        try {
            return method.invoke(who, args);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static Object notifyChange(Object who, Method method, Object[] args) throws Throwable {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (args.length >= 6) {
                args[5] = Build.VERSION_CODES.LOLLIPOP_MR1;
            }
        }

        // lds
        int index;
        if (Build.VERSION.SDK_INT >= 30 || BuildCompat.isSpcialR()) {
            index = ArrayUtils.indexOfObject(args, Uri[].class, 0);
        } else {
            index = ArrayUtils.indexOfObject(args, Uri.class, 0);
        }

        Uri[] uris = new Uri[]{null};
        if ((args[index] instanceof Uri[])) {
            uris = (Uri[]) args[index];
        } else if (args[index] instanceof Uri) {
            uris[0] = (Uri) args[index];
        }
        if (uris.length <= 0) {
            return method.invoke(who, args);
        }

        Uri uri = uris[0];
        if (uri != null && isAppUri(uri)) {
            IContentObserver observer = (IContentObserver) args[1];
            boolean observerWantsSelfNotifications = (boolean) args[2];
            boolean syncToNetwork;
            if (args[3] instanceof Integer) {
                int flags = (int) args[3];
                syncToNetwork = (flags & ContentResolver.NOTIFY_SYNC_TO_NETWORK) != 0;
            } else {
                syncToNetwork = (boolean) args[3];
            }
            VContentManager.get().notifyChange(uri, observer, observerWantsSelfNotifications, syncToNetwork, VUserHandle.myUserId());
            return 0;
        }
        return method.invoke(who, args);
    }
}
