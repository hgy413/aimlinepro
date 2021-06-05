package com.aimline.pro.client;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.Application;
import android.app.Instrumentation;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.ContentProviderClient;
import android.content.ContentResolver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ServiceInfo;
import android.content.res.Configuration;
import android.os.Binder;
import android.os.Build;
import android.os.ConditionVariable;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Message;
import android.os.Process;
import android.os.StrictMode;

import com.aimline.pro.SandXposed;
import com.aimline.pro.client.core.CrashHandler;
import com.aimline.pro.client.core.InvocationStubManager;
import com.aimline.pro.client.core.SettingConfig;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.fixer.ContextFixer;
import com.aimline.pro.client.hook.delegate.AppInstrumentation;
import com.aimline.pro.client.hook.providers.ProviderHook;
import com.aimline.pro.client.hook.proxies.am.HCallbackStub;
import com.aimline.pro.client.hook.secondary.ProxyServiceFactory;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.client.ipc.VDeviceManager;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.client.ipc.VirtualStorageManager;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.feature.Features;
import com.aimline.pro.feature.LdsHookMethod;
import com.aimline.pro.helper.collection.ArrayMap;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.NativeLibraryHelperCompat;
import com.aimline.pro.helper.compat.StorageManagerCompat;
import com.aimline.pro.helper.compat.StrictModeCompat;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.ClientConfig;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.remote.PendingResultData;
import com.aimline.pro.remote.VDeviceConfig;

import java.io.File;
import java.lang.reflect.Field;
import java.security.Security;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import mirror.android.app.ActivityManagerNative;
import mirror.android.app.ActivityThread;
import mirror.android.app.ActivityThreadNMR1;
import mirror.android.app.ActivityThreadQ;
import mirror.android.app.ContextImpl;
import mirror.android.app.ContextImplKitkat;
import mirror.android.app.IActivityManager;
import mirror.android.app.LoadedApk;
import mirror.android.app.LoadedApkICS;
import mirror.android.app.LoadedApkKitkat;
import mirror.android.content.ContentProviderHolderOreo;
import mirror.android.content.pm.ApplicationInfoN;
import mirror.android.content.res.CompatibilityInfo;
import mirror.android.providers.Settings;
import mirror.android.renderscript.RenderScriptCacheDir;
import mirror.android.security.net.config.ApplicationConfig;
import mirror.android.view.CompatibilityInfoHolder;
import mirror.android.view.DisplayAdjustments;
import mirror.android.view.HardwareRenderer;
import mirror.android.view.RenderScript;
import mirror.android.view.ThreadedRenderer;
import mirror.android.webkit.WebViewFactory;
import mirror.com.android.internal.content.ReferrerIntent;
import mirror.dalvik.system.VMRuntime;
import mirror.huawei.android.app.HwApiCacheManagerEx;
import mirror.java.lang.ThreadGroupN;

import static com.aimline.pro.client.core.PCore.getConfig;
import static com.aimline.pro.helper.compat.ActivityManagerCompat.SERVICE_DONE_EXECUTING_ANON;
import static com.aimline.pro.helper.compat.ActivityManagerCompat.SERVICE_DONE_EXECUTING_START;
import static com.aimline.pro.helper.compat.ActivityManagerCompat.SERVICE_DONE_EXECUTING_STOP;
import static com.aimline.pro.os.VUserHandle.getUserId;
import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK;

/**
 *
 */

public final class PClient extends IVClient.Stub {

    private static final int NEW_INTENT = 11;
    private static final int RECEIVER = 12;
    private static final int FINISH_ACTIVITY = 13;
    private static final int CREATE_SERVICE = 14;
    private static final int SERVICE_ARGS = 15;
    private static final int STOP_SERVICE = 16;
    private static final int BIND_SERVICE = 17;
    private static final int UNBIND_SERVICE = 18;

    private static final String TAG = PClient.class.getSimpleName();

    @SuppressLint("StaticFieldLeak")
    private static final PClient gClient = new PClient();

    private final H mH = new H();
    private final ArrayMap<IBinder, Service> mServices = new ArrayMap<>();
    private Instrumentation mInstrumentation = AppInstrumentation.getDefault();
    private ClientConfig clientConfig;
    private AppBindData mBoundApplication;
    private Application mInitialApplication;
    private CrashHandler crashHandler;
    private InstalledAppInfo mAppInfo;
    private int mTargetSdkVersion;
    private ConditionVariable mBindingApplicationLock;

    public InstalledAppInfo getAppInfo() {
        return mAppInfo;
    }

    public static PClient get() {
        return gClient;
    }

    public boolean isAppUseOutsideAPK() {
        InstalledAppInfo appInfo = getAppInfo();
        return appInfo != null && appInfo.appMode == MODE_APP_USE_OUTSIDE_APK;
    }

    public VDeviceConfig getDeviceConfig() {
        return VDeviceManager.get().getDeviceConfig(getUserId(getVUid()));
    }

    public Application getCurrentApplication() {
        return mInitialApplication;
    }

    public String getCurrentPackage() {
        return mBoundApplication != null ?
                mBoundApplication.appInfo.packageName : VPackageManager.get().getNameForUid(getVUid());
    }

    public ApplicationInfo getCurrentApplicationInfo() {
        return mBoundApplication != null ? mBoundApplication.appInfo : null;
    }

    public int getCurrentTargetSdkVersion() {
        return mTargetSdkVersion == 0 ?
                PCore.get().getTargetSdkVersion()
                : mTargetSdkVersion;
    }

    // lds
    public String getCurrentPackageVersion() {
        return mBoundApplication == null ? null : VPackageManager.get().getPackageInfo(mBoundApplication.appInfo.packageName, 0, 0).versionCode + "";
    }

    public CrashHandler getCrashHandler() {
        return crashHandler;
    }

    public void setCrashHandler(CrashHandler crashHandler) {
        this.crashHandler = crashHandler;
    }

    public int getVUid() {
        if (clientConfig == null) {
            return 0;
        }
        return clientConfig.vuid;
    }

    public int getVUserHandle() {
        if (clientConfig == null) {
            return 0;
        }
        return VUserHandle.getUserId(clientConfig.vuid);
    }

    /**
     * $Px
     * 0-99
     */
    public int getVpid() {
        if (clientConfig == null) {
            return 0;
        }
        return clientConfig.vpid;
    }

    public int getBaseVUid() {
        if (clientConfig == null) {
            return 0;
        }
        return VUserHandle.getAppId(clientConfig.vuid);
    }

    public int getCallingVUid() {
        return VActivityManager.get().getCallingUid();
    }

    public ClassLoader getClassLoader(ApplicationInfo appInfo) {
        Context context = createPackageContext(appInfo.packageName);
        return context.getClassLoader();
    }

    private void sendMessage(int what, Object obj) {
        Message msg = Message.obtain();
        msg.what = what;
        msg.obj = obj;
        mH.sendMessage(msg);
    }

    @Override
    public IBinder getAppThread() {
        return ActivityThread.getApplicationThread.call(PCore.mainThread());
    }

    @Override
    public IBinder getToken() {
        if (clientConfig == null) {
            return null;
        }
        return clientConfig.token;
    }

    public ClientConfig getClientConfig() {
        return clientConfig;
    }

    @Override
    public boolean isAppRunning() {
        return mBoundApplication != null;
    }

    public void initProcess(ClientConfig clientConfig) {
        if (this.clientConfig != null) {
            throw new RuntimeException("reject init process: " + clientConfig.processName + ", this process is : " + this.clientConfig.processName);
        }
        this.clientConfig = clientConfig;
    }

    private void handleNewIntent(NewIntentData data) {
        Intent intent;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            intent = ReferrerIntent.ctor.newInstance(data.intent, data.creator);
        } else {
            intent = data.intent;
        }
        if (ActivityThread.performNewIntents != null) {
            ActivityThread.performNewIntents.call(
                    PCore.mainThread(),
                    data.token,
                    Collections.singletonList(intent)
            );
        } else if (ActivityThreadNMR1.performNewIntents != null){
            ActivityThreadNMR1.performNewIntents.call(
                    PCore.mainThread(),
                    data.token,
                    Collections.singletonList(intent),
                    true);
        } else {
            ActivityThreadQ.handleNewIntent.call(
                    PCore.mainThread(),
                    data.token,
                    Collections.singletonList(intent));
        }
    }

    public void bindApplication(final String packageName, final String processName) {
        if (clientConfig == null) {
            throw new RuntimeException("Unrecorded process: " + processName);
        }
        if (isAppRunning()) {
            return;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            if (mBindingApplicationLock != null) {
                mBindingApplicationLock.block();
                mBindingApplicationLock = null;
            } else {
                mBindingApplicationLock = new ConditionVariable();
            }
            VirtualRuntime.getUIHandler().post(new Runnable() {
                @Override
                public void run() {
                    bindApplicationNoCheck(packageName, processName);
                    ConditionVariable lock = mBindingApplicationLock;
                    mBindingApplicationLock = null;
                    if (lock != null) {
                        lock.open();
                    }
                }
            });
            if (mBindingApplicationLock != null) {
                mBindingApplicationLock.block();
            }
        } else {
            bindApplicationNoCheck(packageName, processName);
        }
    }


    private void bindApplicationNoCheck(String packageName, String processName) {
        if (isAppRunning()) {
            return;
        }
        if (processName == null) {
            processName = packageName;
        }
        try {
            setupUncaughtHandler();
        } catch (Throwable e) {
            e.printStackTrace();
        }
        final int userId = getUserId(getVUid());
        try {
            fixInstalledProviders();
        } catch (Throwable e) {
            e.printStackTrace();
        }
        VDeviceConfig deviceConfig = getDeviceConfig();
        VDeviceManager.get().applyBuildProp(deviceConfig);
        final boolean is32Bit = PCore.get().is32BitEngine();
        ActivityThread.mInitialApplication.set(
                PCore.mainThread(),
                null
        );
        AppBindData data = new AppBindData();
        InstalledAppInfo info = PCore.get().getInstalledAppInfo(packageName, 0);
        if (info == null) {
            new Exception("app not exist").printStackTrace();
            Process.killProcess(0);
            System.exit(0);
        }
        mAppInfo = info;
        data.appInfo = VPackageManager.get().getApplicationInfo(packageName, 0, userId);
        data.processName = processName;
        data.providers = VPackageManager.get().queryContentProviders(processName, getVUid(), PackageManager.GET_META_DATA);
        mTargetSdkVersion = data.appInfo.targetSdkVersion;
        VLog.i(TAG, "Binding application %s (%s [%d])", data.appInfo.packageName, data.processName, Process.myPid());
        mBoundApplication = data;
        VirtualRuntime.setupRuntime(data.processName, data.appInfo);
        if (PCore.get().is32BitEngine()) {
            File apkFile = new File(info.getApkPath());
            File libDir = new File(data.appInfo.nativeLibraryDir);
            if (!apkFile.exists()) {
                PCore.get().requestCopyPackage32(packageName);
            }
            if (!libDir.exists()) { // lds
                NativeLibraryHelperCompat.copyNativeBinaries(apkFile, libDir);
            }
        }
        int targetSdkVersion = data.appInfo.targetSdkVersion;
        if (targetSdkVersion < Build.VERSION_CODES.GINGERBREAD) {
            StrictMode.ThreadPolicy newPolicy = new StrictMode.ThreadPolicy.Builder(StrictMode.getThreadPolicy()).permitNetwork().build();
            StrictMode.setThreadPolicy(newPolicy);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            if (PCore.get().getTargetSdkVersion() >= Build.VERSION_CODES.N
                    && targetSdkVersion < Build.VERSION_CODES.N) {
                StrictModeCompat.disableDeathOnFileUriExposure();
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP && targetSdkVersion < Build.VERSION_CODES.LOLLIPOP) {
            mirror.android.os.Message.updateCheckRecycle.call(targetSdkVersion);
        }
        AlarmManager alarmManager = (AlarmManager) PCore.get().getContext().getSystemService(Context.ALARM_SERVICE);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
            if (mirror.android.app.AlarmManager.mTargetSdkVersion != null) {
                try {
                    mirror.android.app.AlarmManager.mTargetSdkVersion.set(alarmManager, targetSdkVersion);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        //tmp dir
        if (is32Bit) {
            System.setProperty("java.io.tmpdir",
                    new File(VEnvironment.getDataUserPackageDirectory32(userId, info.packageName), "cache").getAbsolutePath());
        } else {
            System.setProperty("java.io.tmpdir",
                    new File(VEnvironment.getDataUserPackageDirectory(userId, info.packageName), "cache").getAbsolutePath());
        }
        ProNEngine.launchEngine();
        if (getConfig().isEnableIORedirect()) {
            if (PCore.get().isIORelocateWork()) {
                startIORelocater(info, is32Bit);
            } else {
                VLog.w(TAG, "IO Relocate verify fail.");
            }
        }
        Object mainThread = PCore.mainThread();
        ProNEngine.startDexOverride();
        initDataStorage(is32Bit, userId, packageName);
        Context context = createPackageContext(data.appInfo.packageName);
        File codeCacheDir;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            codeCacheDir = context.getCodeCacheDir();
        } else {
            codeCacheDir = context.getCacheDir();
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            if (HardwareRenderer.setupDiskCache != null) {
                HardwareRenderer.setupDiskCache.call(codeCacheDir);
            }
        } else {
            if (ThreadedRenderer.setupDiskCache != null) {
                ThreadedRenderer.setupDiskCache.call(codeCacheDir);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (RenderScriptCacheDir.setupDiskCache != null) {
                RenderScriptCacheDir.setupDiskCache.call(codeCacheDir);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
            if (RenderScript.setupDiskCache != null) {
                RenderScript.setupDiskCache.call(codeCacheDir);
            }
        }
        mBoundApplication.info = ContextImpl.mPackageInfo.get(context);
        Object thread = PCore.mainThread();
        Object boundApp = mirror.android.app.ActivityThread.mBoundApplication.get(thread);
        mirror.android.app.ActivityThread.AppBindData.appInfo.set(boundApp, data.appInfo);
        mirror.android.app.ActivityThread.AppBindData.processName.set(boundApp, data.processName);
        mirror.android.app.ActivityThread.AppBindData.instrumentationName.set(
                boundApp,
                new ComponentName(data.appInfo.packageName, Instrumentation.class.getName())
        );
        mirror.android.app.ActivityThread.AppBindData.info.set(boundApp, data.info);
        ActivityThread.AppBindData.providers.set(boundApp, data.providers);
        if (LoadedApk.mSecurityViolation != null) {
            LoadedApk.mSecurityViolation.set(mBoundApplication.info, false);
        }
        if (VMRuntime.setTargetSdkVersion != null) {
            VMRuntime.setTargetSdkVersion.call(VMRuntime.getRuntime.call(), data.appInfo.targetSdkVersion);
        }
        Configuration configuration = context.getResources().getConfiguration();
        Object compatInfo = null;
        if (CompatibilityInfo.ctor != null) {
            compatInfo = CompatibilityInfo.ctor.newInstance(data.appInfo, configuration.screenLayout, configuration.smallestScreenWidthDp, false);
        }
        if (CompatibilityInfo.ctorLG != null) {
            compatInfo = CompatibilityInfo.ctorLG.newInstance(data.appInfo, configuration.screenLayout, configuration.smallestScreenWidthDp, false, 0);
        }

        if (compatInfo != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
                    DisplayAdjustments.setCompatibilityInfo.call(ContextImplKitkat.mDisplayAdjustments.get(context), compatInfo);
                }
                DisplayAdjustments.setCompatibilityInfo.call(LoadedApkKitkat.mDisplayAdjustments.get(mBoundApplication.info), compatInfo);
            } else {
                CompatibilityInfoHolder.set.call(LoadedApkICS.mCompatibilityInfo.get(mBoundApplication.info), compatInfo);
            }
        }

        // lds
        if ((BuildCompat.isQ()) && !PCore.get().is32BitEngine()) {
            SandXposed.initForXposed(context, processName);
        }

        try {
            if (Build.VERSION.SDK_INT >= 30) {
                if (Features.mLog) {
                    VLog.d(TAG, "bindApplicationNoCheck before: providers %s", Arrays.toString(Security.getProviders()));
                }

                int networkSecurityConfigRes = ApplicationInfoN.networkSecurityConfigRes(data.appInfo);
                ApplicationInfo applicationInfo = PCore.get().getApplicationInfo();
                int hostNetworkSecurityConfigRes = applicationInfo == null ? 0 : ApplicationInfoN.networkSecurityConfigRes(applicationInfo);
                VLog.v(TAG, "bindApplicationNoCheck: setDefaultInstance " + ApplicationConfig.setDefaultInstance + ", networkSecurityConfigRes " + networkSecurityConfigRes + ", hostNetworkSecurityConfigRes " + hostNetworkSecurityConfigRes, new Object[0]);
                if (networkSecurityConfigRes != 0 || hostNetworkSecurityConfigRes != 0) {
                    ApplicationConfig.sInstance(null);
                    ApplicationConfig.setDefaultInstance(null);
                }

                if (Features.mLog) {
                    VLog.d(TAG, "bindApplicationNoCheck after: providers %s", Arrays.toString(Security.getProviders()));
                }
            }
        } catch (Exception e) {
            if (Features.mLog) {
                VLog.e(TAG, "install network security config failed", e);
            }
        }

        fixHwApiCache();
        PCore.get().getAppCallback().beforeStartApplication(packageName, processName, context); // my
        try {
            LoadedApk.getClassLoader.call(data.info);
            mInitialApplication = LoadedApk.makeApplication.call(data.info, false, null);
        } catch (Throwable e) {
            throw new RuntimeException("Unable to makeApplication", e);
        }

        mirror.android.app.ActivityThread.mInitialApplication.set(mainThread, mInitialApplication);
        ContextFixer.fixContext(mInitialApplication);
        if (Build.VERSION.SDK_INT >= 24 && "com.tencent.mm:recovery".equals(processName)) {
            fixWeChatRecovery(mInitialApplication);
        }
        setGmsPrefs(context, packageName);
        /*
         * Support Atlas plugin framework
         * see:
         * https://github.com/alibaba/atlas/blob/master/atlas-core/src/main/java/android/taobao/atlas/bridge/BridgeApplicationDelegate.java
         */
        List<ProviderInfo> providers = ActivityThread.AppBindData.providers.get(boundApp);
        if (providers != null && !providers.isEmpty()) {
            installContentProviders(mInitialApplication, providers);
        }
        LdsHookMethod.start();  // lds
        PCore.get().getAppCallback().beforeApplicationCreate(packageName, processName, mInitialApplication); // my
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                WebViewFactory.sDataDirectorySuffix.set("_multi_" + VUserHandle.myUserId());
            }
            mInstrumentation.callApplicationOnCreate(mInitialApplication);
            InvocationStubManager.getInstance().checkEnv(HCallbackStub.class);
            Application createdApp = ActivityThread.mInitialApplication.get(mainThread);
            if (createdApp != null) {
                mInitialApplication = createdApp;
            }
        } catch (Exception e) {
            if (!mInstrumentation.onException(mInitialApplication, e)) {
                throw new RuntimeException("Unable to create application " + data.appInfo.name + ": " + e.toString(), e);
            }
        }
        PCore.get().getAppCallback().afterApplicationCreate(packageName, processName, mInitialApplication); // my
        VActivityManager.get().appDoneExecuting(info.packageName);
    }

    public final void setGmsPrefs(Context context, String pkg) {
        if("com.android.vending".equals(pkg)) {
            try {
                context.getSharedPreferences("vending_preferences", 0).edit().putBoolean("notify_updates", false).putBoolean("notify_updates_completion", false).apply();
                context.getSharedPreferences("finsky", 0).edit().putBoolean("auto_update_enabled", false).apply();
            } catch(Throwable v0) {
                //
            }
        }

        if("com.google.android.gms".equals(pkg)) {
            try {
                context.getSharedPreferences("googlecast-setting-prefs", 0).edit().putBoolean("googlecast-isEnabled", false).apply();
                context.getSharedPreferences("gms_chimera_phenotype_flags", 0).edit().putBoolean("enable_usage_reporting", false).putBoolean("CommonAnalytics__system_health_log_post_chimera_update_enabled", false).putBoolean("CommonAnalytics__system_health_log_post_gservice_update_enabled", false).putBoolean("CommonAnalytics__system_health_log_post_gms_core_update_enabled", false).putBoolean("ClientLogging__enable_client_logging", false).apply();
                context.getSharedPreferences("MediastoreIndexerSharedPrefs", 0).edit().putBoolean("id_based_mediastore_indexing_enabled", false).putBoolean("non_media_files_indexing_enabled", false).putBoolean("audio_media_files_indexing_enabled", false).apply();
            } catch(Throwable v4) {
                //
            }
        }
    }

    private void initDataStorage(boolean is32bit, int userId, String pkg) {
        // ensure dir created
        if (is32bit) {
            VEnvironment.getDataUserPackageDirectory32(userId, pkg);
            VEnvironment.getDeDataUserPackageDirectory32(userId, pkg);
        } else {
            VEnvironment.getDataUserPackageDirectory(userId, pkg);
            VEnvironment.getDeDataUserPackageDirectory(userId, pkg);
        }
    }


    private void fixWeChatRecovery(Application app) {
        try {
            Field field = app.getClassLoader().loadClass("com.tencent.recovery.Recovery").getField("context");
            field.setAccessible(true);
            if (field.get(null) != null) {
                return;
            }
            field.set(null, app.getBaseContext());
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    private void setupUncaughtHandler() {
        ThreadGroup root = Thread.currentThread().getThreadGroup();
        while (root.getParent() != null) {
            root = root.getParent();
        }
        ThreadGroup newRoot = new RootThreadGroup(root);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            final List<ThreadGroup> groups = mirror.java.lang.ThreadGroup.groups.get(root);
            //noinspection SynchronizationOnLocalVariableOrMethodParameter
            synchronized (groups) {
                List<ThreadGroup> newGroups = new ArrayList<>(groups);
                newGroups.remove(newRoot);
                mirror.java.lang.ThreadGroup.groups.set(newRoot, newGroups);
                groups.clear();
                groups.add(newRoot);
                mirror.java.lang.ThreadGroup.groups.set(root, groups);
                for (ThreadGroup group : newGroups) {
                    if (group == newRoot) {
                        continue;
                    }
                    mirror.java.lang.ThreadGroup.parent.set(group, newRoot);
                }
            }
        } else {
            final ThreadGroup[] groups = ThreadGroupN.groups.get(root);
            //noinspection SynchronizationOnLocalVariableOrMethodParameter
            synchronized (groups) {
                ThreadGroup[] newGroups = groups.clone();
                ThreadGroupN.groups.set(newRoot, newGroups);
                ThreadGroupN.groups.set(root, new ThreadGroup[]{newRoot});
                for (Object group : newGroups) {
                    if (group == null) {
                        continue;
                    }
                    if (group == newRoot) {
                        continue;
                    }
                    ThreadGroupN.parent.set(group, newRoot);
                }
                ThreadGroupN.ngroups.set(root, 1);
            }
        }
    }


    @SuppressLint("SdCardPath")
    private void startIORelocater(InstalledAppInfo info, boolean is32bit) {
        String packageName = info.packageName;
        int userId = VUserHandle.myUserId();
        String dataDir, de_dataDir, libPath;
        if (is32bit) {
            dataDir = VEnvironment.getDataUserPackageDirectory32(userId, packageName).getPath();
            de_dataDir = VEnvironment.getDeDataUserPackageDirectory32(userId, packageName).getPath();
            libPath = VEnvironment.getAppLibDirectory32(packageName).getAbsolutePath();
        } else {
            dataDir = VEnvironment.getDataUserPackageDirectory(userId, packageName).getPath();
            de_dataDir = VEnvironment.getDeDataUserPackageDirectory(userId, packageName).getPath();
            libPath = VEnvironment.getAppLibDirectory(packageName).getAbsolutePath();
        }
        VDeviceConfig deviceConfig = getDeviceConfig();
        if (deviceConfig.enable) {
            File wifiMacAddressFile = getDeviceConfig().getWifiFile(userId, is32bit);
            if (wifiMacAddressFile != null && wifiMacAddressFile.exists()) {
                String wifiMacAddressPath = wifiMacAddressFile.getPath();
                ProNEngine.redirectFile("/sys/class/net/wlan0/address", wifiMacAddressPath);
                ProNEngine.redirectFile("/sys/class/net/eth0/address", wifiMacAddressPath);
                ProNEngine.redirectFile("/sys/class/net/wifi/address", wifiMacAddressPath);
            }
        }
        LinuxCompat.forgeProcDriver(is32bit);
        File dataAppPkgDir,sysDir,odexFile;
        if (PCore.getConfig().isHostIntent()) { // lds
            if (is32bit) {
                odexFile = VEnvironment.getOdexFile32(packageName);
                sysDir = VEnvironment.getSystemDirectory32(userId);
                dataAppPkgDir = VEnvironment.getDataAppPackageDirectory32(packageName);
            } else {
                odexFile = VEnvironment.getOdexFile(packageName);
                sysDir = VEnvironment.getSystemDirectory(userId);
                dataAppPkgDir = VEnvironment.getDataAppPackageDirectory(packageName);
            }
            ProNEngine.whitelistFile(odexFile.getPath());
            ProNEngine.whitelistFile(odexFile.getAbsolutePath());
            ProNEngine.whitelist(sysDir.getPath());
            ProNEngine.whitelist(sysDir.getAbsolutePath());
            ProNEngine.whitelist(dataAppPkgDir.getPath());
            ProNEngine.whitelist(dataAppPkgDir.getAbsolutePath());
            File dataDirFile = new File(dataDir);
            ProNEngine.whitelist(dataDirFile.getPath());
            ProNEngine.whitelist(dataDirFile.getAbsolutePath());
            File v10_2 = new File(PCore.get().getContext().getApplicationInfo().dataDir);
            ProNEngine.forbid(v10_2.getPath(), false);
            ProNEngine.forbid(v10_2.getAbsolutePath(), false);
        }

        ProNEngine.whitelist(VEnvironment.getUserAppLibDirectory(userId, packageName).getPath());
        ProNEngine.whitelist("/dev/");
        ProNEngine.redirectDirectory("/tmp/", new File(dataDir, "cache").getAbsolutePath());
        ProNEngine.redirectDirectory("/data/data/" + packageName, dataDir);
        ProNEngine.redirectDirectory("/data/user/0/" + packageName, dataDir);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ProNEngine.redirectDirectory("/data/user_de/" + VUserHandle.realUserId() + "/" + packageName, de_dataDir);
        }

        SettingConfig.AppLibConfig appLibConfig = getConfig().getAppLibConfig(packageName);
        if (appLibConfig == SettingConfig.AppLibConfig.UseRealLib) {
            if (info.appMode != MODE_APP_USE_OUTSIDE_APK
                    || !PCore.get().isOutsideInstalled(info.packageName)) {
                appLibConfig = SettingConfig.AppLibConfig.UseOwnLib;
            }
        }
        ProNEngine.whitelist("/data/data/" + packageName + "/lib/");
        ProNEngine.whitelist("/data/user/0/" + packageName + "/lib/");
        if(appLibConfig == SettingConfig.AppLibConfig.UseOwnLib) {
            ProNEngine.redirectDirectory("/data/data/" + packageName + "/lib/", libPath);
            ProNEngine.redirectDirectory("/data/user/0/" + packageName + "/lib/", libPath);
        }

        VirtualStorageManager vsManager = VirtualStorageManager.get();
        String vsPath = vsManager.getVirtualStorage(info.packageName, userId);
        boolean enable = vsManager.isVirtualStorageEnable(info.packageName, userId);
        if (enable && vsPath != null) {
            File vsDirectory = new File(vsPath);
            if (vsDirectory.exists() || vsDirectory.mkdirs()) {
                HashSet<String> mountPoints = getMountPoints();
                for (String mountPoint : mountPoints) {
                    ProNEngine.redirectDirectory(mountPoint, vsPath);
                }
            }
        }
        if (Build.VERSION.SDK_INT >= 30 && (SpecialComponentList.isInstargamAppSetContains(info.packageName))) {
            NativeHook.init(PCore.get().getContext(), userId, packageName);
        }
        ProNEngine.enableIORedirect(info);
    }

    private void forbidHost() {
        ActivityManager am = (ActivityManager) PCore.get().getContext().getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
            if (info.pid == Process.myPid()) {
                continue;
            }
            if (info.uid != PCore.get().myUid()) {
                continue;
            }
            if (VActivityManager.get().isAppPid(info.pid)) {
                continue;
            }
            if (info.processName.startsWith(StubManifest.PACKAGE_NAME)
                    || StubManifest.PACKAGE_NAME_32BIT != null
                    && info.processName.startsWith(StubManifest.PACKAGE_NAME_32BIT)) {
                ProNEngine.forbid("/proc/" + info.pid + "/maps", true);
                ProNEngine.forbid("/proc/" + info.pid + "/cmdline", true);
            }
        }
    }

    @SuppressLint("SdCardPath")
    private HashSet<String> getMountPoints() {
        HashSet<String> mountPoints = new HashSet<>(3);
        mountPoints.add("/mnt/sdcard/");
        mountPoints.add("/sdcard/");
        mountPoints.add("/storage/emulated/0/");
        String[] points = StorageManagerCompat.getAllPoints(PCore.get().getContext());
        if (points != null) {
            Collections.addAll(mountPoints, points);
        }
        return mountPoints;

    }

    private Context createPackageContext(String packageName) {
        try {
            Context hostContext = PCore.get().getContext();
            return hostContext.createPackageContext(packageName, Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
            VirtualRuntime.crash(e);
        }
        throw new RuntimeException();
    }

    private void installContentProviders(Context app, List<ProviderInfo> providers) {
        long origId = Binder.clearCallingIdentity();
        Object mainThread = PCore.mainThread();
        try {
            for (ProviderInfo cpi : providers) {
                try {
                    ActivityThread.installProvider(mainThread, app, cpi, null);
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
        } finally {
            Binder.restoreCallingIdentity(origId);
        }
    }

    @Override
    public IBinder acquireProviderClient(ProviderInfo info) {
        if (!isAppRunning()) {
            PClient.get().bindApplication(info.packageName, info.processName);
        }
        if (PClient.get().getCurrentApplication() == null) {
            return null;
        }
        IInterface provider = null;
        String[] authorities = info.authority.split(";");
        String authority = authorities.length == 0 ? info.authority : authorities[0];
        ContentResolver resolver = PCore.get().getContext().getContentResolver();
        ContentProviderClient client = null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                client = resolver.acquireUnstableContentProviderClient(authority);
            } else {
                client = resolver.acquireContentProviderClient(authority);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (client != null) {
            provider = mirror.android.content.ContentProviderClient.mContentProvider.get(client);
            client.release();
            return provider == null ? null : provider.asBinder(); // lds
        }
        return null;
    }

    private void fixInstalledProviders() {
        clearSettingProvider();
        //noinspection unchecked
        Map<Object, Object> clientMap = ActivityThread.mProviderMap.get(PCore.mainThread());
        for (Map.Entry<Object, Object> e : clientMap.entrySet()) {
            Object clientRecord = e.getValue();
            if (BuildCompat.isOreo()) {
                IInterface provider = ActivityThread.ProviderClientRecordJB.mProvider.get(clientRecord);
                Object holder = ActivityThread.ProviderClientRecordJB.mHolder.get(clientRecord);
                if (holder == null) {
                    continue;
                }
                ProviderInfo info = ContentProviderHolderOreo.info.get(holder);
                if (!info.authority.startsWith(StubManifest.STUB_CP_AUTHORITY)) {
                    provider = ProviderHook.createProxy(true, info.authority, provider);
                    ActivityThread.ProviderClientRecordJB.mProvider.set(clientRecord, provider);
                    ContentProviderHolderOreo.provider.set(holder, provider);
                }
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                IInterface provider = ActivityThread.ProviderClientRecordJB.mProvider.get(clientRecord);
                Object holder = ActivityThread.ProviderClientRecordJB.mHolder.get(clientRecord);
                if (holder == null) {
                    continue;
                }
                ProviderInfo info = IActivityManager.ContentProviderHolder.info.get(holder);
                if (!info.authority.startsWith(StubManifest.STUB_CP_AUTHORITY)) {
                    provider = ProviderHook.createProxy(true, info.authority, provider);
                    ActivityThread.ProviderClientRecordJB.mProvider.set(clientRecord, provider);
                    IActivityManager.ContentProviderHolder.provider.set(holder, provider);
                }
            } else {
                String authority = ActivityThread.ProviderClientRecord.mName.get(clientRecord);
                IInterface provider = ActivityThread.ProviderClientRecord.mProvider.get(clientRecord);
                if (provider != null && !authority.startsWith(StubManifest.STUB_CP_AUTHORITY)) {
                    provider = ProviderHook.createProxy(true, authority, provider);
                    ActivityThread.ProviderClientRecord.mProvider.set(clientRecord, provider);
                }
            }
        }
    }

    private void clearSettingProvider() {
        Object cache;
        cache = Settings.System.sNameValueCache.get();
        if (cache != null) {
            clearContentProvider(cache);
        }
        cache = Settings.Secure.sNameValueCache.get();
        if (cache != null) {
            clearContentProvider(cache);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1 && Settings.Global.TYPE != null) {
            cache = Settings.Global.sNameValueCache.get();
            if (cache != null) {
                clearContentProvider(cache);
            }
        }
    }

    private static void clearContentProvider(Object cache) {
        if (BuildCompat.isOreo()) {
            Object holder = Settings.NameValueCacheOreo.mProviderHolder.get(cache);
            if (holder != null) {
                Settings.ContentProviderHolder.mContentProvider.set(holder, null);
            }
        } else {
            Settings.NameValueCache.mContentProvider.set(cache, null);
        }
    }

    @Override
    public void finishActivity(IBinder token) {
        sendMessage(FINISH_ACTIVITY, token);
    }

    @Override
    public void scheduleNewIntent(String creator, IBinder token, Intent intent) {
        NewIntentData data = new NewIntentData();
        data.creator = creator;
        data.token = token;
        data.intent = intent;
        sendMessage(NEW_INTENT, data);
    }

    @Override
    public void scheduleReceiver(String processName, ComponentName component, Intent intent, PendingResultData pendingResult) {
        ReceiverData receiverData = new ReceiverData();
        receiverData.pendingResult = pendingResult;
        receiverData.intent = intent;
        receiverData.component = component;
        receiverData.processName = processName;
        sendMessage(RECEIVER, receiverData);
    }

    @Override
    public void scheduleCreateService(IBinder token, ServiceInfo info) {
        CreateServiceData data = new CreateServiceData();
        data.token = token;
        data.info = info;
        sendMessage(CREATE_SERVICE, data);
    }

    @Override
    public void scheduleBindService(IBinder token, Intent intent, boolean rebind) {
        BindServiceData data = new BindServiceData();
        data.token = token;
        data.intent = intent;
        data.rebind = rebind;
        sendMessage(BIND_SERVICE, data);
    }

    @Override
    public void scheduleUnbindService(IBinder token, Intent intent) {
        BindServiceData data = new BindServiceData();
        data.token = token;
        data.intent = intent;
        sendMessage(UNBIND_SERVICE, data);
    }

    @Override
    public void scheduleServiceArgs(IBinder token, int startId, Intent args) {
        ServiceArgsData data = new ServiceArgsData();
        data.token = token;
        data.startId = startId;
        data.args = args;
        sendMessage(SERVICE_ARGS, data);
    }


    @Override
    public void scheduleStopService(IBinder token) {
        sendMessage(STOP_SERVICE, token);
    }


    private void handleReceiver(ReceiverData data) {
        BroadcastReceiver.PendingResult result = data.pendingResult.build(); // lds
        try {
            if (!isAppRunning()) { // lds
                bindApplication(data.component.getPackageName(), data.processName);
            }
            Context context = mInitialApplication.getBaseContext();
            Context receiverContext = ContextImpl.getReceiverRestrictedContext.call(context);
            String className = data.component.getClassName();
            ClassLoader classLoader = LoadedApk.getClassLoader.call(mBoundApplication.info);
            BroadcastReceiver receiver = (BroadcastReceiver) classLoader.loadClass(className).newInstance();
            mirror.android.content.BroadcastReceiver.setPendingResult.call(receiver, result);
            data.intent.setExtrasClassLoader(context.getClassLoader());
            if (data.intent.getComponent() == null) {
                data.intent.setComponent(data.component);
            }
            receiver.onReceive(receiverContext, data.intent);
            if (mirror.android.content.BroadcastReceiver.getPendingResult.call(receiver) != null) {
                result.finish(); // todo ludashi modify
            }
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to start receiver " + data.component
                            + ": " + e.toString(), e);
        }
        VActivityManager.get().broadcastFinish(data.pendingResult.mToken);
    }

    public ClassLoader getClassLoader() {
        return LoadedApk.getClassLoader.call(mBoundApplication.info);
    }

    private void handleCreateService(CreateServiceData data) {
        ServiceInfo info = data.info;
        if (!isAppRunning()) {
            bindApplication(info.packageName, info.processName);
        }
        ClassLoader classLoader = LoadedApk.getClassLoader.call(mBoundApplication.info);
        Service service;
        try {
            service = (Service) classLoader.loadClass(info.name).newInstance();
        } catch (Exception e) {
            VLog.e(TAG, e);
            return;
        }
        try {
            Context context = PCore.get().getContext().createPackageContext(
                    data.info.packageName,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY
            );
            ContextImpl.setOuterContext.call(context, service);
            mirror.android.app.Service.attach.call(
                    service,
                    context,
                    PCore.mainThread(),
                    info.name,
                    clientConfig.token,
                    mInitialApplication,
                    ActivityManagerNative.getDefault.call()
            );
            ContextFixer.fixContext(service);
            service.onCreate();
            mServices.put(data.token, service);
            VActivityManager.get().serviceDoneExecuting(data.token, SERVICE_DONE_EXECUTING_ANON, 0, 0);
        } catch (Exception e) {
            VLog.e(TAG, e);
        }
    }

    private void handleBindService(BindServiceData data) {
        Service s = mServices.get(data.token);
        if (s != null) {
            try {
                data.intent.setExtrasClassLoader(s.getClassLoader());
                if (!data.rebind) {
                    IBinder binder = s.onBind(data.intent);
                    VActivityManager.get().publishService(data.token, data.intent, binder);
                } else {
                    s.onRebind(data.intent);
                    VActivityManager.get().serviceDoneExecuting(
                            data.token, SERVICE_DONE_EXECUTING_ANON, 0, 0);
                }
            } catch (Exception e) {
                VLog.e(TAG, e);
            }
        }
    }

    private void handleUnbindService(BindServiceData data) {
        Service s = mServices.get(data.token);
        if (s != null) {
            try {
                data.intent.setExtrasClassLoader(s.getClassLoader());
                boolean doRebind = s.onUnbind(data.intent);
                if (doRebind) {
                    VActivityManager.get().unbindFinished(
                            data.token, data.intent, true);
                } else {
                    VActivityManager.get().serviceDoneExecuting(
                            data.token, SERVICE_DONE_EXECUTING_ANON, 0, 0);
                }
            } catch (Exception e) {
                VLog.e(TAG, e);
            }
        }
    }

    private void handleServiceArgs(ServiceArgsData data) {
        Service s = mServices.get(data.token);
        if (s != null) {
            try {
                if (data.args != null) {
                    data.args.setExtrasClassLoader(s.getClassLoader());
                }
                int res;
                if (!data.taskRemoved) {
                    res = s.onStartCommand(data.args, data.flags, data.startId);
                } else {
                    s.onTaskRemoved(data.args);
                    res = 0;
                }
                VActivityManager.get().serviceDoneExecuting(
                        data.token, SERVICE_DONE_EXECUTING_START, data.startId, res);
            } catch (Exception e) {
                VLog.e(TAG, e);
            }
        }
    }

    private void handleStopService(IBinder token) {
        Service s = mServices.remove(token);
        if (s != null) {
            try {
                s.onDestroy();
                VActivityManager.get().serviceDoneExecuting(
                        token, SERVICE_DONE_EXECUTING_STOP, 0, 0);
            } catch (Exception e) {
                if (!mInstrumentation.onException(s, e)) {
                    VLog.e(TAG, e);
                }
            }
        }
    }


    public Service createService(ServiceInfo info, IBinder token) {
        if (!isAppRunning()) {
            bindApplication(info.packageName, info.processName);
        }
        ClassLoader classLoader = LoadedApk.getClassLoader.call(mBoundApplication.info);
        Service service;
        try {
            service = (Service) classLoader.loadClass(info.name).newInstance();
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to instantiate service " + info.name
                            + ": " + e.toString(), e);
        }
        try {
            Context context = PCore.get().getContext().createPackageContext(
                    info.packageName,
                    Context.CONTEXT_INCLUDE_CODE | Context.CONTEXT_IGNORE_SECURITY
            );
            ContextImpl.setOuterContext.call(context, service);
            mirror.android.app.Service.attach.call(
                    service,
                    context,
                    PCore.mainThread(),
                    info.name,
                    token,
                    mInitialApplication,
                    ActivityManagerNative.getDefault.call()
            );
            ContextFixer.fixContext(service);
            service.onCreate();
            return service;
        } catch (Exception e) {
            throw new RuntimeException(
                    "Unable to create service " + info.name
                            + ": " + e.toString(), e);
        }
    }

    @Override
    public IBinder createProxyService(ComponentName component, IBinder binder) {
        return ProxyServiceFactory.getProxyService(getCurrentApplication(), component, binder);
    }

    @Override
    public String getDebugInfo() {
        return VirtualRuntime.getProcessName();
    }


    private static class RootThreadGroup extends ThreadGroup {

        RootThreadGroup(ThreadGroup parent) {
            super(parent, "VA");
        }

        @Override
        public void uncaughtException(Thread t, Throwable e) {
            CrashHandler handler = PClient.gClient.crashHandler;
            if (handler != null) {
                handler.handleUncaughtException(t, e);
            } else {
                VLog.e("uncaught", e);
                System.exit(0);
            }
        }
    }

    private final class NewIntentData {
        String creator;
        IBinder token;
        Intent intent;
    }

    private final class AppBindData {
        String processName;
        ApplicationInfo appInfo;
        List<ProviderInfo> providers;
        Object info;
    }

    private final class ReceiverData {
        PendingResultData pendingResult; // todo ludashi modify
        Intent intent;
        ComponentName component;
        String processName;
    }

    static final class CreateServiceData {
        IBinder token;
        ServiceInfo info;
    }

    static final class BindServiceData {
        IBinder token;
        Intent intent;
        boolean rebind;
    }

    static final class ServiceArgsData {
        IBinder token;
        boolean taskRemoved;
        int startId;
        int flags;
        Intent args;
    }

    @SuppressLint("HandlerLeak")
    private class H extends Handler {

        private H() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(Message msg) {
            try {
                switch (msg.what) {
                    case NEW_INTENT: {
                        handleNewIntent((NewIntentData) msg.obj);
                        break;
                    }
                    case RECEIVER: {
                        handleReceiver((ReceiverData) msg.obj);
                        break;
                    }
                    case FINISH_ACTIVITY: {
                        VActivityManager.get().finishActivity((IBinder) msg.obj);
                        break;
                    }
                    case CREATE_SERVICE: {
                        handleCreateService((CreateServiceData) msg.obj);
                        break;
                    }
                    case SERVICE_ARGS: {
                        handleServiceArgs((ServiceArgsData) msg.obj);
                        break;
                    }
                    case STOP_SERVICE: {
                        handleStopService((IBinder) msg.obj);
                        break;
                    }
                    case BIND_SERVICE: {
                        handleBindService((BindServiceData) msg.obj);
                        break;
                    }
                    case UNBIND_SERVICE: {
                        handleUnbindService((BindServiceData) msg.obj);
                        break;
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                getCrashHandler().handle(e);
            }
        }
    }

    // lds
    private void fixHwApiCache() {
        if ((BuildCompat.isQ()) && (BuildCompat.isEMUI())) {
            if (HwApiCacheManagerEx.mPkg != null) {
                HwApiCacheManagerEx.mPkg.set(HwApiCacheManagerEx.getDefault.call(), PCore.getPM());
            }
        }
    }

    // lds
    public boolean hostSdkBigApp(int sdkversion) {
        if (Build.VERSION.SDK_INT < sdkversion) {
            return false;
        }

        if (Features.mLog) {
            VLog.v(PClient.TAG, "hostSdkBigApp " + PCore.get().getTargetSdkVersion() + ", app " + this.getCurrentTargetSdkVersion(), new Object[0]);
        }

        return PCore.get().getTargetSdkVersion() < sdkversion || getCurrentTargetSdkVersion() >= sdkversion ? false : true;
    }
}
