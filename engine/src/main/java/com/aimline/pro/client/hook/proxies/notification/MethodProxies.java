package com.aimline.pro.client.hook.proxies.notification;

import android.app.Notification;
import android.os.Build;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.client.ipc.VNotificationManager;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.NotificationChannelCompat;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

/**
 *
 */

@SuppressWarnings("unused")
class MethodProxies {

    static class EnqueueNotification extends MethodProxy {

        @Override
        public String getMethodName() {
            return "enqueueNotification";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            if (getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }
            int notificationIndex = ArrayUtils.indexOfFirst(args, Notification.class);
            int idIndex = ArrayUtils.indexOfFirst(args, Integer.class);
            int id = (int) args[idIndex];
            id = VNotificationManager.get().dealNotificationId(id, pkg, null, getAppUserId());
            args[idIndex] = id;
            Notification notification = (Notification) args[notificationIndex];
            if (!VNotificationManager.get().dealNotification(id, notification, pkg)) {
                return 0;
            }
            VNotificationManager.get().addNotification(id, null, pkg, getAppUserId());
            args[0] = getHostPkg();
            return method.invoke(who, args);
        }
    }

    /* package */ static class EnqueueNotificationWithTag extends MethodProxy {

        @Override
        public String getMethodName() {
            return "enqueueNotificationWithTag";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            if (getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }
            int notificationIndex = ArrayUtils.indexOfFirst(args, Notification.class);
            int idIndex = ArrayUtils.indexOfFirst(args, Integer.class);
            int tagIndex = (Build.VERSION.SDK_INT >= 18 ? 2 : 1);
            int id = (int) args[idIndex];
            if (SpecialComponentList.isWhatsAppMapContains(pkg, id)) { // lds
                return (int) 0;
            }
            String tag = (String) args[tagIndex];

            id = VNotificationManager.get().dealNotificationId(id, pkg, tag, getAppUserId());
            tag = VNotificationManager.get().dealNotificationTag(id, pkg, tag, getAppUserId());
            args[idIndex] = id;
            args[tagIndex] = tag;
            //key(tag,id)
            Notification notification = (Notification) args[notificationIndex];
            if (!VNotificationManager.get().dealNotification(id, notification, pkg)) {
                return 0;
            }
            VNotificationManager.get().addNotification(id, tag, pkg, getAppUserId());
            args[0] = getHostPkg();
            if (Build.VERSION.SDK_INT >= 18 && args[1] instanceof String) {
                args[1] = getHostPkg();
            }
            return method.invoke(who, args);
        }
    }

    /* package */ static class EnqueueNotificationWithTagPriority extends EnqueueNotificationWithTag {

        @Override
        public String getMethodName() {
            return "enqueueNotificationWithTagPriority";
        }
    }

    /* package */ static class CancelNotificationWithTag extends MethodProxy {

        @Override
        public String getMethodName() {
            return "cancelNotificationWithTag";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            // 4.1.2
            String pkg = MethodParameterUtils.replaceFirstAppPkg(args);
            int v2 = 1;
            if (BuildCompat.isS()) {
                args[1] = PCore.get().getHostPkg();
            }

            int v3 = 2;
            if (BuildCompat.isR()) {
                v2 = 2;
            }

            int v4 = 3;
            int v1 = BuildCompat.isR() ? 3 : 2;
            if (Build.VERSION.SDK_INT < 30) {
                v4 = v1;
                v3 = v2;
            }

            if (MethodProxy.getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }

            String tag = (String) args[v3];
            int v2_1 = VNotificationManager.get().dealNotificationId(((Integer) args[v4]).intValue(), pkg, tag, MethodProxy.getAppUserId());
            args[v3] = VNotificationManager.get().dealNotificationTag(v2_1, pkg, tag, MethodProxy.getAppUserId());
            args[v4] = (int) v2_1;
            return method.invoke(who, args);
        }
    }

    // lds
    static class DeleteNotificationChannel extends MethodProxy {
        @Override
        public Object call(Object who, Method method, Object[] args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            try {
                return args.length < 2 || !(args[1] instanceof String) ||
                        !NotificationChannelCompat.DAEMON_ID.equals(
                                args[1]) ? method.invoke(who, args) : null;
            } catch (Throwable ignore) {
                return 0;
            }
        }

        @Override
        public String getMethodName() {
            return "deleteNotificationChannel";
        }
    }

    /**
     *
     */
    /* package */ static class CancelAllNotifications extends MethodProxy {

        @Override
        public String getMethodName() {
            return "cancelAllNotifications";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = MethodParameterUtils.replaceFirstAppPkg(args);
            if (PCore.get().isAppInstalled(pkg)) {
                VNotificationManager.get().cancelAllNotification(pkg, getAppUserId());
                return 0;
            }
            return method.invoke(who, args);
        }
    }

    static class AreNotificationsEnabledForPackage extends MethodProxy {
        @Override
        public String getMethodName() {
            return "areNotificationsEnabledForPackage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            if (getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }
            return VNotificationManager.get().areNotificationsEnabledForPackage(pkg, getAppUserId());
        }
    }

    static class SetNotificationsEnabledForPackage extends MethodProxy {
        @Override
        public String getMethodName() {
            return "setNotificationsEnabledForPackage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            if (getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }
            int enableIndex = ArrayUtils.indexOfFirst(args, Boolean.class);
            boolean enable = (boolean) args[enableIndex];
            VNotificationManager.get().setNotificationsEnabledForPackage(pkg, enable, getAppUserId());
            return 0;
        }
    }

    static class GetAppActiveNotifications  extends MethodProxy{
        @Override
        public String getMethodName() {
            return "getAppActiveNotifications";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            args[0] = getHostPkg();
            if (args.length > 1) {
                args[1] = 0;
            }
            return method.invoke(who, args);
        }
    }
}
