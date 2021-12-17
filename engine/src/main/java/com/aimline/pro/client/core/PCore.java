package com.aimline.pro.client.core;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.ActivityManager;
import android.app.DownloadManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.content.pm.VersionedPackage;
import android.content.res.AssetManager;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.os.ConditionVariable;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Looper;
import android.os.Process;
import android.os.RemoteException;
import android.os.ResultReceiver;
import com.aimline.pro.BuildConfig;
import com.aimline.pro.R;
import com.aimline.pro.SandXposed;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.env.Constants;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.fixer.ContextFixer;
import com.aimline.pro.client.hook.delegate.TaskDescriptionDelegate;
import com.aimline.pro.client.ipc.BaseVManager;
import com.aimline.pro.client.ipc.ServiceManagerNative;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.PermissionCompat;
import com.aimline.pro.helper.compat.ShortcutCompat;
import com.aimline.pro.helper.utils.BitmapUtils;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.BroadcastIntentData;
import com.aimline.pro.remote.InstallResult;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.server.bit32.VExtPackageAccessor;
import com.aimline.pro.server.interfaces.IAppManager;
import com.aimline.pro.server.interfaces.IAppRequestListener;
import com.aimline.pro.server.interfaces.IPackageObserver;
import com.aimline.pro.server.pm.PackageSetting;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import mirror.android.app.ActivityThread;

import static com.aimline.pro.client.ProNEngine.bypassHiddenAPIEnforcementPolicyIfNeeded;

/**
 *
 * @version 3.5
 */
public final class PCore extends BaseVManager<IAppManager> {

    public static final int GET_HIDDEN_APP = 0x00000001;
    private static final String TAG = PCore.class.getSimpleName();
    @SuppressLint("StaticFieldLeak")
    private static PCore gCore = new PCore();
    private final int myUid = Process.myUid();
    /**
     * Client Package Manager
     */
    private PackageManager unHookPackageManager;
    /**
     * Host package name
     */
    private String hostPkgName;
    /**
     * ActivityThread instance
     */
    private Object mainThread;
    private Context context;
    /**
     * Main ProcessName
     */
    private String mainProcessName;
    /**
     * Real Process Name
     */
    private String processName;
    private ProcessType processType;
    private boolean is32Bit;
    private IAppManager mService;
    private boolean isStartUp;
    private PackageInfo mHostPkgInfo;
    private ConditionVariable mInitLock;
    private AppCallback mAppCallback;
    private Bundle mInitBundle; // my
    private V32BitHelperCallback mV32BitHelperCallback; // my
    private VirtualEngineCallback mVirtualEngineCallback; // my
    private TaskDescriptionDelegate mTaskDescriptionDelegate;
    private SettingConfig mConfig;
    private AppRequestListener mAppRequestListener;
    private String mWhatsAppPath = "/sdcard/multispace/copyapk/"; // 4.0.2
    private HashSet<String> mHostDangerousPermission;

    private PCore() {
    }

    public static SettingConfig getConfig() {
        return get().mConfig;
    }

    public static PCore get() {
        return gCore;
    }

    public static PackageManager getPM() {
        return get().getPackageManager();
    }

    public static Object mainThread() {
        if (BuildConfig.DEBUG) {
            if (get().isMainProcess()) {
                throw new RuntimeException("get ActivityThread on Main Process.");
            }
        }
        return get().mainThread;
    }

    public final synchronized HashSet<String> getHostDangerousPermission() {
        if (mHostDangerousPermission == null) {
            mHostDangerousPermission = new HashSet<>();
            if (this.mHostPkgInfo.requestedPermissions != null
                    && this.mHostPkgInfo.requestedPermissions.length > 0) {
                for (String str : this.mHostPkgInfo.requestedPermissions) {
                    if (PermissionCompat.DANGEROUS_PERMISSION.contains(str)) {
                        mHostDangerousPermission.add(str);
                    }
                }
            }
        }
        return mHostDangerousPermission;
    }

    public ConditionVariable getInitLock() {
        return mInitLock;
    }

    public int myUid() {
        return myUid;
    }

    public int myUserId() {
        return VUserHandle.getUserId(myUid);
    }

    public AppCallback getAppCallback() {
        return mAppCallback == null ? AppCallback.EMPTY : mAppCallback;
    }

    public boolean isAppCallbackEmpty() { // my
        return mAppCallback == null;
    }

    public void setInitBundle(Bundle bundle) { // my
        mInitBundle = bundle;
    }

    public Bundle getInitBundle() { // my
        return mInitBundle;
    }

    public V32BitHelperCallback get32BitHelperCallback() { // my
        return mV32BitHelperCallback == null ? V32BitHelperCallback.EMPTY : mV32BitHelperCallback;
    }

    public boolean isVirtualEngineCallbackEmpty() { // my
        return mVirtualEngineCallback == null;
    }

    public VirtualEngineCallback getVirtualEngineCallback() { // my
        return mVirtualEngineCallback == null ? VirtualEngineCallback.EMPTY : mVirtualEngineCallback;
    }

    /**
     * @see #setAppCallback
     * @deprecated
     */
    public void setComponentDelegate(AppCallback delegate) {
        setAppCallback(delegate);
    }

    public void setAppCallback(AppCallback delegate) {
        this.mAppCallback = delegate;
    }

    public void setV32BitHelperCallback(V32BitHelperCallback callback) { // my
        this.mV32BitHelperCallback = callback;
    }

    public void setVirtualEngineCallback(VirtualEngineCallback callback) { // my
        this.mVirtualEngineCallback = callback;
    }
    public void setCrashHandler(CrashHandler handler) {
        PClient.get().setCrashHandler(handler);
    }

    public TaskDescriptionDelegate getTaskDescriptionDelegate() {
        return mTaskDescriptionDelegate;
    }

    public void setTaskDescriptionDelegate(TaskDescriptionDelegate mTaskDescriptionDelegate) {
        this.mTaskDescriptionDelegate = mTaskDescriptionDelegate;
    }

    public int[] getGids() {
        return mHostPkgInfo.gids;
    }

    public ApplicationInfo getHostApplicationInfo() {
        return mHostPkgInfo.applicationInfo;
    }

    public Context getContext() {
        return context;
    }

    public PackageManager getPackageManager() {
        return context.getPackageManager();
    }

    public boolean isSystemApp() {
        ApplicationInfo applicationInfo = getContext().getApplicationInfo();
        return (applicationInfo.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
    }

    public String getHostPkg() {
        return hostPkgName;
    }

    public int getTargetSdkVersion() { // lds
        return context == null || context.getApplicationInfo() == null ? -1 : context.getApplicationInfo().targetSdkVersion;
    }

    public PackageManager getUnHookPackageManager() {
        return unHookPackageManager;
    }

    public boolean checkSelfPermission(String permission, boolean is32Bit) {
        if (is32Bit) {
            return PackageManager.PERMISSION_GRANTED == unHookPackageManager.checkPermission(permission, StubManifest.PACKAGE_NAME_32BIT);
        } else {
            return PackageManager.PERMISSION_GRANTED == unHookPackageManager.checkPermission(permission, StubManifest.PACKAGE_NAME);
        }
    }

    public void waitStartup() {
        if (mInitLock != null) {
            mInitLock.block();
        }
    }

    public int getUidForSharedUser(String sharedUserName) {
        try {
            return getService().getUidForSharedUser(sharedUserName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    private final BroadcastReceiver mDownloadCompleteReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            VLog.w("DownloadManager", "receive download completed brodcast: " + intent);
            intent.setExtrasClassLoader(BroadcastIntentData.class.getClassLoader());
            if (DownloadManager.ACTION_DOWNLOAD_COMPLETE.equals(intent.getAction())) {
                VActivityManager.get().handleDownloadCompleteIntent(intent);
            }
        }
    };

    public void startup(Context context, SettingConfig config) throws Throwable {
        if (!isStartUp) {
            if (Looper.myLooper() != Looper.getMainLooper()) {
                throw new IllegalStateException("VirtualCore.startup() must called in main thread.");
            }
            mInitLock = new ConditionVariable();
            mConfig = config;
            String packageName = config.getHostPackageName();
            String packageName32 = config.get32bitEnginePackageName(); // lds
            Constants.ACTION_SHORTCUT = packageName + Constants.ACTION_SHORTCUT;
            Constants.ACTION_BADGER_CHANGE = packageName + Constants.ACTION_BADGER_CHANGE;

            StubManifest.PACKAGE_NAME = packageName;
            StubManifest.STUB_CP_AUTHORITY = packageName + ".virtual_stub_";
            StubManifest.PROXY_CP_AUTHORITY = packageName + ".provider_proxy"; // todo ludashi没有

            if (packageName32 == null) {
                packageName32 = "NO_32BIT";
            }
            StubManifest.PACKAGE_NAME_32BIT = packageName32;
            StubManifest.STUB_CP_AUTHORITY_32BIT = packageName32 + ".virtual_stub_32bit_";
            StubManifest.PROXY_CP_AUTHORITY_32BIT = packageName32 + ".provider_proxy_32bit"; // todo ludashi没有

            this.context = context;
            unHookPackageManager = context.getPackageManager();
            mHostPkgInfo = unHookPackageManager.getPackageInfo(packageName, PackageManager.GET_GIDS);
            detectProcessType();
            if (isServerProcess() || isVAppProcess()) {
                bypassHiddenAPIEnforcementPolicyIfNeeded();
                mainThread = ActivityThread.currentActivityThread.call();
            }
            if (is32BitEngine()) {
                VLog.e(TAG, "===========  32Bit Plugin(%s) ===========", processType.name());
                if (isVAppProcess()) {
                    getService().asBinder().linkToDeath(new IBinder.DeathRecipient() {
                        @Override
                        public void binderDied() {
                            VLog.e(TAG, "32Bit Engine was dead, kill app process.");
                            Process.killProcess(Process.myPid());
                        }
                    }, 0);
                }
            }
            if (isServerProcess() || is32bitHelperProcess()) {
                VLog.w("DownloadManager", "Listening DownloadManager action  in process: " + processType);
                IntentFilter filter = new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE);
                try {
                    context.registerReceiver(mDownloadCompleteReceiver, filter);
                } catch (Throwable e) {
                    e.printStackTrace();
                }
            }
            InvocationStubManager invocationStubManager = InvocationStubManager.getInstance();
            invocationStubManager.init();
            invocationStubManager.injectAll();
            ContextFixer.fixContext(context);
            isStartUp = true;
            mInitLock.open();
        }
    }

    public void waitForEngine() {
        ServiceManagerNative.ensureServerStarted();
    }

    public boolean isEngineLaunched() {
        if (is32BitEngine()) { // lds
            return true;
        }
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        String engineProcessName = getEngineProcessName();
        for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
            if (info.processName.endsWith(engineProcessName)) {
                return true;
            }
        }
        return false;
    }

    public boolean isIORelocateWork() {
        try {
            return getService().isIORelocateWork();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return true;
    }

    public List<ActivityManager.RunningAppProcessInfo> getRunningAppProcessesEx() {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningAppProcessInfo> list = new ArrayList<>(am.getRunningAppProcesses());
        List<ActivityManager.RunningAppProcessInfo> list32 = VExtPackageAccessor.getRunningAppProcess32();
        if (list32 != null) {
            list.addAll(list32);
        }
        return list;
    }

    public List<ActivityManager.RunningTaskInfo> getRunningTasksEx(int maxNum) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RunningTaskInfo> list = new ArrayList<>(am.getRunningTasks(maxNum));
        List<ActivityManager.RunningTaskInfo> list32 = VExtPackageAccessor.getRunningTasks32(maxNum);
        if (list32 != null) {
            list.addAll(list32);
        }
        return list;
    }


    public List<ActivityManager.RecentTaskInfo> getRecentTasksEx(int maxNum, int flags) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        List<ActivityManager.RecentTaskInfo> list = new ArrayList<>(am.getRecentTasks(maxNum, flags));
        List<ActivityManager.RecentTaskInfo> list32 = VExtPackageAccessor.getRecentTasks32(maxNum, flags);
        if (list32 != null) {
            list.addAll(list32);
        }
        return list;
    }

    public void requestCopyPackage32(String packageName) {
        try {
            getService().requestCopyPackage32(packageName);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public String getEngineProcessName() {
        return context.getString(R.string.engine_process_name);
    }

    public void initialize(VirtualInitializer initializer) {
        if (initializer == null) {
            throw new IllegalStateException("Initializer = NULL");
        }
        switch (processType) {
            case Main:
                initializer.onMainProcess();
                break;
            case VAppClient:
                if ((BuildCompat.isQ()) && !BuildCompat.isS() && !is32BitEngine()) { // 4.1.2
                    SandXposed.init();
                }
                initializer.onVirtualProcess();
                break;
            case Server:
                initializer.onServerProcess();
                break;
            case CHILD:
                initializer.onChildProcess();
                break;
        }
    }

    private static String getProcessName(Context context) {
        int pid = Process.myPid();
        String processName = null;
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningAppProcessInfo info : am.getRunningAppProcesses()) {
            if (info.pid == pid) {
                processName = info.processName;
                break;
            }
        }
        if (processName == null) {
            throw new RuntimeException("processName = null");
        }
        return processName;
    }

    private void detectProcessType() {
        // Host package name
        hostPkgName = context.getApplicationInfo().packageName;
        // Main process name
        mainProcessName = context.getApplicationInfo().processName;
        // Current process name
        processName = getProcessName(context);
        is32Bit = StubManifest.is32bitPackageName(hostPkgName);
        if (processName.equals(mainProcessName)) {
            processType = ProcessType.Main;
        } else if (processName.endsWith(Constants.SERVER_PROCESS_NAME)) {
            processType = ProcessType.Server;
        } else if (processName.endsWith(Constants.HELPER_PROCESS_NAME)) {
            processType = ProcessType.Helper;
        } else if (VActivityManager.get().isAppProcess(processName)) {
            processType = ProcessType.VAppClient;
        } else {
            processType = ProcessType.CHILD;
        }
    }

    public boolean is32BitEngine() {
        return is32Bit;
    }


    /**
     * @return If the current process is used to VA.
     */
    public boolean isVAppProcess() {
        return ProcessType.VAppClient == processType;
    }

    public boolean is32bitHelperProcess() {
        return ProcessType.Helper == processType;
    }

    /**
     * @return If the current process is the main.
     */
    public boolean isMainProcess() {
        return ProcessType.Main == processType;
    }

    /**
     * @return If the current process is the child.
     */
    public boolean isChildProcess() {
        return ProcessType.CHILD == processType;
    }

    /**
     * @return If the current process is the server.
     */
    public boolean isServerProcess() {
        return ProcessType.Server == processType;
    }

    /**
     * @return the <em>actual</em> process name
     */
    public String getProcessName() {
        return processName;
    }

    /**
     * @return the <em>Main</em> process name
     */
    public String getMainProcessName() {
        return mainProcessName;
    }

    /**
     * Optimize the Dalvik-Cache for the specified package.
     *
     * @param pkg package name
     * @throws IOException
     */
    @Deprecated
    public void preOpt(String pkg) throws IOException {

    }

    /**
     * Check if the specified app running in foreground / background?
     *
     * @param packageName package name
     * @param userId      user id
     * @return if the specified app running in foreground / background.
     */
    public boolean isAppRunning(String packageName, int userId, boolean foreground) {
        return VActivityManager.get().isAppRunning(packageName, userId, foreground);
    }

    public InstallResult installPackageSync(int userId, String path, int options, String packageName) { // 4.1.2
        final ConditionVariable lock = new ConditionVariable();
        final InstallResult[] out = new InstallResult[1];
        installPackage(userId, path, options, packageName, new InstallCallback() {
            @Override
            public void onFinish(InstallResult result) {
                out[0] = result;
                lock.open();
            }
        });
        lock.block();
        return out[0];
    }

    public InstallResult installPackageSync(String apkPath, int options) {
        final ConditionVariable lock = new ConditionVariable();
        final InstallResult[] out = new InstallResult[1];
        installPackage(apkPath, options, new InstallCallback() {
            @Override
            public void onFinish(InstallResult result) {
                out[0] = result;
                lock.open();
            }
        });
        lock.block();
        return out[0];
    }

    @Deprecated
    public InstallResult installPackage(String apkPath, int options) {
        return installPackageSync(apkPath, options);
    }

    public interface InstallCallback {
        void onFinish(InstallResult result);
    }

    public void installPackage(String path, int options, InstallCallback callback) { // 4.1.2
        installPackage(-1, path, options, null, callback);
    }

    public void installPackage(int userId, String path, int options, String packageName, final InstallCallback callback) { // 4.1.2
        ResultReceiver receiver = new ResultReceiver(null) {
            @Override
            protected void onReceiveResult(int resultCode, Bundle resultData) {
                resultData.setClassLoader(InstallResult.class.getClassLoader());
                if (callback != null) {
                    InstallResult res = resultData.getParcelable("result");
                    callback.onFinish(res);
                }
            }
        };
        try {
            getService().installPackage(userId, path, options, packageName, receiver);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public InstallResult installPackageFromAsset(String asset, int options) {
        InputStream inputStream = null;
        try {
            inputStream = getContext().getAssets().open(asset);
            return installPackageFromStream(inputStream, options);
        } catch (Throwable e) {
            InstallResult res = new InstallResult();
            res.error = e.getMessage();
            return res;
        } finally {
            FileUtils.closeQuietly(inputStream);
        }
    }

    public InstallResult installPackageFromStream(InputStream inputStream, int options) {
        try {
            File dir = getContext().getCacheDir();
            if (!dir.exists()) {
                dir.mkdirs();
            }
            File apkFile = new File(dir, "tmp_" + System.currentTimeMillis() + ".apk");
            FileUtils.writeToFile(inputStream, apkFile);
            InstallResult res = installPackageSync(apkFile.getAbsolutePath(), options);
            apkFile.delete();
            return res;
        } catch (Throwable e) {
            InstallResult res = new InstallResult();
            res.error = e.getMessage();
            return res;
        }
    }

    public void addVisibleOutsidePackage(String pkg) {
        try {
            getService().addVisibleOutsidePackage(pkg);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public void removeVisibleOutsidePackage(String pkg) {
        try {
            getService().removeVisibleOutsidePackage(pkg);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public boolean isOutsidePackageVisible(String pkg) {
        try {
            return getService().isOutsidePackageVisible(pkg);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public boolean isAppInstalled(String pkg) {
        try {
            return getService().isAppInstalled(pkg);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public boolean isPackageLaunchable(String packageName) {
        InstalledAppInfo info = getInstalledAppInfo(packageName, 0);
        return info != null
                && getLaunchIntent(packageName, info.getInstalledUsers()[0]) != null;
    }

    public Intent getLaunchIntent(String packageName, int userId) {
        VPackageManager pm = VPackageManager.get();
        Intent intentToResolve = new Intent(Intent.ACTION_MAIN);
        intentToResolve.addCategory(Intent.CATEGORY_INFO);
        intentToResolve.setPackage(packageName);
        List<ResolveInfo> ris = pm.queryIntentActivities(intentToResolve, intentToResolve.resolveType(context), 0, userId);

        // Otherwise, try to find a main launcher activity.
        if (ris == null || ris.size() <= 0) {
            // reuse the intent instance
            intentToResolve.removeCategory(Intent.CATEGORY_INFO);
            intentToResolve.addCategory(Intent.CATEGORY_LAUNCHER);
            intentToResolve.setPackage(packageName);
            ris = pm.queryIntentActivities(intentToResolve, intentToResolve.resolveType(context), 0, userId);
        }
        if (ris == null || ris.size() <= 0) {
            return null;
        }
        Intent intent = new Intent(intentToResolve);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setClassName(ris.get(0).activityInfo.packageName,
                ris.get(0).activityInfo.name);
        return intent;
    }


    public boolean createShortcut(int userId, String packageName, OnEmitShortcutListener listener) {
        return createShortcut(userId, packageName, null, listener);
    }

    public boolean createShortcut(int userId, String packageName, Intent splash, OnEmitShortcutListener listener) {
        InstalledAppInfo setting = getInstalledAppInfo(packageName, 0);
        if (setting == null) {
            return false;
        }
        ApplicationInfo appInfo = setting.getApplicationInfo(userId);
        PackageManager pm = context.getPackageManager();
        String name;
        Bitmap icon;
        try {
            CharSequence sequence = appInfo.loadLabel(pm);
            name = sequence.toString();
            icon = BitmapUtils.drawableToBitmap(appInfo.loadIcon(pm));
        } catch (Throwable e) {
            return false;
        }
        if (listener != null) {
            String newName = listener.getName(name);
            if (newName != null) {
                name = newName;
            }
            Bitmap newIcon = listener.getIcon(icon);
            if (newIcon != null) {
                icon = newIcon;
            }
        }
        Intent targetIntent = getLaunchIntent(packageName, userId);
        if (targetIntent == null) {
            return false;
        }
        Intent shortcutIntent = wrapperShortcutIntent(targetIntent, splash, packageName, userId);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ShortcutInfo likeShortcut;
            likeShortcut = new ShortcutInfo.Builder(getContext(), packageName + "@" + userId)
                    .setLongLabel(name)
                    .setShortLabel(name)
                    .setIcon(Icon.createWithBitmap(icon))
                    .setIntent(shortcutIntent)
                    .build();
            ShortcutManager shortcutManager = getContext().getSystemService(ShortcutManager.class);
            if (shortcutManager != null) {
                try {
                    shortcutManager.requestPinShortcut(likeShortcut,
                            PendingIntent.getActivity(getContext(), packageName.hashCode() + userId, shortcutIntent,
                                    PendingIntent.FLAG_UPDATE_CURRENT).getIntentSender());
                } catch (Throwable e) {
                    return false;
                }
            }
        } else {
            Intent addIntent = new Intent();
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_INTENT, shortcutIntent);
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_NAME, name);
            addIntent.putExtra(Intent.EXTRA_SHORTCUT_ICON, BitmapUtils.warrperIcon(icon, 256, 256));
            addIntent.setAction("com.android.launcher.action.INSTALL_SHORTCUT");
            try {
                context.sendBroadcast(addIntent);
            } catch (Throwable e) {
                return false;
            }
        }
        return true;
    }

    public boolean updateShortcut(int userId, String packageName, Intent splash, OnEmitShortcutListener listener) {
        InstalledAppInfo setting = getInstalledAppInfo(packageName, 0);
        if (setting == null) {
            return false;
        }
        ApplicationInfo appInfo = setting.getApplicationInfo(userId);
        PackageManager pm = context.getPackageManager();
        String name;
        Bitmap icon;
        try {
            CharSequence sequence = appInfo.loadLabel(pm);
            name = sequence.toString();
            icon = BitmapUtils.drawableToBitmap(appInfo.loadIcon(pm));
        } catch (Throwable e) {
            return false;
        }
        if (listener != null) {
            String newName = listener.getName(name);
            if (newName != null) {
                name = newName;
            }
            Bitmap newIcon = listener.getIcon(icon);
            if (newIcon != null) {
                icon = newIcon;
            }
        }
        Intent targetIntent = getLaunchIntent(packageName, userId);
        if (targetIntent == null) {
            return false;
        }
        Intent shortcutIntent = wrapperShortcutIntent(targetIntent, splash, packageName, userId);
        String strTag = ShortcutCompat.getTag(packageName, userId);
        return ShortcutCompat.updateShortcut(this.getContext(), shortcutIntent, strTag, name, icon, true);
    }

    public boolean removeShortcut(int userId, String packageName, Intent splash, OnEmitShortcutListener listener) {
        InstalledAppInfo setting = getInstalledAppInfo(packageName, 0);
        if (setting == null) {
            return false;
        }
        ApplicationInfo appInfo = setting.getApplicationInfo(userId);
        PackageManager pm = context.getPackageManager();
        String name;
        try {
            CharSequence sequence = appInfo.loadLabel(pm);
            name = sequence.toString();
        } catch (Throwable e) {
            return false;
        }
        if (listener != null) {
            String newName = listener.getName(name);
            if (newName != null) {
                name = newName;
            }
        }
        Intent targetIntent = getLaunchIntent(packageName, userId);
        if (targetIntent == null) {
            return false;
        }
        Intent shortcutIntent = wrapperShortcutIntent(targetIntent, splash, packageName, userId);

        // 4.0.2
        String strTag = ShortcutCompat.getTag(packageName, userId);
        return ShortcutCompat.removeShortcut(this.getContext(), shortcutIntent, strTag, name);
    }

    /**
     * @param intent target activity
     * @param splash loading activity
     * @param userId userId
     */
    public Intent wrapperShortcutIntent(Intent intent, Intent splash, String packageName, int userId) {
        Intent shortcutIntent = new Intent();
        shortcutIntent.addCategory(Intent.CATEGORY_DEFAULT);
        shortcutIntent.setAction(Constants.ACTION_SHORTCUT);
        shortcutIntent.setPackage(getHostPkg());
        if (splash != null) {
            shortcutIntent.putExtra("_VA_|_splash_", splash.toUri(0));
        }
        shortcutIntent.putExtra("_VA_|_pkg_", packageName);
        shortcutIntent.putExtra("_VA_|_uri_", intent.toUri(0));
        shortcutIntent.putExtra("_VA_|_user_id_", userId);
        return shortcutIntent;
    }


    public InstalledAppInfo getInstalledAppInfo(String pkg, int flags) {
        try {
            return getService().getInstalledAppInfo(pkg, flags);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public int getInstalledAppCount() {
        try {
            return getService().getInstalledAppCount();
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public boolean isStartup() {
        return isStartUp;
    }

    public boolean uninstallPackageAsUser(String pkgName, int userId) {
        try {
            return getService().uninstallPackageAsUser(pkgName, userId);
        } catch (RemoteException e) {
            // Ignore
        }
        return false;
    }

    public boolean uninstallPackage(String pkgName) {
        try {
            return getService().uninstallPackage(pkgName, this.myUserId());
        } catch (RemoteException e) {
            // Ignore
        }
        return false;
    }

    public Resources getResources(String pkg) throws Resources.NotFoundException {
        InstalledAppInfo installedAppInfo = getInstalledAppInfo(pkg, 0);
        if (installedAppInfo != null) {
            AssetManager assets = mirror.android.content.res.AssetManager.ctor.newInstance();
            mirror.android.content.res.AssetManager.addAssetPath.call(assets, installedAppInfo.getApkPath());
            Resources hostRes = context.getResources();
            return new Resources(assets, hostRes.getDisplayMetrics(), hostRes.getConfiguration());
        }
        throw new Resources.NotFoundException(pkg);
    }

    public synchronized ActivityInfo resolveActivityInfo(Intent intent, int userId) {
        if (SpecialComponentList.shouldBlockIntent(intent)) {
            return null;
        }
        ActivityInfo activityInfo = null;
        try {
            if (intent.getComponent() == null) {
                ResolveInfo resolveInfo = VPackageManager.get().resolveIntent(intent, intent.getType(), 0, userId);
                if (resolveInfo != null && resolveInfo.activityInfo != null) {
                    activityInfo = resolveInfo.activityInfo;
                    intent.setClassName(activityInfo.packageName, activityInfo.name);
                }
            } else {
                activityInfo = resolveActivityInfo(intent.getComponent(), userId);
            }
        } catch (Exception e) {
            VLog.e(TAG, e.toString());
        }
        return activityInfo;
    }

    public ActivityInfo resolveActivityInfo(ComponentName componentName, int userId) {
        return VPackageManager.get().getActivityInfo(componentName, 0, userId);
    }

    public ServiceInfo resolveServiceInfo(Intent intent, int userId) {
        if (SpecialComponentList.shouldBlockIntent(intent)) {
            return null;
        }
        ServiceInfo serviceInfo = null;
        ResolveInfo resolveInfo = VPackageManager.get().resolveService(intent, intent.getType(), 0, userId);
        if (resolveInfo != null) {
            serviceInfo = resolveInfo.serviceInfo;
        }
        return serviceInfo;
    }

    public void killApp(String pkg, int userId) {
        VActivityManager.get().killAppByPkg(pkg, userId);
    }

    public void killAllApps() {
        VActivityManager.get().killAllApps();
    }

    public List<InstalledAppInfo> getInstalledApps(int flags) {
        try {
            return getService().getInstalledApps(flags);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public List<InstalledAppInfo> getInstalledAppsAsUser(int userId, int flags) {
        try {
            return getService().getInstalledAppsAsUser(userId, flags);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void scanApps() {
        try {
            getService().scanApps();
        } catch (RemoteException e) {
            // Ignore
        }
    }

    public IAppRequestListener getAppRequestListener() {
        try {
            return getService().getAppRequestListener();
        } catch (RemoteException e) {
            return (IAppRequestListener)VirtualRuntime.crash(e);
        }
    }

    public void setAppRequestListener(final AppRequestListener listener) {
        IAppRequestListener appRequestListener = new AppRequestListenerImpl(listener);
        try {
            getService().setAppRequestListener(appRequestListener);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean isPackageLaunched(int userId, String packageName) {
        try {
            return getService().isPackageLaunched(userId, packageName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void setPackageHidden(int userId, String packageName, boolean hidden) {
        try {
            getService().setPackageHidden(userId, packageName, hidden);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean installPackageAsUser(int userId, String packageName) {
        try {
            return getService().installPackageAsUser(userId, packageName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public boolean isAppInstalledAsUser(int userId, String packageName) {
        try {
            return getService().isAppInstalledAsUser(userId, packageName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public int[] getPackageInstalledUsers(String packageName) {
        try {
            return getService().getPackageInstalledUsers(packageName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public abstract static class PackageObserver extends IPackageObserver.Stub {
    }

    public void registerObserver(IPackageObserver observer) {
        try {
            getService().registerObserver(observer);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public void unregisterObserver(IPackageObserver observer) {
        try {
            getService().unregisterObserver(observer);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public boolean isOutsideInstalled(String packageName) {
        if (packageName == null) {
            return false;
        }
        try {
            return unHookPackageManager.getApplicationInfo(packageName, 0) != null;
        } catch (PackageManager.NameNotFoundException e) {
            // Ignore
        }
        return false;
    }

    public boolean is32BitEngineInstalled() {
        return isOutsideInstalled(StubManifest.PACKAGE_NAME_32BIT);
    }

    public boolean isRun32BitPlugin(String packageName) {
        try {
            return getService().isRun32BitPlugin(packageName);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public boolean cleanPackageData(String pkg, int userId) {
        try {
            return getService().cleanPackageData(pkg, userId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    /**
     * Process type
     */
    private enum ProcessType {
        /**
         * Server process
         */
        Server,
        /**
         * Virtual app process
         */
        VAppClient,
        /**
         * Main process
         */
        Main,
        /**
         * Helper process
         */
        Helper,
        /**
         * Child process
         */
        CHILD
    }

    public interface AppRequestListener {
        void onRequestInstall(String path);

        void onRequestUninstall(String pkg);
    }

    public interface OnEmitShortcutListener {
        Bitmap getIcon(Bitmap originIcon);

        String getName(String originName);
    }

    public static abstract class VirtualInitializer {
        public void onMainProcess() {
        }

        public void onVirtualProcess() {
        }

        public void onServerProcess() {
        }

        public void onChildProcess() {
        }
    }

    @Override
    public String getBinderName() { //
        return ServiceManagerNative.APP;
    }

    // 等同于 getStubInterface
    @Override
    public IInterface getStubInterface() {
        return IAppManager.Stub
                .asInterface(asBinder());
    }

    // lds
    public class AppRequestListenerImpl extends IAppRequestListener.Stub {

        AppRequestListener mListener;

        public AppRequestListenerImpl(AppRequestListener listener) {
            mListener = listener;
        }

        @Override
        public void onRequestInstall(final String path) {
            VirtualRuntime.getUIHandler().post(new Runnable() {
                @Override
                public void run() {
                    mListener.onRequestInstall(path);
                }
            });
        }

        @Override
        public void onRequestUninstall(final String pkg) {
            VirtualRuntime.getUIHandler().post(new Runnable() {
                @Override
                public void run() {
                    mListener.onRequestUninstall(pkg);
                }
            });
        }
    }

    // lds
    public void sendBroadcast(String action, String extraName, String extraValue) {
        try {
            getService().sendBroadcast(action, extraName, extraValue, is32Bit);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    // lds
    public String getHostPackageName(String packageName) {
        return isRun32BitPlugin(packageName) ? StubManifest.PACKAGE_NAME_32BIT : StubManifest.PACKAGE_NAME;
    }

    // lds
    public ApplicationInfo getOutsideApplicationInfo(String packageName, int flag) {
        try {
            return unHookPackageManager.getApplicationInfo(packageName, flag);
        }
        catch(PackageManager.NameNotFoundException unused_ex) {
            return null;
        }
    }

    // lds
    public PackageSetting getPkgSetting(String packageName) {
        try {
            return getService().getPkgSetting(packageName);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
            return null;
        }
    }

    // lds
    @TargetApi(26)
    public PackageInfo getOutsidePackageInfo(String packageName, int flag) {
        if (packageName == null) {
            return null;
        }

        try {
            if (Build.VERSION.SDK_INT <= 29 && this.unHookPackageManager != null) {
                return unHookPackageManager.getPackageInfo(packageName, flag);
            }

            PackageInfo info = unHookPackageManager.getPackageInfo(new VersionedPackage(packageName, -1), flag);
            VLog.e(TAG, "R getPackageInfo info " + info);
            return info;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        return null;
    }

    // lds
    public void clearAppRequestListener() {
        try {
            getService().clearAppRequestListener();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    // lds
    public ApplicationInfo getApplicationInfo() {
        if (mHostPkgInfo != null) { // 4.0.2
            ApplicationInfo info = mHostPkgInfo.applicationInfo;
            if (info != null) {
                return info;
            }
        }

        return context == null ? null :context.getApplicationInfo();
    }

    // lds
    public String getHostNativeLibraryDir() {
        ApplicationInfo applicationInfo;
        String nativeLibraryDir = (mHostPkgInfo == null || (applicationInfo = mHostPkgInfo.applicationInfo) == null) ? null : applicationInfo.nativeLibraryDir;
        if (nativeLibraryDir != null) {
            return nativeLibraryDir;
        }
        try {
            ApplicationInfo info = getUnHookPackageManager().getApplicationInfo(getConfig().getHostPackageName(), 0);
            if (info != null) {
                return info.nativeLibraryDir;
            }
        } catch (PackageManager.NameNotFoundException unused) {
            VLog.e(TAG, "getHostNativeLibraryDir error");
        }
        return null;
    }

    // lds
    public boolean isVPkgEnable(String packageName) {
        try {
            return getService().isVPkgEnable(packageName);
        } catch (RemoteException e) {
            return (Boolean) VirtualRuntime.crash(e);
        }
    }

    // lds
    public void setWhatsAppPath(String path) {
        mWhatsAppPath = path;
    }

    // lds
    public String getWhatsAppPath() {
        return mWhatsAppPath;
    }

    public boolean setGoogleToolsState(int iGmsState) { // 4.0.2
        try {
            return ((IAppManager) ((BaseVManager) this).getService()).setGoogleToolsState(iGmsState);
        } catch (RemoteException v2) {
            VirtualRuntime.crash(v2);
            return false;
        }
    }

    public int getGoogleToolsState() { // 4.0.2
        try {
            return ((IAppManager) ((BaseVManager) this).getService()).getGoogleToolsState();
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
            return 0;
        }
    }

    public boolean setInstallGoogleToolsMode(int iGmsState) { // 4.1.2
        try {
            return ((IAppManager) ((BaseVManager) this).getService()).setInstallGoogleToolsMode(iGmsState);
        } catch (RemoteException v2) {
            VirtualRuntime.crash(v2);
            return false;
        }
    }

    public int getInstallGoogleToolsMod() { // 4.1.2
        try {
            return ((IAppManager) ((BaseVManager) this).getService()).getInstallGoogleToolsMod();
        } catch (RemoteException v2) {
            VirtualRuntime.crash(v2);
            return 0;
        }
    }

    public boolean hasObbFile(String packageName, int userId) { // 4.1.2
        try {
            return ((IAppManager) ((BaseVManager) this).getService()).hasObbFile(packageName, userId);
        } catch (RemoteException v2) {
            VirtualRuntime.crash(v2);
            return false;
        }
    }
}
