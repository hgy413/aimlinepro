package com.lody.virtual.server.interfaces;

import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

import com.lody.virtual.remote.InstallResult;
import com.lody.virtual.remote.InstalledAppInfo;
import com.lody.virtual.server.interfaces.IPackageObserver;
import com.lody.virtual.server.interfaces.IAppRequestListener;
import com.lody.virtual.server.pm.PackageSetting;

import android.os.ResultReceiver;

import java.util.List;

/**
 *
 */
interface IAppManager{

    int[] getPackageInstalledUsers(String packageName);

    void scanApps();

    void addVisibleOutsidePackage(String pkg);

    void removeVisibleOutsidePackage(String pkg);

    boolean isOutsidePackageVisible(String pkg);

    int getUidForSharedUser(in String sharedUserName);

    InstalledAppInfo getInstalledAppInfo(String pkg, int flags);

    oneway void installPackage(String path, in int options, in ResultReceiver receiver);

    void requestCopyPackage32(String packageName);

    boolean isPackageLaunched(int userId, String packageName);

    void setPackageHidden(int userId, String packageName, boolean hidden);

    boolean installPackageAsUser(int userId, String packageName);

    boolean uninstallPackageAsUser(String packageName, int userId);

    boolean uninstallPackage(String packageName);

    List<InstalledAppInfo> getInstalledApps(int flags);

    List<InstalledAppInfo> getInstalledAppsAsUser(int userId, int flags);

    int getInstalledAppCount();

    boolean isAppInstalled(String packageName);

    boolean isAppInstalledAsUser(int userId, String packageName);

    void registerObserver(in IPackageObserver observer);

    void unregisterObserver(in IPackageObserver observer);

    boolean isRun32BitPlugin(String packageName);

    boolean isIORelocateWork();

    boolean cleanPackageData(in String pkg, int userId);

    void setAppRequestListener(IAppRequestListener listener);  // todo ludashi新增
    void sendBroadcast(String action, String extraName, String extraValue, boolean is32BitPlugin); // todo ludashi新增
    PackageSetting getPkgSetting(String packageName);// todo ludashi新增
    void clearAppRequestListener(); // todo ludashi新增
    IAppRequestListener getAppRequestListener(); // todo ludashi新增
    boolean isVPkgEnable(String packageName);// todo ludashi新增
}
