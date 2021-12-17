package com.aimline.pro.server.pm.parser;

import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ConfigurationInfo;
import android.content.pm.FeatureInfo;
import android.content.pm.InstrumentationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.PackageParser;
import android.content.pm.PackageParser.SigningDetails;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Parcel;
import android.text.TextUtils;
import android.util.SparseArray;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.core.SettingConfig;
import com.aimline.pro.client.core.SettingConfig.AppLibConfig;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.fixer.ComponentFixer;
import com.aimline.pro.helper.collection.ArrayMap;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.NativeLibraryHelperCompat;
import com.aimline.pro.helper.compat.PackageParserCompat;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.server.pm.PackageCacheManager;
import com.aimline.pro.server.pm.PackageSetting;
import com.aimline.pro.server.pm.PackageUserState;
import com.aimline.pro.server.pm.VAppManagerService;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import mirror.android.content.pm.ApplicationInfoL;
import mirror.android.content.pm.ApplicationInfoN;
import mirror.android.content.pm.ApplicationInfoO;
import mirror.android.content.pm.ApplicationInfoP;
import mirror.android.content.pm.PackageInfoPie;
import mirror.android.content.pm.SigningInfo;

import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_COPY_APK;

/**
 *
 */

public class PackageParserEx {

    private static final String TAG = PackageParserEx.class.getSimpleName();

    private static final ArrayMap<String, String[]> sSharedLibCache = new ArrayMap<>();
    private static final ArrayMap<String, android.content.pm.SigningInfo> sSignCache = new ArrayMap<>(); // 4.0.2

    private static String APACHE_LEGACY_JAR;
    static { // 4.0.2
        String jarPath = "/system/framework/org.apache.http.legacy.boot.jar";
        if(!FileUtils.isExist("/system/framework/org.apache.http.legacy.boot.jar")) {
            jarPath = "/system/framework/org.apache.http.legacy.jar";
        }
        APACHE_LEGACY_JAR = jarPath;
    }

    public static VPackage parsePackage(File packageFile) throws Throwable {
        PackageParser parser = PackageParserCompat.createParser(packageFile);
        if (BuildCompat.isQ()) { // lds
            parser.setCallback(new PackageParser.CallbackImpl(PCore.getPM()));
        }
        PackageParser.Package p = PackageParserCompat.parsePackage(parser, packageFile, 0);
        if (p.requestedPermissions.contains("android.permission.FAKE_PACKAGE_SIGNATURE")
                && p.mAppMetaData != null
                && p.mAppMetaData.containsKey("fake-signature")) {
            String sig = p.mAppMetaData.getString("fake-signature");
            buildSignature(p, new Signature[]{new Signature(sig)});
            VLog.d(TAG, "Using fake-signature feature on : " + p.packageName);
        } else {
            try {
                int flag = 0;
                if (BuildCompat.isPie()) {
                    flag |= PackageParser.PARSE_IS_SYSTEM_DIR;
                } else {
                    flag |= PackageParser.PARSE_IS_SYSTEM;
                }
                PackageParserCompat.collectCertificates(parser, p, flag);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        VPackage vPackage = buildPackageCache(p);

        try { // 4.0.2
            PackageInfo info = PackageParserCompat.generatePackageInfo(p, 0x1040, packageFile.lastModified(), packageFile.lastModified());
            if (info != null && info.signatures != null) {
                vPackage.mSignatures = info.signatures;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return vPackage;
    }

    private static void buildSignature(PackageParser.Package p, Signature[] signatures) {
        if (BuildCompat.isQ()) {
            Object signingDetails = mirror.android.content.pm.PackageParser.Package.mSigningDetails.get(p);
            mirror.android.content.pm.PackageParser.SigningDetails.pastSigningCertificates.set(signingDetails, signatures);
            mirror.android.content.pm.PackageParser.SigningDetails.signatures.set(signingDetails, signatures);
        } else {
            p.mSignatures = signatures;
        }
    }

    public static VPackage readPackageCache(PackageSetting ps, VAppManagerService.readPkgCallBack callback) { // 4.0.2
        Parcel p = Parcel.obtain();
        try {
            File cacheFile = VEnvironment.getPackageCacheFile(ps.packageName);
            if (cacheFile != null) {
                if (cacheFile.exists()) {
                    FileInputStream is = new FileInputStream(cacheFile);
                    byte[] bytes = FileUtils.toByteArray(is);
                    is.close();
                    p.unmarshall(bytes, 0, bytes.length);
                    p.setDataPosition(0);
                    if (p.readInt() != 4) {
                        // throw new IllegalStateException("Invalid version.");
                    } else {
                        VPackage pkg = new VPackage(p);
                        addOwner(pkg);
                        return pkg;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            VPackage vpkg;
            if (!(e instanceof IllegalStateException) || (vpkg = callback.handleException(ps)) == null) {
                return null;
            }
            return vpkg;
        } finally {
            p.recycle();
        }
        return null;
    }
    public static void readSignature(VPackage pkg) {
        File signatureFile = VEnvironment.getSignatureFile(pkg.packageName);
        if (!signatureFile.exists()) {
            return;
        }
        Parcel p = Parcel.obtain();
        try {
            FileInputStream fis = new FileInputStream(signatureFile);
            byte[] bytes = FileUtils.toByteArray(fis);
            fis.close();
            p.unmarshall(bytes, 0, bytes.length);
            p.setDataPosition(0);
            pkg.mSignatures = p.createTypedArray(Signature.CREATOR);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            p.recycle();
        }
    }

    public static void savePackageCache(VPackage pkg) {
        final String packageName = pkg.packageName;
        File cacheFile = VEnvironment.getPackageCacheFile(packageName);
        if (cacheFile.exists()) {
            cacheFile.delete();
        }
        File signatureFile = VEnvironment.getSignatureFile(packageName);
        if (signatureFile.exists()) {
            signatureFile.delete();
        }
        Parcel p = Parcel.obtain();

        try {
            p.writeInt(4);
            pkg.writeToParcel(p, 0);
            FileOutputStream fos = new FileOutputStream(cacheFile);
            fos.write(p.marshall());
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            p.recycle();
        }
        Signature[] signatures = pkg.mSignatures;
        if (signatures != null) {
            if (signatureFile.exists() && !signatureFile.delete()) {
                VLog.w(TAG, "Unable to delete the signatures of " + packageName);
            }
            p = Parcel.obtain();
            try {
                p.writeTypedArray(signatures, 0);
                FileUtils.writeParcelToFile(p, signatureFile);
            } catch (IOException e) {
                e.printStackTrace();
            } finally {
                p.recycle();
            }
        }
    }

    private static VPackage buildPackageCache(PackageParser.Package p) {
        VPackage cache = new VPackage();
        cache.activities = new ArrayList<>(p.activities.size());
        cache.services = new ArrayList<>(p.services.size());
        cache.receivers = new ArrayList<>(p.receivers.size());
        cache.providers = new ArrayList<>(p.providers.size());
        cache.instrumentation = new ArrayList<>(p.instrumentation.size());
        cache.permissions = new ArrayList<>(p.permissions.size());
        cache.permissionGroups = new ArrayList<>(p.permissionGroups.size());

        for (PackageParser.Activity activity : p.activities) {
            cache.activities.add(new VPackage.ActivityComponent(activity));
        }
        for (PackageParser.Service service : p.services) {
            if (!service.getComponentName().getClassName().equals("com.google.android.gms.phenotype.service.sync.PackageUpdateTaskService")) {
                cache.services.add(new VPackage.ServiceComponent(service));
            }
        }
        for (PackageParser.Activity receiver : p.receivers) {
            cache.receivers.add(new VPackage.ActivityComponent(receiver));
        }
        for (PackageParser.Provider provider : p.providers) {
            cache.providers.add(new VPackage.ProviderComponent(provider));
        }
        for (PackageParser.Instrumentation instrumentation : p.instrumentation) {
            cache.instrumentation.add(new VPackage.InstrumentationComponent(instrumentation));
        }
        for (PackageParser.Permission permission : p.permissions) {
            cache.permissions.add(new VPackage.PermissionComponent(permission));
        }
        for (PackageParser.PermissionGroup permissionGroup : p.permissionGroups) {
            cache.permissionGroups.add(new VPackage.PermissionGroupComponent(permissionGroup));
        }
        cache.requestedPermissions = new ArrayList<>(p.requestedPermissions.size());
        cache.requestedPermissions.addAll(p.requestedPermissions);
        if (mirror.android.content.pm.PackageParser.Package.protectedBroadcasts != null) {
            List<String> protectedBroadcasts = mirror.android.content.pm.PackageParser.Package.protectedBroadcasts.get(p);
            if (protectedBroadcasts != null) {
                cache.protectedBroadcasts = new ArrayList<>(protectedBroadcasts);
                cache.protectedBroadcasts.addAll(protectedBroadcasts);
            }
        }
        if (Build.VERSION.SDK_INT >= 21) { // 4.0.2
            p.applicationInfo.splitSourceDirs = p.splitCodePaths;
        }
        cache.applicationInfo = p.applicationInfo;
        cache.mSignatures = getSignature(p);
        cache.mAppMetaData = p.mAppMetaData;
        cache.packageName = p.packageName;
        cache.mPreferredOrder = p.mPreferredOrder;
        cache.mVersionName = p.mVersionName;
        cache.mSharedUserId = p.mSharedUserId;
        cache.mSharedUserLabel = p.mSharedUserLabel;
        cache.usesLibraries = p.usesLibraries;
        cache.mVersionCode = p.mVersionCode;
        cache.configPreferences = p.configPreferences;
        cache.reqFeatures = p.reqFeatures;
        addOwner(cache);

        // 4.0.2
        ArrayList<String> tempList = new ArrayList();
        ArrayList<String> usesLibraries = p.usesLibraries;
        if (usesLibraries != null) {
            tempList.addAll(usesLibraries);
        }
        ArrayList<String> usesOptionalLibraries = p.usesOptionalLibraries;
        if (usesOptionalLibraries != null) {
            tempList.addAll(usesOptionalLibraries);
        }

        if (tempList.size() != 0) {
            if (tempList.contains("org.apache.http.legacy")) {
                cache.applicationInfo.sharedLibraryFiles = new String[]{PackageParserEx.APACHE_LEGACY_JAR};
            }
        }

        return cache;
    }

    private static Signature[] getSignature(PackageParser.Package p) {
        if (BuildCompat.isPie()) {
            return p.mSigningDetails.signatures;
        } else {
            return p.mSignatures;
        }
    }

    public static void initApplicationInfoBase(PackageSetting ps, VPackage p) {
        ApplicationInfo ai = p.applicationInfo;
        if (TextUtils.isEmpty(ai.processName)) {
            ai.processName = ai.packageName;
        }
        ai.enabled = true;
        ai.uid = ps.appId;
        ai.name = ComponentFixer.fixComponentClassName(ps.packageName, ai.name);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ApplicationInfoL.scanSourceDir.set(ai, ai.dataDir);
            ApplicationInfoL.scanPublicSourceDir.set(ai, ai.dataDir);
            String hostPrimaryCpuAbi = ApplicationInfoL.primaryCpuAbi.get(PCore.get().getContext().getApplicationInfo());
            ApplicationInfoL.primaryCpuAbi.set(ai, hostPrimaryCpuAbi);
        }
        String[] sharedLibraryFiles = sSharedLibCache.get(ps.packageName);
        if (sharedLibraryFiles == null) {
            List<String> sharedLibraryFileList = new LinkedList<>();
            if (ps.appMode == InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK) {
                PackageManager hostPM = PCore.get().getUnHookPackageManager();
                try {
                    ApplicationInfo hostInfo = hostPM.getApplicationInfo(ps.packageName, PackageManager.GET_SHARED_LIBRARY_FILES);
                    if (hostInfo.sharedLibraryFiles != null) {
                        Collections.addAll(sharedLibraryFileList, hostInfo.sharedLibraryFiles);
                    }
                } catch (PackageManager.NameNotFoundException e) {
                    // ignore
                }
            } else { // 4.0.2
                String[] libraryFiles = ai.sharedLibraryFiles;
                if (libraryFiles != null && libraryFiles.length != 0) {
                    sharedLibraryFileList.addAll(Arrays.asList(libraryFiles));
                }
            }
            // 4.0.2
            if (Build.VERSION.SDK_INT >= 28 && ai.targetSdkVersion < 28 && !sharedLibraryFileList.contains(PackageParserEx.APACHE_LEGACY_JAR)) {
                sharedLibraryFileList.add(PackageParserEx.APACHE_LEGACY_JAR);
            }
            sharedLibraryFiles = sharedLibraryFileList.toArray(new String[0]);
            sSharedLibCache.put(ps.packageName, sharedLibraryFiles);
        }
        ai.sharedLibraryFiles = sharedLibraryFiles;
    }

    private static void initApplicationAsUser(ApplicationInfo ai, int userId) { // 4.0.2
        PackageSetting ps = PackageCacheManager.getSetting(ai.packageName);
        if (ps == null) {
            throw new IllegalStateException();
        }
        boolean is32bit = ps.isRunOn32BitProcess();
        String apkPath = ps.getApkPath(is32bit);
        ai.publicSourceDir = apkPath;
        ai.sourceDir = apkPath;
        if (Build.VERSION.SDK_INT >= 21) { // 4.0.2
            String[] dirs = ps.getSplitSourceDirs32(ai.splitSourceDirs);
            if (dirs != null) {
                ai.splitSourceDirs = dirs;
            }
        }
        SettingConfig config = PCore.getConfig();
        AppLibConfig libConfig = config.getAppLibConfig(ai.packageName);
        if (is32bit) {
            ai.nativeLibraryDir = VEnvironment.getAppLibDirectory32(ai.packageName).getPath();
        } else {
            ai.nativeLibraryDir = VEnvironment.getAppLibDirectory(ai.packageName).getPath();
        }
        ApplicationInfo outside = PCore.get().getOutsideApplicationInfo(ai.packageName, 0); // lds
        if (ps.appMode == InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK) {
            if (libConfig == AppLibConfig.UseRealLib && outside == null) {
                libConfig = AppLibConfig.UseOwnLib;
            }
            if (GmsSupport.isGoogleAppOrService(ai.packageName)) {
                libConfig = AppLibConfig.UseOwnLib;
            }
            if (outside != null) { // my
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { // my
                    ai.splitNames = outside.splitNames;
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) { // my
                    ai.splitPublicSourceDirs = outside.splitPublicSourceDirs;
                    ai.splitSourceDirs = outside.splitSourceDirs;
                }

                if (libConfig == AppLibConfig.UseRealLib) { // lds
                    if (is32bit) {
                        ai.nativeLibraryDir = outside.nativeLibraryDir;
                        String v0_1 = ApplicationInfoL.primaryCpuAbi.get(outside);
                        if (v0_1 != null) {
                            ApplicationInfoL.primaryCpuAbi.set(ai, v0_1);
                        }
                    } else {
                        String v0_2 = outside.nativeLibraryDir;
                        if (v0_2 != null) {
                            ai.nativeLibraryDir = v0_2;
                        }
                    }
                    String v6_2 = ApplicationInfoL.secondaryCpuAbi(outside);
                    if (v6_2 != null) {
                        ApplicationInfoL.secondaryCpuAbi(ai, v6_2);
                    }

                    String v6_3 = ApplicationInfoL.secondaryNativeLibraryDir(outside);
                    if (v6_3 != null) {
                        ApplicationInfoL.secondaryNativeLibraryDir(ai, v6_3);
                    }
                }
            }
        }
        if (is32bit) {
            ai.dataDir = VEnvironment.getDataUserPackageDirectory32(userId, ai.packageName).getPath();
        } else {
            ai.dataDir = VEnvironment.getDataUserPackageDirectory(userId, ai.packageName).getPath();
        }
        String scanSourceDir = new File(apkPath).getParent();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            ApplicationInfoL.scanSourceDir.set(ai, scanSourceDir);
            ApplicationInfoL.scanPublicSourceDir.set(ai, scanSourceDir);
            if (libConfig == AppLibConfig.UseRealLib && outside != null && ps.appMode != MODE_APP_COPY_APK) {
                ApplicationInfoL.splitPublicSourceDirs.set(ai, outside.splitPublicSourceDirs);
                ApplicationInfoL.splitSourceDirs.set(ai, outside.splitSourceDirs);
            } else if (ps.appMode == MODE_APP_COPY_APK && ai.splitPublicSourceDirs == null) {
                if (ai.splitSourceDirs != null) {
                    ai.splitPublicSourceDirs = ai.splitSourceDirs;
                }
            }

            if (Build.VERSION.SDK_INT >= 26 && outside != null && ps.appMode != MODE_APP_COPY_APK) {
                ai.splitNames = outside.splitNames;
                SparseArray splitDependencies = ApplicationInfoO.splitDependencies(outside);
                if (splitDependencies != null) {
                    ApplicationInfoO.splitDependencies(ai, splitDependencies);
                }
                if (ApplicationInfoP.splitClassLoaderNames != null) {
                    Object objSplitClassLoaderNames = ApplicationInfoP.splitClassLoaderNames.get(outside);
                    ApplicationInfoP.splitClassLoaderNames.set(ai, objSplitClassLoaderNames);
                }
            }

            if(Build.VERSION.SDK_INT >= 26) {
                int privateFlags = ApplicationInfoO.privateFlags(ai);
                VLog.e(TAG, ai.packageName + " inSplitDependencies " + ApplicationInfoO.splitDependencies(ai) + " outSplitDependencies " + ApplicationInfoO.splitDependencies(outside) + " splitNames " + ai.splitNames + " splitPublicSourceDirs " + Arrays.toString(ai.splitPublicSourceDirs) + " splitSourceDirs " + Arrays.toString(ai.splitSourceDirs) + " privateFlags " + privateFlags);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            String deDataDir;
            if (is32bit) {
                deDataDir = VEnvironment.getDeDataUserPackageDirectory32(userId, ai.packageName).getPath();
            } else {
                deDataDir = VEnvironment.getDeDataUserPackageDirectory(userId, ai.packageName).getPath();
            }
            if (ApplicationInfoN.deviceEncryptedDataDir != null) {
                ApplicationInfoN.deviceEncryptedDataDir.set(ai, deDataDir);
            }
            if (ApplicationInfoN.credentialEncryptedDataDir != null) {
                ApplicationInfoN.credentialEncryptedDataDir.set(ai, ai.dataDir);
            }
            if (ApplicationInfoN.deviceProtectedDataDir != null) {
                ApplicationInfoN.deviceProtectedDataDir.set(ai, deDataDir);
            }
            if (ApplicationInfoN.credentialProtectedDataDir != null) {
                ApplicationInfoN.credentialProtectedDataDir.set(ai, ai.dataDir);
            }
        }
        if (((PCore.getConfig().isUseRealDataDir(ai.packageName)) || (SpecialComponentList.isChatApp(ai.packageName))) && (PCore.getConfig().isEnableIORedirect())) {
            ai.dataDir = "/data/data/" + ai.packageName + "/";
        }
    }

    private static String chooseOutsideNativeLib(ApplicationInfo ai, boolean is32bit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                String primaryCpuAbi = ApplicationInfoL.primaryCpuAbi.get(ai);
                String secondaryCpuAbi = ApplicationInfoL.secondaryCpuAbi.get(ai);
                if (primaryCpuAbi == null) {
                    return null;
                }
                boolean matchPrimary = is32bit
                        ? NativeLibraryHelperCompat.is32bitAbi(primaryCpuAbi)
                        : NativeLibraryHelperCompat.is64bitAbi(primaryCpuAbi);
                if (matchPrimary) {
                    return ai.nativeLibraryDir;
                } else {
                    if (secondaryCpuAbi != null) {
                        return ApplicationInfoL.secondaryNativeLibraryDir.get(ai);
                    }
                    return null;
                }
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        return ai.nativeLibraryDir;
    }

    private static void addOwner(VPackage p) {
        for (VPackage.ActivityComponent activity : p.activities) {
            activity.owner = p;
            for (VPackage.ActivityIntentInfo info : activity.intents) {
                info.activity = activity;
            }
        }
        for (VPackage.ServiceComponent service : p.services) {
            service.owner = p;
            for (VPackage.ServiceIntentInfo info : service.intents) {
                info.service = service;
            }
        }
        for (VPackage.ActivityComponent receiver : p.receivers) {
            receiver.owner = p;
            for (VPackage.ActivityIntentInfo info : receiver.intents) {
                info.activity = receiver;
            }
        }
        for (VPackage.ProviderComponent provider : p.providers) {
            provider.owner = p;
            for (VPackage.ProviderIntentInfo info : provider.intents) {
                info.provider = provider;
            }
        }
        for (VPackage.InstrumentationComponent instrumentation : p.instrumentation) {
            instrumentation.owner = p;
        }
        for (VPackage.PermissionComponent permission : p.permissions) {
            permission.owner = p;
        }
        for (VPackage.PermissionGroupComponent group : p.permissionGroups) {
            group.owner = p;
        }
        int flags = ApplicationInfo.FLAG_HAS_CODE;
        if (GmsSupport.isGoogleService(p.packageName)) {
            flags |= ApplicationInfo.FLAG_PERSISTENT;
        }
        p.applicationInfo.flags |= flags;
    }

    public static PackageInfo generatePackageInfo(VPackage p, int flags, int appMode, long firstInstallTime, long lastUpdateTime, PackageUserState state, int userId) {
        if (!checkUseInstalledOrHidden(state, flags)) {
            return null;
        }
        if (p.mSignatures == null) {
            readSignature(p);
        }
        PackageInfo pi = new PackageInfo();
        pi.packageName = p.packageName;
        pi.versionCode = p.mVersionCode;
        pi.sharedUserLabel = p.mSharedUserLabel;
        pi.versionName = p.mVersionName;
        pi.sharedUserId = p.mSharedUserId;
        pi.applicationInfo = generateApplicationInfo(p, flags, state, userId);
        if (Build.VERSION.SDK_INT >= 21) { // 4.0.2
            if (appMode == InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK) {
                PackageInfo info = PCore.get().getOutsidePackageInfo(p.packageName, 0);
                if (info != null) {
                    pi.splitNames = info.splitNames;
                }
            } else if (Build.VERSION.SDK_INT >= 26) {
                pi.splitNames = p.applicationInfo.splitNames;
            }
        }
        pi.firstInstallTime = firstInstallTime;
        pi.lastUpdateTime = lastUpdateTime;
        if (p.requestedPermissions != null && !p.requestedPermissions.isEmpty()) {
            String[] requestedPermissions = new String[p.requestedPermissions.size()];
            p.requestedPermissions.toArray(requestedPermissions);
            pi.requestedPermissions = requestedPermissions;
        }
        if ((flags & PackageManager.GET_GIDS) != 0) {
            pi.gids = PackageParserCompat.GIDS;
        }
        if ((flags & PackageManager.GET_CONFIGURATIONS) != 0) {
            int N = p.configPreferences != null ? p.configPreferences.size() : 0;
            if (N > 0) {
                pi.configPreferences = new ConfigurationInfo[N];
                p.configPreferences.toArray(pi.configPreferences);
            }
            N = p.reqFeatures != null ? p.reqFeatures.size() : 0;
            if (N > 0) {
                pi.reqFeatures = new FeatureInfo[N];
                p.reqFeatures.toArray(pi.reqFeatures);
            }
        }
        if ((flags & PackageManager.GET_ACTIVITIES) != 0) {
            final int N = p.activities.size();
            if (N > 0) {
                int num = 0;
                final ActivityInfo[] res = new ActivityInfo[N];
                for (int i = 0; i < N; i++) {
                    final VPackage.ActivityComponent a = p.activities.get(i);
                    res[num++] = generateActivityInfo(a, flags, state, userId);
                }
                pi.activities = res;
            }
        }
        if ((flags & PackageManager.GET_RECEIVERS) != 0) {
            final int N = p.receivers.size();
            if (N > 0) {
                int num = 0;
                final ActivityInfo[] res = new ActivityInfo[N];
                for (int i = 0; i < N; i++) {
                    final VPackage.ActivityComponent a = p.receivers.get(i);
                    res[num++] = generateActivityInfo(a, flags, state, userId);
                }
                pi.receivers = res;
            }
        }
        if ((flags & PackageManager.GET_SERVICES) != 0) {
            final int N = p.services.size();
            if (N > 0) {
                int num = 0;
                final ServiceInfo[] res = new ServiceInfo[N];
                for (int i = 0; i < N; i++) {
                    final VPackage.ServiceComponent s = p.services.get(i);
                    res[num++] = generateServiceInfo(s, flags, state, userId);
                }
                pi.services = res;
            }
        }
        if ((flags & PackageManager.GET_PROVIDERS) != 0) {
            final int N = p.providers.size();
            if (N > 0) {
                int num = 0;
                final ProviderInfo[] res = new ProviderInfo[N];
                for (int i = 0; i < N; i++) {
                    final VPackage.ProviderComponent pr = p.providers.get(i);
                    res[num++] = generateProviderInfo(pr, flags, state, userId);
                }
                pi.providers = res;
            }
        }
        if ((flags & PackageManager.GET_INSTRUMENTATION) != 0) {
            int N = p.instrumentation.size();
            if (N > 0) {
                pi.instrumentation = new InstrumentationInfo[N];
                for (int i = 0; i < N; i++) {
                    pi.instrumentation[i] = generateInstrumentationInfo(
                            p.instrumentation.get(i), flags);
                }
            }
        }
        if ((flags & PackageManager.GET_PERMISSIONS) != 0) {
            int N = p.permissions.size();
            if (N > 0) {
                pi.permissions = new PermissionInfo[N];
                for (int i = 0; i < N; i++) {
                    pi.permissions[i] = generatePermissionInfo(p.permissions.get(i), flags);
                }
            }
            N = p.requestedPermissions == null ? 0 : p.requestedPermissions.size();
            if (N > 0) {
                pi.requestedPermissions = new String[N];
                for (int i = 0; i < N; i++) {
                    final String perm = p.requestedPermissions.get(i);
                    pi.requestedPermissions[i] = perm;
                }
            }
        }
        if ((flags & PackageManager.GET_SIGNATURES) != 0) {
            int N = (p.mSignatures != null) ? p.mSignatures.length : 0;
            if (N > 0) {
                pi.signatures = new Signature[N];
                if (p.mSignatures != null && pi.signatures != null) { // lds
                    System.arraycopy(p.mSignatures, 0, pi.signatures, 0, N);
                }
            } else { // lds
                PackageInfo outInfo = PCore.get().getOutsidePackageInfo(p.packageName, PackageManager.GET_SIGNATURES);
                if (outInfo != null) {
                    pi.signatures = outInfo.signatures;
                }
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                && (flags & PackageManager.GET_SIGNING_CERTIFICATES) != 0) { // lds
            PackageInfo pkgInfo = PCore.get().getOutsidePackageInfo(pi.packageName, PackageManager.GET_SIGNING_CERTIFICATES);
            if (pkgInfo != null) {
                pi.signingInfo = pkgInfo.signingInfo;
                return pi;
            }
            // 4.0.2
            if (p.mSignatures != null) {
                SigningDetails detail = new SigningDetails();
                mirror.android.content.pm.PackageParser.SigningDetails.pastSigningCertificates.set(detail, p.mSignatures);
                mirror.android.content.pm.PackageParser.SigningDetails.signatures.set(detail, p.mSignatures);
                PackageInfoPie.signingInfo.set(pi, SigningInfo.ctor.newInstance(detail));
            }

            if (pi.signingInfo == null && pi.applicationInfo.sourceDir != null) {
                android.content.pm.SigningInfo info = PackageParserEx.getSigningInfo(p.packageName, new File(pi.applicationInfo.sourceDir));
                if (info != null) {
                    PackageParserEx.sSignCache.put(p.packageName, info);
                    pi.signingInfo = info;
                }
            }
            if (pi.signingInfo == null) {
                VLog.e(PackageParserEx.TAG, pi.packageName + " signingInfo is unavailable");
            }
        }
        return pi;
    }

    public static android.content.pm.SigningInfo getSigningInfo(String packageName, File fileSourceDir) { // 4.0.2
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return null;
        }

        if (PackageParserEx.sSignCache.get(packageName) != null) {
            return PackageParserEx.sSignCache.get(packageName);
        }

        PackageParser parse = PackageParserCompat.createParser(fileSourceDir);
        if (BuildCompat.isQ()) {
            parse.setCallback(new PackageParser.CallbackImpl(PCore.getPM()));
        }

        int flags = 0;

        try {
            PackageParser.Package pkg = PackageParserCompat.parsePackage(parse, fileSourceDir, 0);
            if (BuildCompat.isPie()) {
                flags = 0x10;
            }

            PackageParserCompat.collectCertificates(parse, pkg, flags);
            PackageInfo info = PackageParserCompat.generatePackageInfo(pkg, 0x8001040, fileSourceDir.lastModified(), fileSourceDir.lastModified());
            if (info != null && info.signingInfo != null) {
                return info.signingInfo;
            }
        } catch (Throwable throwable) {
            throwable.printStackTrace();
        }
        return null;
    }

    public static ApplicationInfo generateApplicationInfo(VPackage p, int flags,
                                                          PackageUserState state, int userId) {
        if (p == null) return null;
        if (!checkUseInstalledOrHidden(state, flags)) {
            return null;
        }
        // Make shallow copy so we can store the metadata/libraries safely
        ApplicationInfo ai = new ApplicationInfo(p.applicationInfo);
        if ((flags & PackageManager.GET_META_DATA) != 0) {
            ai.metaData = p.mAppMetaData;
        }
        initApplicationAsUser(ai, userId);
        return ai;
    }


    public static ActivityInfo generateActivityInfo(VPackage.ActivityComponent a, int flags,
                                                    PackageUserState state, int userId) {
        if (a == null) return null;
        if (!checkUseInstalledOrHidden(state, flags)) {
            return null;
        }
        // Make shallow copies so we can store the metadata safely
        ActivityInfo ai = new ActivityInfo(a.info);
        if ((flags & PackageManager.GET_META_DATA) != 0
                && (a.metaData != null)) {
            ai.metaData = a.metaData;
        }
        ai.applicationInfo = generateApplicationInfo(a.owner, flags, state, userId);
        return ai;
    }

    public static ServiceInfo generateServiceInfo(VPackage.ServiceComponent s, int flags,
                                                  PackageUserState state, int userId) {
        if (s == null) return null;
        if (!checkUseInstalledOrHidden(state, flags)) {
            return null;
        }
        ServiceInfo si = new ServiceInfo(s.info);
        // Make shallow copies so we can store the metadata safely
        if ((flags & PackageManager.GET_META_DATA) != 0 && s.metaData != null) {
            si.metaData = s.metaData;
        }
        si.applicationInfo = generateApplicationInfo(s.owner, flags, state, userId);
        return si;
    }

    public static ProviderInfo generateProviderInfo(VPackage.ProviderComponent p, int flags,
                                                    PackageUserState state, int userId) {
        if (p == null) return null;
        if (!checkUseInstalledOrHidden(state, flags)) {
            return null;
        }
        // Make shallow copies so we can store the metadata safely
        ProviderInfo pi = new ProviderInfo(p.info);
        if ((flags & PackageManager.GET_META_DATA) != 0
                && (p.metaData != null)) {
            pi.metaData = p.metaData;
        }

        if ((flags & PackageManager.GET_URI_PERMISSION_PATTERNS) == 0) {
            pi.uriPermissionPatterns = null;
        }
        pi.applicationInfo = generateApplicationInfo(p.owner, flags, state, userId);
        return pi;
    }

    public static InstrumentationInfo generateInstrumentationInfo(
            VPackage.InstrumentationComponent i, int flags) {
        if (i == null) return null;
        if ((flags & PackageManager.GET_META_DATA) == 0) {
            return i.info;
        }
        InstrumentationInfo ii = new InstrumentationInfo(i.info);
        ii.metaData = i.metaData;
        return ii;
    }

    public static PermissionInfo generatePermissionInfo(
            VPackage.PermissionComponent p, int flags) {
        if (p == null) return null;
        if ((flags & PackageManager.GET_META_DATA) == 0) {
            return p.info;
        }
        PermissionInfo pi = new PermissionInfo(p.info);
        pi.metaData = p.metaData;
        return pi;
    }

    public static PermissionGroupInfo generatePermissionGroupInfo(
            VPackage.PermissionGroupComponent pg, int flags) {
        if (pg == null) return null;
        if ((flags & PackageManager.GET_META_DATA) == 0) {
            return pg.info;
        }
        PermissionGroupInfo pgi = new PermissionGroupInfo(pg.info);
        pgi.metaData = pg.metaData;
        return pgi;
    }

    private static boolean checkUseInstalledOrHidden(PackageUserState state, int flags) {
        //noinspection deprecation
        return (state.installed && !state.hidden)
                || (flags & PackageManager.GET_UNINSTALLED_PACKAGES) != 0;
    }

}
