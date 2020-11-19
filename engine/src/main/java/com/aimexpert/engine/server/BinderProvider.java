package com.aimexpert.engine.server;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.ipc.ServiceManagerNative;
import com.aimexpert.engine.client.stub.KeepAliveService;
import com.aimexpert.engine.helper.compat.BundleCompat;
import com.aimexpert.engine.helper.compat.NotificationChannelCompat;
import com.aimexpert.engine.server.accounts.VAccountManagerService;
import com.aimexpert.engine.server.am.VActivityManagerService;
import com.aimexpert.engine.server.content.VContentService;
import com.aimexpert.engine.server.device.VDeviceManagerService;
import com.aimexpert.engine.server.interfaces.IServiceFetcher;
import com.aimexpert.engine.server.job.VJobSchedulerService;
import com.aimexpert.engine.server.location.VirtualLocationService;
import com.aimexpert.engine.server.notification.VNotificationManagerService;
import com.aimexpert.engine.server.pm.VAppManagerService;
import com.aimexpert.engine.server.pm.VPackageManagerService;
import com.aimexpert.engine.server.pm.VUserManagerService;
import com.aimexpert.engine.server.vs.VirtualStorageService;

/**
 *
 */
public final class BinderProvider extends ContentProvider {

    private final ServiceFetcher mServiceFetcher = new ServiceFetcher();
    private static boolean sInitialized = false;

    @Override
    public boolean onCreate() {
        return init();
    }

    public static boolean isInitialized() {
        return sInitialized;
    }

    private boolean init() {
        if (sInitialized) {
            return false;
        }
        Context context = getContext();
        if (context != null) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                NotificationChannelCompat
                        .checkOrCreateChannel(context, NotificationChannelCompat.DAEMON_ID, "daemon");
                NotificationChannelCompat
                        .checkOrCreateChannel(context, NotificationChannelCompat.DEFAULT_ID, "default");
            }
            if (ACore.getConfig().isAllowServiceStartKeepAlive()) {
                try {
                    context.startService(new Intent(context, KeepAliveService.class));
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }

        if (!ACore.get().isStartup()) {
            return false;
        }
        VPackageManagerService.systemReady();
        addService(ServiceManagerNative.PACKAGE, VPackageManagerService.get());
        addService(ServiceManagerNative.ACTIVITY, VActivityManagerService.get());
        addService(ServiceManagerNative.USER, VUserManagerService.get());
        VAppManagerService.systemReady();
        addService(ServiceManagerNative.APP, VAppManagerService.get());
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            addService(ServiceManagerNative.JOB, VJobSchedulerService.get());
        }
        VNotificationManagerService.systemReady(context);
        addService(ServiceManagerNative.NOTIFICATION, VNotificationManagerService.get());
        VAppManagerService.get().scanApps();
        VAccountManagerService.systemReady();
        VContentService.systemReady();
        addService(ServiceManagerNative.ACCOUNT, VAccountManagerService.get());
        addService(ServiceManagerNative.CONTENT, VContentService.get());
        addService(ServiceManagerNative.VS, VirtualStorageService.get());
        addService(ServiceManagerNative.DEVICE, VDeviceManagerService.get());
        addService(ServiceManagerNative.VIRTUAL_LOC, VirtualLocationService.get());
        sInitialized = true;
        return true;
    }

    private void addService(String name, IBinder service) {
        ServiceCache.addService(name, service);
    }

    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (!sInitialized) {
            init();
        }
        if ("@".equals(method)) {
            Bundle bundle = new Bundle();
            BundleCompat.putBinder(bundle, "_VA_|_binder_", mServiceFetcher);
            return bundle;
        } else if ("_VA_|_invoke_".equals(method)) {
            if (ACore.get().isVirtualEngineCallbackEmpty()) {
                ACore.get().setInitBundle(extras);
                return null;
            }
            return ACore.get().getVirtualEngineCallback().invokeFromAnyWhere(extras);
        }
        return null;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }

    private class ServiceFetcher extends IServiceFetcher.Stub {
        @Override
        public IBinder getService(String name) throws RemoteException {
            if (name != null) {
                return ServiceCache.getService(name);
            }
            return null;
        }

        @Override
        public void addService(String name, IBinder service) throws RemoteException {
            if (name != null && service != null) {
                ServiceCache.addService(name, service);
            }
        }

        @Override
        public void removeService(String name) throws RemoteException {
            if (name != null) {
                ServiceCache.removeService(name);
            }
        }
    }
}
