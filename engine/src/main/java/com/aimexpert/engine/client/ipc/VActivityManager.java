package com.aimexpert.engine.client.ipc;

import android.app.Activity;
import android.app.IServiceConnection;
import android.app.Notification;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.ActivityInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Process;
import android.os.RemoteException;
import android.util.Log;

import com.aimexpert.engine.client.AClient;
import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.env.VirtualRuntime;
import com.aimexpert.engine.client.hook.secondary.ServiceConnectionDelegate;
import com.aimexpert.engine.client.stub.WindowPreviewActivity;
import com.aimexpert.engine.helper.compat.ActivityManagerCompat;
import com.aimexpert.engine.helper.utils.ComponentUtils;
import com.aimexpert.engine.helper.utils.IInterfaceUtils;
import com.aimexpert.engine.helper.utils.VLog;
import com.aimexpert.engine.os.VUserHandle;
import com.aimexpert.engine.remote.AppTaskInfo;
import com.aimexpert.engine.remote.BadgerInfo;
import com.aimexpert.engine.remote.ClientConfig;
import com.aimexpert.engine.remote.IntentSenderData;
import com.aimexpert.engine.remote.VParceledListSlice;
import com.aimexpert.engine.server.bit32.V32BitHelper;
import com.aimexpert.engine.server.interfaces.IActivityManager;

import java.util.List;

import mirror.android.app.ActivityThread;
import mirror.android.content.ContentProviderNative;

/**
 *
 */
public class VActivityManager {
    private static final String TAG = "VActivityManager";

    private static final VActivityManager sAM = new VActivityManager();
    private IActivityManager mService;

    public IActivityManager getService() {
        if (!IInterfaceUtils.isAlive(mService)) {
            synchronized (VActivityManager.class) {
                final Object remote = getRemoteInterface();
                mService = LocalProxyUtils.genProxy(IActivityManager.class, remote);
            }
        }
        return mService;
    }

    private Object getRemoteInterface() {
        return IActivityManager.Stub
                .asInterface(ServiceManagerNative.getService(ServiceManagerNative.ACTIVITY));
    }

    public static VActivityManager get() {
        return sAM;
    }

    public int startActivity(Intent intent, ActivityInfo info, IBinder resultTo, Bundle options, String resultWho, int requestCode, int userId) {
        if (info == null) {
            info = ACore.get().resolveActivityInfo(intent, userId);
            if (info == null) {
                return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
            }
        }
        try {
            return getService().startActivity(intent, info, resultTo, options, resultWho, requestCode, userId);
        } catch (Exception e) {
            try {
                ACore.get().waitForEngine();
                return getService().startActivity(intent, info, resultTo, options, resultWho, requestCode, userId);
            } catch (RemoteException e1) {
                return VirtualRuntime.crash(e1, 0);
            }
        }
    }

    public int startActivities(Intent[] intents, String[] resolvedTypes, IBinder token, Bundle options, int userId) {
        try {
            return getService().startActivities(intents, resolvedTypes, token, options, userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public int startActivity(Intent intent, int userId) {
        if (userId < 0) {
            return ActivityManagerCompat.START_NOT_CURRENT_USER_ACTIVITY;
        }
        ActivityInfo info = ACore.get().resolveActivityInfo(intent, userId);
        if (info == null) {
            return ActivityManagerCompat.START_INTENT_NOT_RESOLVED;
        }
        return startActivity(intent, info, null, null, null, 0, userId);
    }

    public void appDoneExecuting(String packageName) {
        try {
            getService().appDoneExecuting(packageName, VUserHandle.myUserId());
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public void onActivityCreate(IBinder record, IBinder token, int taskId) {
        try {
            getService().onActivityCreated(record, token, taskId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void onActivityResumed(IBinder token) {
        try {
            getService().onActivityResumed(VUserHandle.myUserId(), token);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean onActivityDestroy(IBinder token) {
        try {
            return getService().onActivityDestroyed(VUserHandle.myUserId(), token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public AppTaskInfo getTaskInfo(int taskId) {
        try {
            return getService().getTaskInfo(taskId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public ComponentName getCallingActivity(IBinder token) {
        try {
            return getService().getCallingActivity(VUserHandle.myUserId(), token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public String getCallingPackage(IBinder token) {
        try {
            return getService().getCallingPackage(VUserHandle.myUserId(), token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, "");
        }
    }

    public String getPackageForToken(IBinder token) {
        try {
            return getService().getPackageForToken(VUserHandle.myUserId(), token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, "");
        }
    }

    public ComponentName getActivityForToken(IBinder token) {
        try {
            return getService().getActivityClassForToken(VUserHandle.myUserId(), token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public void processRestarted(String packageName, String processName, int userId) {
        try {
            getService().processRestarted(packageName, processName, userId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public String getAppProcessName(int pid) {
        try {
            return getService().getAppProcessName(pid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, "");
        }
    }

    public String getInitialPackage(int pid) {
        try {
            return getService().getInitialPackage(pid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, "");
        }
    }

    public boolean isAppProcess(String processName) {
        try {
            return getService().isAppProcess(processName);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public void killAllApps() {
        try {
            getService().killAllApps();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void killApplicationProcess(String procName, int uid) {
        try {
            getService().killApplicationProcess(procName, uid);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void restartApp(String pkg, int userId) {
        try {
            Log.e("VActivityManager", "restartApp:" + pkg, new Exception());
            getService().restartApp(pkg, userId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void killAppByPkg(String pkg, int userId) {
        try {
            getService().killAppByPkg(pkg, userId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public List<String> getProcessPkgList(int pid) {
        try {
            return getService().getProcessPkgList(pid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public boolean isAppPid(int pid) {
        try {
            return getService().isAppPid(pid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public int getUidByPid(int pid) {
        try {
            return getService().getUidByPid(pid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public int getSystemPid() {
        try {
            return getService().getSystemPid();
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public int getSystemUid() {
        try {
            return getService().getSystemUid();
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public void sendCancelActivityResult(IBinder resultTo, String resultWho, int requestCode) {
        sendActivityResult(resultTo, resultWho, requestCode, null, 0);
    }

    public void sendActivityResult(IBinder resultTo, String resultWho, int requestCode, Intent data, int resultCode) {
        Activity activity = findActivityByToken(resultTo);
        if (activity != null) {
            Object mainThread = ACore.mainThread();
            ActivityThread.sendActivityResult.call(mainThread, resultTo, resultWho, requestCode, data, resultCode);
        }
    }

    public IInterface acquireProviderClient(int userId, ProviderInfo info) throws RemoteException {
        IBinder binder = getService().acquireProviderClient(userId, info);
        if (binder != null) {
            return ContentProviderNative.asInterface.call(binder);
        }
        return null;
    }

    public void addOrUpdateIntentSender(IntentSenderData sender) throws RemoteException {
        getService().addOrUpdateIntentSender(sender, VUserHandle.myUserId());
    }

    public void removeIntentSender(IBinder token) throws RemoteException {
        getService().removeIntentSender(token);
    }

    public IntentSenderData getIntentSender(IBinder token) {
        try {
            return getService().getIntentSender(token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public Activity findActivityByToken(IBinder token) {
        Object r = ActivityThread.mActivities.get(ACore.mainThread()).get(token);
        if (r != null) {
            return ActivityThread.ActivityClientRecord.activity.get(r);
        }
        return null;
    }


    public void finishActivity(IBinder token) {
        Activity activity = findActivityByToken(token);
        if (activity == null) {
            VLog.e("VActivityManager", "finishActivity fail : activity = null");
            return;
        }
        while (true) {
            // We shouldn't use Activity.getParent(),
            // because It may be overwritten.
            Activity parent = mirror.android.app.Activity.mParent.get(activity);
            if (parent == null) {
                break;
            }
            activity = parent;
        }
        // We shouldn't use Activity.isFinishing(),
        // because it may be overwritten.
        int resultCode = mirror.android.app.Activity.mResultCode.get(activity);
        Intent resultData = mirror.android.app.Activity.mResultData.get(activity);
        ActivityManagerCompat.finishActivity(token, resultCode, resultData);
        mirror.android.app.Activity.mFinished.set(activity, true);
    }

    public boolean isAppRunning(String packageName, int userId, boolean foreground) {
        try {
            return getService().isAppRunning(packageName, userId, foreground);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public int getUid() {
        return AClient.get().getVUid();
    }

    public ClientConfig initProcess(String packageName, String processName, int userId) {
        try {
            return getService().initProcess(packageName, processName, userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public void sendBroadcast(Intent intent, int userId) {
        Intent newIntent = ComponentUtils.redirectBroadcastIntent(intent, userId);
        if (newIntent != null) {
            ACore.get().getContext().sendBroadcast(newIntent);
        }
    }

    public void notifyBadgerChange(BadgerInfo info) {
        try {
            getService().notifyBadgerChange(info);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public int getCallingUid() {
        try {
            int id = getService().getCallingUidByPid(Process.myPid());
            if (id <= 0) {
                return AClient.get().getVUid();
            }
            return id;
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
        return AClient.get().getVUid();
    }

    public void setAppInactive(String packageName, boolean idle, int userId) {
        try {
            getService().setAppInactive(packageName, idle, userId);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public boolean isAppInactive(String packageName, int userId) {
        try {
            return getService().isAppInactive(packageName, userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public boolean launchApp(final int userId, String packageName) {
        return launchApp(userId, packageName, false);
    }

    public boolean launchApp(final int userId, String packageName, boolean preview) {
        if (ACore.get().isRun32BitProcess(packageName)) {
            if (!V32BitHelper.has64BitEngineStartPermission()) {
                return false;
            }
        }
        Context context = ACore.get().getContext();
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
            return false;
        }
        ActivityInfo info = ris.get(0).activityInfo;
        final Intent intent = new Intent(intentToResolve);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.setClassName(info.packageName, info.name);
        if (!preview || VActivityManager.get().isAppRunning(info.packageName, userId, true)) {
            VActivityManager.get().startActivity(intent, userId);
        } else {
            intent.putExtra("_VA_|no_animation", true);
            WindowPreviewActivity.previewActivity(userId, info);
            VirtualRuntime.getUIHandler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    VActivityManager.get().startActivity(intent, userId);
                }
            }, 400L);
        }
        return true;
    }

    public void onFinishActivity(IBinder token) {
        try {
            getService().onActivityFinish(VUserHandle.myUserId(), token);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public int checkPermission(String permission, int pid, int uid) {
        try {
            return getService().checkPermission(ACore.get().is64BitEngine(), permission, pid, uid);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public void handleDownloadCompleteIntent(Intent intent) {
        try {
            getService().handleDownloadCompleteIntent(intent);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean finishActivityAffinity(int userId, IBinder token) {
        try {
            return getService().finishActivityAffinity(userId, token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public ComponentName startService(Intent service, String resolvedType, int userId) {
        try {
            return getService().startService(service, resolvedType, userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public int stopService(IInterface caller, Intent service, String resolvedType) {
        try {
            return getService().stopService(caller != null ? caller.asBinder() : null, service, resolvedType, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public boolean stopServiceToken(ComponentName className, IBinder token, int startId) {
        try {
            return getService().stopServiceToken(className, token, startId, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public boolean isVAServiceToken(IBinder token) {
        try {
            return getService().isVAServiceToken(token);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public void setServiceForeground(ComponentName className, IBinder token, int id, Notification notification, boolean removeNotification) {
        try {
            getService().setServiceForeground(className, token, id, notification, removeNotification, VUserHandle.myUserId());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public boolean bindService(Context context, Intent service, ServiceConnection connection, int flags) {
        try {
            if (isGuardService(service.getComponent().getClassName())) {
                VLog.e(TAG, "not bindService:" + service.getComponent());
                return false;
            }
            IServiceConnection conn = ServiceConnectionDelegate.getDelegate(context, connection, flags);
            return getService().bindService(null, null, service, null, conn, flags, 0) > 0;
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public int getMainProcessPid(String packageName, int userId) {
        try {
            return getService().getMainProcessPid(packageName, userId);
        } catch (Throwable e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public Bundle invokeVApp(String packageName, int userId, Bundle param) {
        try {
            return getService().invokeVApp(packageName, userId, param);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public boolean unbindService(Context context, ServiceConnection connection) {
        try {
            IServiceConnection conn = ServiceConnectionDelegate.removeDelegate(context, connection);
            return getService().unbindService(conn, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public int bindService(IBinder caller, IBinder token, Intent service, String resolvedType, IServiceConnection connection, int flags, int userId) {
        try {
            if (isGuardService(service.getComponent().getClassName())) {
                VLog.e(TAG, "not bindService:" + service.getComponent());
                return 0;
            }
            return getService().bindService(caller, token, service, resolvedType, connection, flags, userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    private boolean isGuardService(String name) {
        return name.equals("com.google.android.gms.droidguard.DroidGuardService");
    }

    public boolean unbindService(IServiceConnection connection) {
        try {
            return getService().unbindService(connection, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
        }
    }

    public void unbindFinished(IBinder token, Intent service, boolean doRebind) {
        try {
            getService().unbindFinished(token, service, doRebind, VUserHandle.myUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void serviceDoneExecuting(IBinder token, int type, int startId, int res) {
        try {
            getService().serviceDoneExecuting(token, type, startId, res, VUserHandle.myUserId());
        } catch (Exception e) {
            //ignore
        }
    }

    public IBinder peekService(Intent service, String resolvedType) {
        try {
            return getService().peekService(service, resolvedType, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public void publishService(IBinder token, Intent intent, IBinder service) {
        try {
            getService().publishService(token, intent, service, VUserHandle.myUserId());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public VParceledListSlice getServices(int maxNum, int flags) {
        try {
            return getService().getServices(maxNum, flags, VUserHandle.myUserId());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }
}
