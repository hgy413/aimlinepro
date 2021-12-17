package com.aimline.pro.server.interfaces;

import android.os.ParcelFileDescriptor;


import com.aimline.pro.remote.InstallResult;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.server.interfaces.IPackageObserver;
import com.aimline.pro.server.interfaces.IAppRequestListener;
import com.aimline.pro.server.pm.PackageSetting;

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

    oneway void installPackage(int userId, String path, in int options, String packageName, in ResultReceiver receiver);

    void requestCopyPackage32(String packageName);

    boolean isPackageLaunched(int userId, String packageName);

    void setPackageHidden(int userId, String packageName, boolean hidden);

    boolean installPackageAsUser(int userId, String packageName);

    boolean uninstallPackageAsUser(String packageName, int userId);

    boolean uninstallPackage(String packageName, int userId); // 4.0.2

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

    void setAppRequestListener(IAppRequestListener listener);  // lds

    void sendBroadcast(String action, String extraName, String extraValue, boolean is32BitPlugin);  // lds

    void clearAppRequestListener();  // lds

    PackageSetting getPkgSetting(String packageName);  // lds

    IAppRequestListener getAppRequestListener(); // lds

    boolean isVPkgEnable(String packageName);  // lds

    boolean setGoogleToolsState(int state); // 4.0.2

    int getGoogleToolsState(); // 4.0.2


    boolean setInstallGoogleToolsMode(int state); // 4.1.2

    int getInstallGoogleToolsMod(); // 4.1.2

    boolean hasObbFile(String packageName, int userId); // 4.1.2
}
