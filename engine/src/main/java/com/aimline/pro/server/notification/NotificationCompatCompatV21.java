package com.aimline.pro.server.notification;

import android.annotation.TargetApi;
import android.app.Notification;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Parcelable;
import android.text.TextUtils;
import android.widget.RemoteViews;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.compat.NotificationChannelCompat;
import com.aimline.pro.helper.compat.ProxyFCPUriCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.Reflect;

import java.io.File;
import java.util.List;

import mirror.android.app.NotificationO;

/**
 * @author 247321543
 */
@TargetApi(Build.VERSION_CODES.LOLLIPOP)
/* package */ class NotificationCompatCompatV21 extends NotificationCompatCompatV14 {

    private static final String TAG = NotificationCompatCompatV21.class.getSimpleName();

    NotificationCompatCompatV21() {
        super();
    }

    @Override
    public boolean dealNotification(int id, Notification notification, String packageName) {
        boolean ret;
        Context appContext = getAppContext(packageName);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if(PCore.get().getTargetSdkVersion() >= android.os.Build.VERSION_CODES.O) {
                if (TextUtils.isEmpty(notification.getChannelId())) {
                    NotificationO.mChannelId.set(notification, NotificationChannelCompat.DEFAULT_ID);
                }
            }
        }

        try { // lds
            dealNotificationAfter28(notification);
        } catch (Exception e) {
            e.printStackTrace();
            PClient.get().getCrashHandler().handle(e);
        }

        try { // lds
            ret = resolveRemoteViews(appContext, id, packageName, notification);
            if (notification.publicVersion != null) {
                return (ret) || (resolveRemoteViews(appContext, id, packageName, notification.publicVersion));
            }
        } catch (Exception e) {
            e.printStackTrace();
            PClient.get().getCrashHandler().handle(e);
            return false;
        }

        return (ret) || !true; // 4.0.2
    }

    private void dealNotificationAfter28(Notification notification) {
        if (Build.VERSION.SDK_INT < 28) {
            return;
        }
        Class getNotificationStyle_clz = (Class) Reflect.on(notification).call("getNotificationStyle").get();
        if (getNotificationStyle_clz != null && (getNotificationStyle_clz.equals(Notification.MessagingStyle.class))) {
            Bundle extras = notification.extras;
            if (extras == null) {
                return;
            }

            setMessagingStyle(notification, extras.getParcelableArray("android.messages"));
            setMessagingStyle(notification, notification.extras.getParcelableArray("android.messages.historic"));
        }
    }

    @TargetApi(24)
    private void setMessagingStyle(Notification notification, Parcelable[] parcelableList) {
        if (notification != null && parcelableList != null) {
            List<Notification.MessagingStyle.Message> v1 = (List) Reflect.on(Notification.MessagingStyle.Message.class)
                    .call("getMessagesFromBundleArray", new Object[]{parcelableList}).get();
            if (!ArrayUtils.isEmpty(parcelableList)) {
                for (Notification.MessagingStyle.Message message : v1) {
                    message.setData(message.getDataMimeType(), ProxyFCPUriCompat.get().wrapperUri(message.getDataUri()));
                }
            }

            notification.extras.putParcelableArray("android.messages",
                    ((Parcelable[]) Reflect.on(Notification.MessagingStyle.Message.class).call("getBundleArrayForMessages", v1).get()));
        }
    }

    private PackageInfo getOutSidePackageInfo(String packageName){
        try {
            return  PCore.get().getUnHookPackageManager().getPackageInfo(packageName, PackageManager.GET_SHARED_LIBRARY_FILES);
        } catch (Throwable e) {
            return null;
        }
    }

    private boolean resolveRemoteViews(Context appContext,int id, String packageName, Notification notification) {
        if (notification == null) {
            return false;
        }
        ApplicationInfo host = getHostContext().getApplicationInfo();
        PackageInfo outside = getOutSidePackageInfo(packageName);
        PackageInfo inside = VPackageManager.get().getPackageInfo(packageName,
                PackageManager.GET_SHARED_LIBRARY_FILES, 0);

        //check outside and inside's version
        boolean isInstalled = outside != null && outside.versionCode == inside.versionCode;

        //Fix RemoteViews
        getNotificationFixer().fixNotificationRemoteViews(appContext, notification);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getNotificationFixer().fixIcon(notification.getSmallIcon(), appContext, isInstalled);
            getNotificationFixer().fixIcon(notification.getLargeIcon(), appContext, isInstalled);
        } else {
            getNotificationFixer().fixIconImage(appContext.getResources(), notification.contentView, false, notification);
        }
        notification.icon = host.icon;

        //fix apk path
        ApplicationInfo proxyApplicationInfo;
        if(isInstalled){
            proxyApplicationInfo = outside.applicationInfo;
        } else {
            ApplicationInfo applicationInfo = inside.applicationInfo;
            if (SpecialComponentList.isWhatsAppOrDoc(packageName)) { // 4.0.2
                String path = PCore.get().getWhatsAppPath() + packageName + ".apk";
                if (new File(path).exists()) {
                    applicationInfo.sourceDir = path;
                    applicationInfo.publicSourceDir = path;
                } else {
                    return false;
                }
            }
            proxyApplicationInfo = applicationInfo;
        }
        proxyApplicationInfo.targetSdkVersion = 22;
        fixApplicationInfo(notification.tickerView, proxyApplicationInfo);
        fixApplicationInfo(notification.contentView, proxyApplicationInfo);
        fixApplicationInfo(notification.bigContentView, proxyApplicationInfo);
        fixApplicationInfo(notification.headsUpContentView, proxyApplicationInfo);
        Bundle bundle = Reflect.on(notification).get("extras");
        if (bundle != null) {
            bundle.putParcelable(EXTRA_BUILDER_APPLICATION_INFO, proxyApplicationInfo);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && !isInstalled) {
            remakeRemoteViews(id, notification, appContext);
        }
        return true;
    }

    private ApplicationInfo getApplicationInfo(Notification notification) {
        ApplicationInfo ai = getApplicationInfo(notification.tickerView);
        if (ai != null) {
            return ai;
        }
        ai = getApplicationInfo(notification.contentView);
        if (ai != null) {
            return ai;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            ai = getApplicationInfo(notification.bigContentView);
            if (ai != null) {
                return ai;
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ai = getApplicationInfo(notification.headsUpContentView);
            if (ai != null) {
                return ai;
            }
        }
        return null;
    }

    private ApplicationInfo getApplicationInfo(RemoteViews remoteViews) {
        if (remoteViews != null) {
            return mirror.android.widget.RemoteViews.mApplication.get(remoteViews);
        }
        return null;
    }

    private void fixApplicationInfo(RemoteViews remoteViews, ApplicationInfo ai) {
        if (remoteViews != null) {
            mirror.android.widget.RemoteViews.mApplication.set(remoteViews, ai);
        }
    }
}
