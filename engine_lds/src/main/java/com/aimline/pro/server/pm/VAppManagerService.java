package com.aimline.pro.server.pm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.os.ResultReceiver;
import android.text.TextUtils;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.R;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.ArtDexOptimizer;
import com.aimline.pro.helper.collection.IntArray;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.NativeLibraryHelperCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.Singleton;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.os.VUserInfo;
import com.aimline.pro.os.VUserManager;
import com.aimline.pro.remote.InstallOptions;
import com.aimline.pro.remote.InstallResult;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.server.accounts.VAccountManagerService;
import com.aimline.pro.server.am.BroadcastSystem;
import com.aimline.pro.server.am.UidSystem;
import com.aimline.pro.server.am.VActivityManagerService;
import com.aimline.pro.server.bit32.V32BitPluginHelper;
import com.aimline.pro.server.interfaces.IAppManager;
import com.aimline.pro.server.interfaces.IAppRequestListener;
import com.aimline.pro.server.interfaces.IPackageObserver;
import com.aimline.pro.server.notification.VNotificationManagerService;
import com.aimline.pro.server.pm.parser.PackageParserEx;
import com.aimline.pro.server.pm.parser.VPackage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_COPY_APK;
import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK;


/**
 *
 */
public class VAppManagerService extends IAppManager.Stub {

    private static final String TAG = VAppManagerService.class.getSimpleName();
    private static final Singleton<VAppManagerService> sService = new Singleton<VAppManagerService>() {
        @Override
        protected VAppManagerService create() {
            return new VAppManagerService();
        }
    };
    private final UidSystem mUidSystem = new UidSystem();
    private final PackagePersistenceLayer mPersistenceLayer = new PackagePersistenceLayer(this);
    private final Set<String> mVisibleOutsidePackages = new HashSet<>();
    private boolean mBooting;
    private boolean mPreInstalled;
    private RemoteCallbackList<IPackageObserver> mRemoteCallbackList = new RemoteCallbackList<>();
    private IAppRequestListener mAppRequestListener;
    private BroadcastReceiver appEventReciever = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (mBooting) {
                return;
            }
            PendingResult result = goAsync();
            String action = intent.getAction();
            if (action == null) {
                return;
            }
            Uri data = intent.getData();
            if (data == null) {
                return;
            }
            String pkg = data.getSchemeSpecificPart();
            if (pkg == null) {
                return;
            }
            PackageSetting ps = PackageCacheManager.getSetting(pkg);
            if (ps == null || ps.appMode != InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK) {
                return;
            }
            VActivityManagerService.get().killAppByPkg(pkg, VUserHandle.USER_ALL);
            if (action.equals(Intent.ACTION_PACKAGE_REPLACED)) {
                ApplicationInfo outInfo = null;
                try {
                    outInfo = PCore.getPM().getApplicationInfo(pkg, 0);
                } catch (PackageManager.NameNotFoundException e) {
                    e.printStackTrace();
                }
                if (outInfo == null) {
                    return;
                }
                InstallResult res = installPackage(outInfo.publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.FORCE_UPDATE, false, false); // todo ludashi modify
                VLog.e(TAG, "Update package %s %s", res.packageName, res.isSuccess ? "success" : "failed");
            } else if (action.equals(Intent.ACTION_PACKAGE_REMOVED)) {
                if (intent.getBooleanExtra(Intent.EXTRA_DATA_REMOVED, false)) {
                    VLog.e(TAG, "Removing package %s...", ps.packageName);
                    uninstallPackageFully(ps, true);
                }
            }
            result.finish();
        }
    };


    public static VAppManagerService get() {
        return sService.get();
    }

    public static void systemReady() {
        VEnvironment.systemReady();
        if (!BuildCompat.isPie()) {
            get().extractRequiredFrameworks();
        }
        get().startup();
    }

    private void startup() {
        mVisibleOutsidePackages.add("com.android.providers.downloads");
        mUidSystem.initUidList();
        // lds
//        IntentFilter filter = new IntentFilter();
//        filter.addAction(Intent.ACTION_PACKAGE_REPLACED);
//        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
//        filter.addDataScheme("package");
//        VirtualCore.get().getContext().registerReceiver(appEventReciever, filter);
    }

    public boolean isBooting() {
        return mBooting;
    }

    private void extractRequiredFrameworks() {
        for (String framework : StubManifest.REQUIRED_FRAMEWORK) {
            File zipFile = VEnvironment.getFrameworkFile(framework);
            File odexFile = VEnvironment.getOptimizedFrameworkFile(framework);
            if (!odexFile.exists()) { // lds
                if (VirtualRuntime.is64bit()) {
                    OatHelper.extractFrameworkFor64Bit(framework, zipFile, odexFile);
                } else {
                    OatHelper.extractFrameworkFor32Bit(framework, zipFile, odexFile);
                }
            }
        }
    }

    @Override
    public void scanApps() {
        if (mBooting) {
            return;
        }
        synchronized (this) {
            mBooting = true;
            mPersistenceLayer.read();
            if (mPersistenceLayer.changed) {
                mPersistenceLayer.changed = false;
                mPersistenceLayer.save();
                VLog.w(TAG, "Package PersistenceLayer updated.");
            }
            // lds
            mBooting = false;
        }
    }

    private void cleanUpResidualFiles(PackageSetting ps) {
        VLog.e(TAG, "cleanup residual files for : %s", ps.packageName);
        uninstallPackageFully(ps, false);
    }


    public void onUserCreated(VUserInfo userInfo) {
        VEnvironment.getUserDataDirectory(userInfo.id).mkdirs();
    }


    synchronized boolean loadPackage(PackageSetting setting) {
        synchronized (this) { // lds
            if (!loadPackageInnerLocked(setting)) {
               killAndRemove(setting.packageName);
                return false;
            }
            return true;
        }
    }

    private boolean loadPackageInnerLocked(PackageSetting ps) {
        boolean modeUseOutsideApk = ps.appMode == InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK;
        if (modeUseOutsideApk) {
            if (!PCore.get().isOutsideInstalled(ps.packageName)) {
                return false;
            }
        }
        File cacheFile = VEnvironment.getPackageCacheFile(ps.packageName);
        VPackage pkg = null;
        try {
            pkg = PackageParserEx.readPackageCache(ps.packageName);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (pkg == null || pkg.packageName == null) {
            return false;
        }
        VEnvironment.chmodPackageDictionary(cacheFile);
        PackageCacheManager.put(pkg, ps);
        if (modeUseOutsideApk && GmsSupport.isGoogleAppOrService(pkg.packageName)) { // lds
            try {
                PackageInfo outInfo = PCore.get().getUnHookPackageManager().getPackageInfo(ps.packageName, 0);
                if (pkg.mVersionCode != outInfo.versionCode) {
                    VLog.d(TAG, "app (" + ps.packageName + ") has changed version, update it.");
                    installPackage(outInfo.applicationInfo.publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.FORCE_UPDATE, false, false); // todo ludashi modify
                }
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
                return false;
            }

        }
        BroadcastSystem.getInstance().addReceiverArrayMap(pkg); // lds
        return true;
    }

    @Override
    public boolean isOutsidePackageVisible(String pkg) {
        return pkg != null && mVisibleOutsidePackages.contains(pkg);
    }

    @Override
    public int getUidForSharedUser(String sharedUserName) {
        if (sharedUserName == null) {
            return -1;
        }
        return mUidSystem.getUid(sharedUserName);
    }

    @Override
    public void addVisibleOutsidePackage(String pkg) {
        if (pkg != null) {
            mVisibleOutsidePackages.add(pkg);
        }
    }

    @Override
    public void removeVisibleOutsidePackage(String pkg) {
        if (pkg != null) {
            mVisibleOutsidePackages.remove(pkg);
        }
    }

    @Override
    public void installPackage(String path, int options, ResultReceiver receiver) {
        InstallResult res;
        synchronized (this) {
            this.preInstallSpecialPkg(); // lds
            res = this.installPackage(path, options, true, true); // lds
        }
        if (receiver != null) {
            android.os.Bundle data = new Bundle();
            data.putParcelable("result", res);
            receiver.send(0, data);
        }
    }

    // lds
    public void preInstallSpecialPkg() {
        if (!this.mPreInstalled) {
            for (String pkgName : SpecialComponentList.getPreInstallPackages()) {
                if (!isAppInstalled(pkgName)) {
                    try {
                        installPackage(PCore.get().getUnHookPackageManager().getApplicationInfo(pkgName, 0).publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK, false, false);
                    } catch (PackageManager.NameNotFoundException unused) {
                    }
                }
            }
            this.mPreInstalled = true;
            PrivilegeAppOptimizer.get().performOptimizeAllApps();
        }
    }

    @Override
    public void requestCopyPackage32(String packageName) {
        /* Lock VAMS avoid two process invoke this method Simultaneously. */
        synchronized (VActivityManagerService.get()) {
            PackageSetting ps = PackageCacheManager.getSetting(packageName);
            if (ps != null && ps.appMode == MODE_APP_USE_OUTSIDE_APK) {
                V32BitPluginHelper.copyPackage32(ps.getApkPath(false), packageName);
            }
        }
    }

    public InstallResult installPackage(String path, int options, boolean isNotify) { // lds
        synchronized (this) {
            return installPackage(path, options, isNotify, false);
        }
    }

    // lds
    private void killAndRemove(String pkgName) {
        if (TextUtils.isEmpty(pkgName)) {
            return;
        }

        BroadcastSystem.getInstance().removeBroadcastDataAndUnregister(pkgName);
        VActivityManagerService.get().killAppByPkg(pkgName,  VUserHandle.USER_ALL);
        PackageCacheManager.remove(pkgName);
    }

    // lds
    private InstallResult installPackage(String path, int options, boolean isNotify, boolean isResever) {
        long installTime = System.currentTimeMillis();
        if (path == null) {
            return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.please_provide_apk_file_path));
        }

        File packageFile = new File(path);
        if (!packageFile.exists() || !packageFile.isFile()) {
            return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.apk_file_does_not_exists_please_provide_valid_file_path));
        }

        VPackage pkg = null;// package info parsed form apk file
        try {
            pkg = PackageParserEx.parsePackage(packageFile);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (pkg == null || pkg.packageName == null) {
            return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.broken_apk_file_please_select_another_apk_file));
        }
        InstallResult res = new InstallResult();
        res.packageName = pkg.packageName;

        // PackageCache holds all packages, try to check if we need to update.
        VPackage existOne = PackageCacheManager.get(pkg.packageName);
        PackageSetting ps = existOne != null ? (PackageSetting) existOne.mExtras : new PackageSetting();
        if (existOne != null) {
            if ((options & InstallOptions.IGNORE_NEW_VERSION) != 0) { // IGNORE_NEW_VERSION = 16
                res.isUpdate = true;
                return res;
            }
            if (!this.isAllowedUpdate(existOne, pkg, options)) {
                return InstallResult.makeFailure("Not allowed to update the package.");
            }
            res.isUpdate = true;
            killAndRemove(pkg.packageName);
        }

        boolean useSourceLocationApk = (options & InstallOptions.USE_SOURCE_LOCATIONAPK) == 0 ? false : true;
        Set<String> abiList = null;
        if (useSourceLocationApk) {
            abiList = NativeLibraryHelperCompat.getPrimaryCpuAbi(pkg.packageName);
        } else {
            abiList = NativeLibraryHelperCompat.getSupportAbiList(packageFile.getPath());
        }

        boolean support64bit = false;
        if (!abiList.isEmpty() && !NativeLibraryHelperCompat.contain64bitAbi(abiList)) {
            support64bit = false;
        } else {
            support64bit = true;
        }
        if (GmsSupport.VENDING_PKG.equals(pkg.packageName)) {
            support64bit = true;
        }
        ps.is32Bit = (VirtualRuntime.is64bit()) && !support64bit;
        if (!ps.is32Bit) {
            NativeLibraryHelperCompat.copyNativeBinaries(packageFile, VEnvironment.getAppLibDirectory(pkg.packageName));
        }
        if (ps.is32Bit || !VirtualRuntime.is64bit()) {
            ps.flag = PackageSetting.FLAG_RUN_32BIT;
        } else {
            ps.flag = PackageSetting.FLAG_RUN_64BIT;
        }

        if (!useSourceLocationApk) {
            File privatePackageFile = VEnvironment.getPackageResourcePath(pkg.packageName);
            try {
                FileUtils.copyFile(packageFile, privatePackageFile);
            } catch (IOException e) {
                //noinspection ResultOfMethodCallIgnored
                privatePackageFile.delete();
                return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.unable_to_copy_package_file));
            }
            packageFile = privatePackageFile;
            VEnvironment.chmodPackageDictionary(packageFile);
        }

        if (ps.is32Bit && !useSourceLocationApk) {
            V32BitPluginHelper.copyPackage32(packageFile.getPath(), pkg.packageName);
        }
        ps.appMode = useSourceLocationApk ? MODE_APP_USE_OUTSIDE_APK : MODE_APP_COPY_APK;
        ps.packageName = pkg.packageName;
        ps.appId = VUserHandle.getAppId(mUidSystem.getOrCreateUid(pkg));
        if (res.isUpdate) {
            ps.lastUpdateTime = installTime;
        } else {
            ps.firstInstallTime = installTime;
            ps.lastUpdateTime = installTime;
            for (int userId : VUserManagerService.get().getUserIds()) {
                boolean installed = userId == 0;
                ps.setUserState(userId, false/*launched*/, false/*hidden*/, installed);
            }
        }
        PackageParserEx.savePackageCache(pkg);
        PackageCacheManager.put(pkg, ps);
        mPersistenceLayer.save();
        if (!useSourceLocationApk) {
            try {
                ArtDexOptimizer.optimizeDex(packageFile.getPath(), VEnvironment.getOdexFile(ps.packageName).getPath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        BroadcastSystem.getInstance().addReceiverArrayMap(pkg);
        if (isNotify) {
            this.notifyAppInstalled(ps, -1);
        }
        if (SpecialComponentList.isSocialAppListContains(ps.packageName)) {
            GmsSupport.installGApps(0); // lds 自动安装gms
        }
        if (ps.packageName.equals(GmsSupport.GMS_PKG)) {
            writeGmsMobStoreAccount(0, ps.packageName);
        }
        res.isSuccess = true;
        return res;
    }

    private void writeGmsMobStoreAccount(int userId, String packageName) {
        File file = new File(VEnvironment.getDataUserPackageDirectory(userId, packageName),
                "files");
        File fileMobStore = new File(file, "mobstore");
        File fileShared = new File(fileMobStore, "shared");
        if (!fileShared.exists()) {
            fileShared.mkdirs();
        }

        File fileAccount = new File(fileShared, "mobstore_accounts.pb");
        if (!fileAccount.exists()) {
            writeLine(fileAccount, "hello gms");
        }
    }

    private void writeLine(File file, String line) {
        try {
            file.createNewFile();
        } catch (IOException ex) {
            //
        }
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(line);
            writer.flush();
        } catch (Throwable throwable) {
            //
        }
    }

    @Override
    public synchronized boolean installPackageAsUser(int userId, String packageName) {
        if (VUserManagerService.get().exists(userId)) {
            PackageSetting ps = PackageCacheManager.getSetting(packageName);
            if (ps != null) {
                if (!ps.isInstalled(userId)) {
                    ps.setInstalled(userId, true);
                    notifyAppInstalled(ps, userId);
                    if (ps.packageName.equals(GmsSupport.GMS_PKG)) {
                        writeGmsMobStoreAccount(userId, ps.packageName);
                    }
                    mPersistenceLayer.save();
                    return true;
                }
            }
        }
        return false;
    }

    // lds
    private boolean isAllowedUpdate(VPackage existOne, VPackage newOne, int options) {
        if ((options & InstallOptions.FORCE_UPDATE) != 0) {
            return true;
        }

        if ((options & InstallOptions.COMPARE_VERSION) != 0) {
            return existOne.mVersionCode < newOne.mVersionCode;
        }

        return (options & InstallOptions.TERMINATE_IF_EXIST) == 0 ? true : false;
    }

    @Override
    public synchronized boolean uninstallPackage(String packageName) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null) {
            uninstallPackageFully(ps, true);
            return true;
        }
        return false;
    }

    @Override
    public synchronized boolean uninstallPackageAsUser(String packageName, int userId) {
        if (!VUserManagerService.get().exists(userId)) {
            return false;
        }
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null) {
            int[] userIds = getPackageInstalledUsers(packageName);
            if (!ArrayUtils.contains(userIds, userId)) {
                return false;
            }
            if (userIds.length == 1) {
                uninstallPackageFully(ps, true);
            } else {
                // Just hidden it
                VActivityManagerService.get().killAppByPkg(packageName, userId);
                ps.setInstalled(userId, false);
                mPersistenceLayer.save();
                deletePackageDataAsUser(userId, ps);
                notifyAppUninstalled(ps, userId);
            }
            return true;
        }
        return false;
    }

    private boolean isPackageSupport32Bit(PackageSetting ps) {
        return ps.flag == PackageSetting.FLAG_RUN_32BIT
                || ps.flag == PackageSetting.FLAG_RUN_BOTH_32BIT_64BIT;
    }

    private boolean isPackageSupport64Bit(PackageSetting ps) {
        return ps.flag == PackageSetting.FLAG_RUN_64BIT
                || ps.flag == PackageSetting.FLAG_RUN_BOTH_32BIT_64BIT;
    }

    private void deletePackageDataAsUser(int userId, PackageSetting ps) {
        if (ps.is32Bit) { // lds
            V32BitPluginHelper.cleanPackageData32(userId, ps.packageName);
        } else if (userId == -1) {
            List<VUserInfo> userInfos = VUserManager.get().getUsers();
            if (userInfos != null) {
                for (VUserInfo info : userInfos) {
                    FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory(info.id, ps.packageName));
                }
            }
        } else {
            FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory(userId, ps.packageName));
        }

        VNotificationManagerService.get().cancelAllNotification(ps.packageName, userId);
        ComponentStateManager.get(userId).clear(ps.packageName); // lds
    }

    public boolean cleanPackageData(String pkg, int userId) {
        PackageSetting ps = PackageCacheManager.getSetting(pkg);
        if (ps == null) {
            return false;
        }
        VActivityManagerService.get().killAppByPkg(pkg, userId);
        deletePackageDataAsUser(userId, ps);
        //clear component state
        ComponentStateManager.get(userId).clear(pkg);
        return true;
    }

    @Override
    public void setAppRequestListener(final IAppRequestListener listener) throws RemoteException { // lds
        mAppRequestListener = listener;
        if (listener != null) {
            try {
                listener.asBinder().linkToDeath(new DeathRecipient() {
                    @Override
                    public void binderDied() {
                        listener.asBinder().unlinkToDeath(this, 0);
                        mAppRequestListener = null;
                    }
                }, 0);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    public void sendBroadcast(String action, String extraName, String extraValue, boolean is32BitPlugin) { // lds
        Intent intent = new Intent(action);
        intent.putExtra(extraName, extraValue);
        intent.putExtra("key_is32BitPlugin", is32BitPlugin);
        PCore.get().getContext().sendBroadcast(intent);
    }

    private void uninstallPackageFully(PackageSetting ps, boolean notify) {
        String packageName = ps.packageName;
        try {
            BroadcastSystem.getInstance().removeBroadcastDataAndUnregister(packageName); // lds
            VActivityManagerService.get().killAppByPkg(packageName, VUserHandle.USER_ALL);
            if (!ps.is32Bit) {
                VEnvironment.getPackageResourcePath(packageName).delete();
                FileUtils.deleteDir(VEnvironment.getDataAppPackageDirectory(packageName));
                VEnvironment.getOdexFile(packageName).delete();
                for (int id : VUserManagerService.get().getUserIds()) {
                    deletePackageDataAsUser(id, ps);
                }
            }
            if (ps.is32Bit) {
                V32BitPluginHelper.uninstallPackage32(-1, packageName);
            }
            PackageCacheManager.remove(packageName);
            File cacheFile = VEnvironment.getPackageCacheFile(packageName);
            cacheFile.delete();
            File signatureFile = VEnvironment.getSignatureFile(packageName);
            signatureFile.delete();
            this.savePersistenceData(); // lds
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (notify) {
                notifyAppUninstalled(ps, -1);
            }
        }
    }

    @Override
    public int[] getPackageInstalledUsers(String packageName) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null) {
            IntArray installedUsers = new IntArray(5);
            int[] userIds = VUserManagerService.get().getUserIds();
            for (int userId : userIds) {
                if (ps.readUserState(userId).installed) {
                    installedUsers.add(userId);
                }
            }
            return installedUsers.getAll();
        }
        return new int[0];
    }

    @Override
    public List<InstalledAppInfo> getInstalledApps(int flags) {
        List<InstalledAppInfo> infoList = new ArrayList<>(getInstalledAppCount());
        for (VPackage p : PackageCacheManager.PACKAGE_CACHE.values()) {
            PackageSetting setting = (PackageSetting) p.mExtras;
            infoList.add(setting.getAppInfo());
        }
        return infoList;
    }

    @Override
    public List<InstalledAppInfo> getInstalledAppsAsUser(int userId, int flags) {
        List<InstalledAppInfo> infoList = new ArrayList<>(getInstalledAppCount());
        for (VPackage p : PackageCacheManager.PACKAGE_CACHE.values()) {
            PackageSetting setting = (PackageSetting) p.mExtras;
            boolean visible = setting.isInstalled(userId);
            if ((flags & PCore.GET_HIDDEN_APP) == 0 && setting.isHidden(userId)) {
                visible = false;
            }
            if (visible) {
                infoList.add(setting.getAppInfo());
            }
        }
        return infoList;
    }

    @Override
    public int getInstalledAppCount() {
        return PackageCacheManager.PACKAGE_CACHE.size();
    }

    @Override
    public boolean isAppInstalled(String packageName) {
        return packageName != null && PackageCacheManager.PACKAGE_CACHE.containsKey(packageName);
    }

    @Override
    public boolean isAppInstalledAsUser(int userId, String packageName) {
        if (packageName == null || !VUserManagerService.get().exists(userId)) {
            return false;
        }
        PackageSetting setting = PackageCacheManager.getSetting(packageName);
        if (setting == null) {
            return false;
        }
        return setting.isInstalled(userId);
    }

    private void notifyAppInstalled(PackageSetting setting, int userId) {
        final String pkg = setting.packageName;
        int N = mRemoteCallbackList.beginBroadcast();
        while (N-- > 0) {
            try {
                if (userId == -1) {
                    mRemoteCallbackList.getBroadcastItem(N).onPackageInstalled(pkg);
                    mRemoteCallbackList.getBroadcastItem(N).onPackageInstalledAsUser(0, pkg);

                } else {
                    mRemoteCallbackList.getBroadcastItem(N).onPackageInstalledAsUser(userId, pkg);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        sendInstalledBroadcast(pkg, new VUserHandle(userId));
        mRemoteCallbackList.finishBroadcast();
        VAccountManagerService.get().refreshAuthenticatorCache(null);
    }

    private void notifyAppUninstalled(PackageSetting setting, int userId) {
        final String pkg = setting.packageName;
        int N = mRemoteCallbackList.beginBroadcast();
        while (N-- > 0) {
            try {
                if (userId == -1) {
                    mRemoteCallbackList.getBroadcastItem(N).onPackageUninstalled(pkg);
                    mRemoteCallbackList.getBroadcastItem(N).onPackageUninstalledAsUser(0, pkg);
                } else {
                    mRemoteCallbackList.getBroadcastItem(N).onPackageUninstalledAsUser(userId, pkg);
                }
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        }
        sendUninstalledBroadcast(pkg, new VUserHandle(userId));
        mRemoteCallbackList.finishBroadcast();
        VAccountManagerService.get().refreshAuthenticatorCache(null);
    }


    private void sendInstalledBroadcast(String packageName, VUserHandle user) {
        Intent intent = new Intent(Intent.ACTION_PACKAGE_ADDED);
        intent.setData(Uri.parse("package:" + packageName));
        VActivityManagerService.get().sendBroadcastAsUser(intent, user);
    }

    private void sendUninstalledBroadcast(String packageName, VUserHandle user) {
        Intent intent = new Intent(Intent.ACTION_PACKAGE_REMOVED);
        intent.setData(Uri.parse("package:" + packageName));
        VActivityManagerService.get().sendBroadcastAsUser(intent, user);
    }

    @Override
    public void registerObserver(IPackageObserver observer) {
        try {
            mRemoteCallbackList.register(observer);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public void unregisterObserver(IPackageObserver observer) {
        try {
            mRemoteCallbackList.unregister(observer);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    @Override
    public InstalledAppInfo getInstalledAppInfo(String packageName, int flags) {
        synchronized (PackageCacheManager.class) {
            if (packageName != null) {
                PackageSetting setting = PackageCacheManager.getSetting(packageName);
                if (setting != null) {
                    return setting.getAppInfo();
                }
            }
            return null;
        }
    }

    @Override
    public boolean isRun32BitPlugin(String packageName) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        return ps != null && ps.isRunOn32BitProcess();
    }

    @Override
    public PackageSetting getPkgSetting(String packageName) {
        return PackageCacheManager.getSetting(packageName);
    }

    @Override
    public void clearAppRequestListener() { // lds
        mAppRequestListener = null;
    }

    @Override
    public IAppRequestListener getAppRequestListener() { // lds
        return mAppRequestListener;
    }

    @Override
    public boolean isVPkgEnable(String packageName) { // lds
        PackageSetting setting = PCore.get().getPkgSetting(packageName);
        return setting == null || !VirtualRuntime.is64bit() || setting.flag != 0 || (setting.is32Bit) ? true : false;
    }

    @Override
    public synchronized boolean isIORelocateWork() {
        return true;
    }

    public boolean isPackageLaunched(int userId, String packageName) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        return ps != null && ps.isLaunched(userId);
    }

    public void setPackageHidden(int userId, String packageName, boolean hidden) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null && VUserManagerService.get().exists(userId)) {
            ps.setHidden(userId, hidden);
            mPersistenceLayer.save();
        }
    }

    public int getAppId(String packageName) {
        PackageSetting setting = PackageCacheManager.getSetting(packageName);
        return setting != null ? setting.appId : -1;
    }

    void restoreFactoryState() {
        VLog.w(TAG, "Warning: Restore the factory state...");
        VEnvironment.getDalvikCacheDirectory().delete();
        VEnvironment.getUserSystemDirectory().delete();
        VEnvironment.getUserDeSystemDirectory().delete();
        VEnvironment.getDataAppDirectory().delete();
    }

    public void savePersistenceData() {
        mPersistenceLayer.save();
    }

    public boolean is32BitUid(int uid) throws PackageManager.NameNotFoundException {
        int appId = VUserHandle.getAppId(uid);
        synchronized (PackageCacheManager.PACKAGE_CACHE) {
            for (VPackage p : PackageCacheManager.PACKAGE_CACHE.values()) {
                PackageSetting ps = (PackageSetting) p.mExtras;
                if (ps.appId == appId) {
                    return ps.isRunOn32BitProcess();
                }
            }
        }
        throw new PackageManager.NameNotFoundException();
    }
}
