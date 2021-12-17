package com.aimline.pro.server.pm;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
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
import com.aimline.pro.helper.compat.PackageParserCompat;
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
import com.aimline.pro.server.am.AttributeCache;
import com.aimline.pro.server.am.UidSystem;
import com.aimline.pro.server.am.VActivityManagerService;
import com.aimline.pro.server.bit32.VExtPackageAccessor;
import com.aimline.pro.server.interfaces.IAppManager;
import com.aimline.pro.server.interfaces.IAppRequestListener;
import com.aimline.pro.server.interfaces.IPackageObserver;
import com.aimline.pro.server.notification.VNotificationManagerService;
import com.aimline.pro.server.pm.parser.PackageParserEx;
import com.aimline.pro.server.pm.parser.VPackage;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import mirror.android.content.pm.PackageParser24;
import mirror.android.content.pm.PackageParserMarshmallow.PackageLite;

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
                InstallResult res = installPackage(-1, outInfo.publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.FORCE_UPDATE, false, false); // todo ludashi modify
                VLog.e(TAG, "Update package %s %s", res.packageName, res.isSuccess ? "success" : "failed");
            } else if (action.equals(Intent.ACTION_PACKAGE_REMOVED)) {
                if (intent.getBooleanExtra(Intent.EXTRA_DATA_REMOVED, false)) {
                    VLog.e(TAG, "Removing package %s...", ps.packageName);
                    uninstallPackageFully(ps, true, -1); // 4.0.2
                }
            }
            result.finish();
        }
    };

    private int mGmsState = GmsSupport.GmsState.ENABLE_GMS_CURUSER; // 4.0.2
    private int mInstallGmsState = 0; // 4.1.2
    private Map<String,String> mReinstallMap = new HashMap<>();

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
        VLog.v(TAG, "scanApps mGoogleToolsState " + this.mGmsState + ", " + this.mInstallGmsState);
        this.reInstallApps(); // 4.1.2
    }

    private void reInstallApps() { // 4.1.2
        if ((this.isAppInstalledAsUser(0, "com.google.android.gms"))
                && !this.isAppInstalledAsUser(0, "com.google.android.gsf")) {
            PackageInfo gmsInfo = PCore.get().getOutsidePackageInfo("com.google.android.gms", 0);
            PackageInfo gsfInfo = PCore.get().getOutsidePackageInfo("com.google.android.gsf", 0);
            if (gsfInfo != null && (gsfInfo.applicationInfo != null && gsfInfo.applicationInfo.publicSourceDir != null && gmsInfo != null) && (gmsInfo.applicationInfo != null && gmsInfo.applicationInfo.publicSourceDir != null)) {
                VLog.v(TAG, "add gms add gsf to reinstall list for invalid sig.");
                this.mReinstallMap.put("com.google.android.gms", gmsInfo.applicationInfo.publicSourceDir);
                this.mReinstallMap.put("com.google.android.gsf", gsfInfo.applicationInfo.publicSourceDir);
            }
        }
        new Handler().post(new Runnable() {
            @Override
            public void run() {
                for (Map.Entry<String, String> entry : mReinstallMap.entrySet()) {
                    String path = entry.getValue();
                    VLog.e(TAG, "reinstall " + (entry.getKey()) + ", " + path);
                    if (path == null || !new File(path).exists()) {
                        continue;
                    }
                    installPackage( -1, path, InstallOptions.USE_SOURCE_LOCATIONAPK|InstallOptions.FORCE_UPDATE, false, false);
                }
                mReinstallMap.clear();
            }
        });
    }

    private void cleanUpResidualFiles(PackageSetting ps) {
        VLog.e(TAG, "cleanup residual files for : %s", ps.packageName);
        uninstallPackageFully(ps, false, -1); // 4.0.2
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

    private static File getPackageAppPath(PackageSetting ps) { // 4.1.2
        String strPath;
        if (ps.appMode == 1) {
            PackageInfo pkgInfo = PCore.get().getOutsidePackageInfo(ps.packageName, 0);
            if (pkgInfo == null) {
                strPath = null;
            } else {
                ApplicationInfo v3_1 = pkgInfo.applicationInfo;
                strPath = v3_1 == null ? null : v3_1.sourceDir;
            }
        } else {
            strPath = ps.getApkPath();
        }

        if (strPath != null) {
            File file = new File(strPath);
            return !file.exists() || !file.isFile() ? new File(strPath) : file.getParentFile();
        }

        return null;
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
            readPkgCallBack rbCallback = new readPkgCallBack();
            if (ps.belowSDKINT()) { // 4.1.2
                File psFile = VAppManagerService.getPackageAppPath(ps);
                if (psFile != null && (psFile.exists())) {
                    pkg = PackageParserEx.parsePackage(psFile);
                    PackageParserEx.savePackageCache(pkg);
                    ps.installSdkVersion = Build.VERSION.SDK_INT;
                    this.mPersistenceLayer.changed = true;
                }
            } else {
                pkg = PackageParserEx.readPackageCache(ps, rbCallback);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (pkg == null || pkg.packageName == null) {
            return false;
        }
        VEnvironment.chmodPackageDictionary(cacheFile);
        PackageCacheManager.put(pkg, ps);
        PackageInfo outInfo = PCore.get().getOutsidePackageInfo(ps.packageName, 0);
        if (Build.VERSION.SDK_INT >= 21
                && outInfo != null
                && pkg.applicationInfo != null
                && outInfo.applicationInfo != null && (TextUtils.equals(ps.packageName, "com.android.chrome"))
                && (pkg.applicationInfo.splitSourceDirs == null && outInfo.applicationInfo.splitSourceDirs != null)) { // 4.1.2
            VLog.d(TAG, "add " + ps.packageName + " to reinstall list for missing split");
            this.mReinstallMap.put(ps.packageName, outInfo.applicationInfo.publicSourceDir);
        }
        if (modeUseOutsideApk && (GmsSupport.isGoogleAppOrService(pkg.packageName)) && outInfo != null && pkg.mVersionCode != outInfo.versionCode) {
            VLog.d(TAG, "app (" + ps.packageName + ") has changed version, update it.");
            this.installPackage(-1, outInfo.applicationInfo.publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK | InstallOptions.FORCE_UPDATE, false, false);
        }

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

    public InstallResult installPackage(String path, int options, boolean isNotify, ResultReceiver receiver) { // 4.1.2
        synchronized(this) {
            this.preInstallSpecialPkg();
            return this.installPackage(-1, path, options, isNotify, true);
        }
    }

    @Override
    public void installPackage(int userId, String path, int options, String packageName,  ResultReceiver receiver) {
        InstallResult res = installPackage(path, options, userId <= 0, receiver);
        if (userId > 0 && (res.isSuccess)) {
            if (!this.installPackageAsUser(userId, packageName)) {
                res.isSuccess = false;
            }
            setPackageInstalled(0, packageName, false);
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
                        installPackage(-1, PCore.get().getUnHookPackageManager().getApplicationInfo(pkgName, 0).publicSourceDir, InstallOptions.USE_SOURCE_LOCATIONAPK, false, false);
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
                String apkPath = ps.getPackagePath(false);
                if (apkPath != null) { // 4.0.2
                    VExtPackageAccessor.copyPackage32(new File(apkPath).getParent(), packageName);
                }
            }
        }
    }

    public InstallResult installPackage(String path, int options, boolean isNotify) { // lds
        synchronized (this) { // 4.0.2
            return this.installPackage(-1, path, options, isNotify, false);
        }
    }

    // lds
    private void killAndRemove(String pkgName) {
        if (TextUtils.isEmpty(pkgName)) {
            return;
        }
        // 4.0.2
        VActivityManagerService.get().killAppByPkg(pkgName,  VUserHandle.USER_ALL);
        PackageCacheManager.remove(pkgName);
    }

    // 4.0.2
    public InstallResult installPackage(int userId, String path, int options, boolean isNotify) {
        synchronized (this) { // 4.0.2
            return this.installPackage(userId, path, options, isNotify, false);
        }
    }

    // lds
    private InstallResult installPackage(int userId, String path, int options, boolean isNotify, boolean isResever) { // 4.0.2
        long installTime = System.currentTimeMillis();
        if (path == null) {
            return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.please_provide_apk_file_path));
        }

        boolean useSourceLocationApk = (options & InstallOptions.USE_SOURCE_LOCATIONAPK) == 0 ? false : true;
        String newPath = path;
        if (useSourceLocationApk && newPath.contains("com.android.chrome")) {
            newPath = new File(newPath).getParent();
        }

        File packageFile = new File(newPath);
        if (!packageFile.exists() || !packageFile.isFile()) {
            return InstallResult.makeFailure(PCore.get().getContext().getString(R.string.apk_file_does_not_exists_please_provide_valid_file_path));
        }

        String baseCodePath;
        File baseCodeFile;
        File pkgResFile;
        File newPackageFile = null;
        boolean use32bitAbi = false;
        if (useSourceLocationApk) {
            newPackageFile = packageFile;
        } else {
            try {
                boolean isDirectory = packageFile.isDirectory();
                if (isDirectory) {
                    Object packageLite = PackageParserCompat.parsePackageLite(packageFile, 0); // 4.1.2
                    if (packageLite == null) {
                        return InstallResult.makeFailure("parsePackageLite split apk fail.");
                    }
                    use32bitAbi = Build.VERSION.SDK_INT < 24 ? false : PackageParser24.PackageLite.use32bitAbi(packageLite);
                    String parsePackageLite = PackageLite.packageName(packageLite);
                    baseCodePath = PackageLite.baseCodePath(packageLite);
                    if (parsePackageLite == null) {
                        pkgResFile = null;
                    } else {
                        pkgResFile = VEnvironment.getPackageResourceParentPath(parsePackageLite);
                    }
                    if (pkgResFile == null) {
                        return InstallResult.makeFailure("get PackageLite packageName fail.");
                    }
                    VLog.i(TAG, "installPackage copy split " + packageFile + " to " + pkgResFile);
                    FileUtils.copyDir(packageFile, pkgResFile);
                    VEnvironment.chmodSplitPackageDictionary(pkgResFile);
                    baseCodeFile = new File(baseCodePath);
                    packageFile = pkgResFile;
                    newPackageFile = baseCodeFile;
                } else {
                    try {
                        PackageManager pm = PCore.get().getContext().getPackageManager();
                        if (pm == null) {
                            baseCodeFile = null;
                        } else {
                            PackageInfo archiveInfo = pm.getPackageArchiveInfo(newPath, 0);
                            baseCodeFile = archiveInfo == null ? null : VEnvironment.getPackageResourcePath(archiveInfo.packageName);
                        }
                        if (baseCodeFile == null) {
                            return InstallResult.makeFailure("get package info fail.");
                        }
                        VLog.e(TAG, "installPackage copy apk " + packageFile + " to " + baseCodeFile);
                        FileUtils.copyFile(packageFile, baseCodeFile);
                        VEnvironment.chmodPackageDictionary(baseCodeFile);
                        Object lite = PackageParserCompat.parsePackageLite(baseCodeFile, 0);
                        if (lite != null && Build.VERSION.SDK_INT >= 24) {
                            use32bitAbi = PackageParser24.PackageLite.use32bitAbi(lite);
                            VLog.e(TAG, "use32bitAbi:" + use32bitAbi);
                        } else {
                            use32bitAbi = false;
                        }
                        packageFile = baseCodeFile;
                        newPackageFile = baseCodeFile;
                    } catch (Throwable e) {
                        //
                    }
                }
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }

        VPackage pkg = null;// package info parsed form apk file
        try {
            pkg = PackageParserEx.parsePackage(packageFile);
        } catch (Throwable e) {
            e.printStackTrace();
            pkg = null;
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
            // 4.1.2
            if (userId >= 0
                    && ps != null && !ps.isInstalled(userId)
                    && (installPackageAsUser(userId, res.packageName)) && existOne.mVersionCode >= pkg.mVersionCode) {
                res.isSuccess = true;
                return res;
            }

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

        ps.installSdkVersion = Build.VERSION.SDK_INT;
        Set<String> abiList = null;
        if (useSourceLocationApk) {
            abiList = NativeLibraryHelperCompat.getPrimaryCpuAbi(pkg.packageName);
        } else {
            abiList = NativeLibraryHelperCompat.getPackageAbiList(packageFile.getPath());
        }
        if ((use32bitAbi) && (NativeLibraryHelperCompat.contain64bitAbi(abiList))) { // 4.1.2
            NativeLibraryHelperCompat.remove64ABIs(abiList);
        }
        if (abiList != null && !abiList.isEmpty()) {
            ps.supportedAbis = TextUtils.join(",", abiList);
        }

        boolean support64bit = (abiList.isEmpty()) && !use32bitAbi || (NativeLibraryHelperCompat.contain64bitAbi(abiList)); // 4.1.2
        if (TextUtils.equals(pkg.packageName, "com.android.vending")) {
            support64bit = true;
        }
        ps.is32Bit = (VirtualRuntime.is64bit()) && support64bit == false;
        if (!ps.is32Bit) {
            int copyRet = NativeLibraryHelperCompat.copyNativeBinaries(packageFile, VEnvironment.getAppLibDirectory(pkg.packageName));
            VLog.e(VAppManagerService.TAG, "copyNativeBinaries ret " + copyRet);
        }
        if (ps.is32Bit || !VirtualRuntime.is64bit()) {
            ps.flag = PackageSetting.FLAG_RUN_32BIT;
        } else {
            ps.flag = PackageSetting.FLAG_RUN_64BIT;
        }
        setGmsState(ps);
        if (ps.is32Bit && !useSourceLocationApk) {
            VExtPackageAccessor.copyPackage32(packageFile.getPath(), pkg.packageName);
        }
        handleSpecialApp(useSourceLocationApk, pkg.packageName, newPackageFile);
        ps.appMode = useSourceLocationApk ? MODE_APP_USE_OUTSIDE_APK : MODE_APP_COPY_APK;
        ps.packageName = pkg.packageName;
        ps.appId = VUserHandle.getAppId(mUidSystem.getOrCreateUid(pkg));
        if (res.isUpdate) {
            ps.lastUpdateTime = installTime;
        } else {
            ps.firstInstallTime = installTime;
            ps.lastUpdateTime = installTime;
            for (int uid : VUserManagerService.get().getUserIds()) {
                boolean installed = uid == 0;
                ps.setUserState(uid, false/*launched*/, false/*hidden*/, installed);
            }
        }
        PackageParserEx.savePackageCache(pkg);
        PackageCacheManager.put(pkg, ps);
        mPersistenceLayer.save();
        AttributeCache.instance().removePackage(ps.packageName);
        if (!useSourceLocationApk) {
            try {
                String dexFilePath = ps.getPackagePath(ps.is32Bit);
                if (dexFilePath == null || !new File(dexFilePath).exists()) { // 4.1.2
                    dexFilePath = newPackageFile.getPath();
                }
                ArtDexOptimizer.optimizeDex(dexFilePath, VEnvironment.getOdexFile(ps.packageName).getPath());
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        if (isNotify) {
            this.notifyAppInstalled(ps, userId, newPackageFile.getAbsolutePath(), ps.appMode);
        }
        if (mGmsState != GmsSupport.GmsState.ENABLE_GMS_ALLUSER && SpecialComponentList.isSupportGmsAppList(ps.packageName)) {
            setGoogleToolsState(GmsSupport.GmsState.ENABLE_GMS_CURUSER, 0);
        }
	    if (ps.packageName.equals(GmsSupport.GMS_PKG)) { // my
            writeGmsMobStoreAccount(userId < 0 ? 0 : userId, ps.packageName);
        }
        if (userId >= 0) { // 4.1.2
            installPackageAsUser(userId, res.packageName);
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
                    notifyAppInstalled(ps, userId, ps.getPackagePath(ps.is32Bit), ps.appMode); // 4.0.2
					if (ps.packageName.equals(GmsSupport.GMS_PKG)) { // my
                        writeGmsMobStoreAccount(userId, ps.packageName);
                    }
                    mPersistenceLayer.save();
                    if (mGmsState == GmsSupport.GmsState.ENABLE_GMS_ALLUSER) { // 4.0.2
                        GmsSupport.installGms(userId);
                    } else if (SpecialComponentList.isSupportGmsAppList(ps.packageName)) {
                        GmsSupport.installGms(userId);
                        if (mGmsState != GmsSupport.GmsState.ENABLE_GMS_ALLUSER) {
                            setGoogleToolsState(GmsSupport.GmsState.ENABLE_GMS_CURUSER, userId);
                        }
                    }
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
    public synchronized boolean uninstallPackage(String packageName, int userId) { // 4.0.2
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null) {
            uninstallPackageFully(ps, true, userId);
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
                uninstallPackageFully(ps, true, userId);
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
            VExtPackageAccessor.cleanPackageData32(userId, ps.packageName);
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
        ComponentStateManager.user(userId).clear(ps.packageName); // lds
    }

    public boolean cleanPackageData(String pkg, int userId) {
        PackageSetting ps = PackageCacheManager.getSetting(pkg);
        if (ps == null) {
            return false;
        }
        VActivityManagerService.get().killAppByPkg(pkg, userId);
        deletePackageDataAsUser(userId, ps);
        //clear component state
        ComponentStateManager.user(userId).clear(pkg);
        VAccountManagerService.get().notifyCleanPackageData(pkg, userId); // 4.1.2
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

    private void uninstallPackageFully(PackageSetting ps, boolean notify, int userId) { // 4.0.2
        String packageName = ps.packageName;
        try {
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
                VExtPackageAccessor.uninstallPackage32(-1, packageName);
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
                notifyAppUninstalled(ps, userId);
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

    private void notifyAppInstalled(PackageSetting setting, int userId, String path, int appMode) { // 4.0.2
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
        sendInstalledBroadcast(pkg, new VUserHandle(userId), userId, path, appMode);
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
        sendUninstalledBroadcast(pkg, new VUserHandle(userId), userId, setting.appMode);
        mRemoteCallbackList.finishBroadcast();
        VAccountManagerService.get().refreshAuthenticatorCache(null);
    }


    private void sendInstalledBroadcast(String packageName, VUserHandle user, int userId, String path, int appMode)  { // 4.0.2
        Intent intent = new Intent(Intent.ACTION_PACKAGE_ADDED);
        intent.setData(Uri.parse("package:" + packageName));
        VActivityManagerService.get().sendBroadcastAsUser(intent, user);
        sendBroadcastAsUser(userId, packageName, path, appMode, "com.lody.virtual.client.pm.PACKAGE_ADDED");
    }

    private void sendUninstalledBroadcast(String packageName, VUserHandle user, int userId, int appMode) { // 4.0.2
        Intent intent = new Intent(Intent.ACTION_PACKAGE_REMOVED);
        intent.setData(Uri.parse("package:" + packageName));
        VActivityManagerService.get().sendBroadcastAsUser(intent, user);
        sendBroadcastAsUser(userId, packageName, null, appMode, "com.lody.virtual.client.pm.PACKAGE_REMOVED");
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
    public boolean setGoogleToolsState(int iGmsState) { // 4.0.2
        return setGoogleToolsState(iGmsState, -1);
    }

    public boolean setGoogleToolsState(int iGmsState, int userId) { // 4.0.2
        VLog.e(TAG, "setGoogleToolsState " + mGmsState + " to " + iGmsState);
        if (iGmsState == GmsSupport.GmsState.ENABLE_GMS_ALLUSER) {
            int[] userIds = VUserManagerService.get().getUserIds();
            if (userIds != null) {
                for (int i = 0; i < userIds.length; ++i) {
                    GmsSupport.installGms(userIds[i]);
                }
            }
        } else if (iGmsState == GmsSupport.GmsState.ENABLE_GMS_CURUSER) {
            GmsSupport.installGms(userId);
        }

        boolean bRet = false;
        if (mGmsState != iGmsState) {
            bRet = true;
            mGmsState = iGmsState;
            VActivityManagerService.get().killAllApps();
            synchronized (PackageCacheManager.PACKAGE_CACHE) {
                for (VPackage pkg : PackageCacheManager.PACKAGE_CACHE.values()) {
                    PackageSetting ps = (PackageSetting) (pkg.mExtras);
                    if (ps != null && GmsSupport.isGmsApp(ps.packageName)) {
                        if (iGmsState == GmsSupport.GmsState.DISABLE_GMS) {
                            ps.setState(GmsSupport.GmsState.ENABLE_GMS_CURUSER);
                        } else {
                            ps.setState(iGmsState);
                        }
                    }
                }
            }
            mPersistenceLayer.save();
        }
        return bRet;
    }

    @Override
    public int getGoogleToolsState() { // 4.0.2
        return mGmsState;
    }

    @Override
    public boolean setInstallGoogleToolsMode(int state) throws RemoteException { // 4.1.2
        boolean isChange = this.mInstallGmsState != state;
        if (isChange) {
            mInstallGmsState = state;
            mPersistenceLayer.save();
        }

        return isChange;
    }

    @Override
    public int getInstallGoogleToolsMod() { // 4.1.2
        return mInstallGmsState;
    }

    @Override
    public boolean hasObbFile(String packageName, int userId) throws RemoteException {
        return (packageName == null) ? false : checkLocalObb(packageName);
    }

    private boolean checkLocalObb(String packageName) {
        Context context = PCore.get().getContext();
        if (context != null && packageName != null) {
            File obbDirFile = context.getObbDir();
            if (obbDirFile != null) {
                File pFile = obbDirFile.getParentFile();
                if (pFile != null && (this.existObbFiles(new File(pFile + "/" + packageName)))) {
                    VLog.e(TAG, packageName + " checkLocalObb true");
                    return true;
                }
            }
        }
        return false;
    }

    private boolean existObbFiles(File dir) {
        if (dir != null && (dir.exists()) && (dir.isDirectory())) {
            File[] fList = dir.listFiles(new FilenameFilter() {
                @Override
                public boolean accept(File dir, String name) {
                    return name == null ? false : name.endsWith(".obb");
                }
            });
            // 打印fList : /storage/emulated/0/Android/obb/com.dts.freefireth/main.2019114772.com.dts.freefireth.obb
            return fList != null && fList.length > 0;
        }
        return false;
    }

    @Override
    public synchronized boolean isIORelocateWork() {
        return true;
    }

    public boolean isPackageLaunched(int userId, String packageName) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        return ps != null && ps.isLaunched(userId);
    }

    @Override
    public void setPackageHidden(int userId, String packageName, boolean hidden) {
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null && VUserManagerService.get().exists(userId)) {
            ps.setHidden(userId, hidden);
            mPersistenceLayer.save();
        }
    }

    public void setPackageInstalled(int userId, String packageName, boolean installed) { // 4.1.2
        PackageSetting ps = PackageCacheManager.getSetting(packageName);
        if (ps != null && (VUserManagerService.get().exists(userId))) {
            ps.setInstalled(userId, installed);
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

    public class readPkgCallBack { // 4.1.2
        public VPackage handleException(PackageSetting ps) {
            if (ps != null && Build.VERSION.SDK_INT >= 30) {
                if (ps.installSdkVersion >= 30) {
                    return null;
                }

                File v1 = VAppManagerService.getPackageAppPath(ps);
                if (v1 != null && (v1.exists())) {
                    try {
                        VPackage vpkg = PackageParserEx.parsePackage(v1);
                        if (vpkg != null) {
                            PackageParserEx.savePackageCache(vpkg);
                            ps.installSdkVersion = Build.VERSION.SDK_INT;
                            mPersistenceLayer.changed = true;
                            VLog.e(TAG, "onIllegalStateException " + ps + ", vPackage " + vpkg);
                            return vpkg;
                        }
                    } catch (Throwable v6) {
                        v6.printStackTrace();
                        return null;
                    }
                    return null;
                }
            }

            return null;
        }

        public void success(PackageSetting ps) {
            VLog.d(TAG, "readPackageCache " + ps + " success.");
        }
    }

    private void setGmsState(PackageSetting ps) { // 4.0.2
        if (ps != null && (GmsSupport.isGmsApp(ps.packageName))) {
            if (mGmsState == 0) {
                ps.setState(2);
                return;
            } else {
                ps.setState(mGmsState);
            }
        }
    }

    private void handleSpecialApp(boolean useSourceLocationApk, String packageName, File packageFile) { // 4.0.2
        if (!useSourceLocationApk && (SpecialComponentList.isWhatsAppOrDoc(packageName))) {
            String path = PCore.get().getWhatsAppPath();
            if (path != null) {
                File file = new File(path);
                if (!file.exists()) {
                    file.mkdirs();
                }
                if (file.exists()) {
                    try {
                        File apkFile = new File(file, packageName + ".apk");
                        if (apkFile.exists()) {
                            apkFile.delete();
                        }
                        FileUtils.copyFile(packageFile, apkFile);
                    } catch (Throwable e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private void sendBroadcastAsUser(int userId, String packageName, String path, int appMode, String action) { // 4.0.2
        Intent intent = new Intent(action);
        intent.putExtra("user.id", userId);
        intent.putExtra("apk.install.mode", appMode);
        intent.putExtra("base.apk.path", path);
        intent.setData(Uri.parse("package://" + packageName));
        Context context = PCore.get().getContext();
        if (context != null) {
            intent.setPackage(context.getPackageName());
            context.sendBroadcast(intent);
        }
    }

    public void updateGoogleToolsState(int value) { // 4.0.2
        this.mGmsState = value;
    }

    public void updateInstallGoogleToolsMode(int value) { // 4.1.2
        this.mInstallGmsState = value;
    }
}
