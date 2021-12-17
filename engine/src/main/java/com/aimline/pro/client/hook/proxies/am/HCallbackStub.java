package com.aimline.pro.client.hook.proxies.am;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Message;
import android.os.RemoteException;
import android.text.TextUtils;

import com.aimline.pro.client.RuntimeEnv;
import com.aimline.pro.client.RuntimeEnv.RecordItem;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.InvocationStubManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.delegate.AppInstrumentation;
import com.aimline.pro.client.interfaces.IInjector;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.AvoidRecursive;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.remote.StubActivityRecord;

import java.util.List;

import mirror.android.app.ActivityClient;
import mirror.android.app.ActivityManagerNative;
import mirror.android.app.ActivityThread;
import mirror.android.app.ActivityThreadQ;
import mirror.android.app.ActivityThreadSnow;
import mirror.android.app.ClientTransactionHandler;
import mirror.android.app.IActivityManager;
import mirror.android.app.servertransaction.ClientTransaction;
import mirror.android.app.servertransaction.DestroyActivityItem;
import mirror.android.app.servertransaction.LaunchActivityItem;
import mirror.android.app.servertransaction.TopResumedActivityChangeItem;

/**
 *
 * @see Handler.Callback
 */
public class HCallbackStub implements Handler.Callback, IInjector {


    private static final int LAUNCH_ACTIVITY;
    private static final int EXECUTE_TRANSACTION;
    private static final int SCHEDULE_CRASH = ActivityThread.H.SCHEDULE_CRASH.get();

    static {
        LAUNCH_ACTIVITY = BuildCompat.isPie() ? -1 : ActivityThread.H.LAUNCH_ACTIVITY.get();
        EXECUTE_TRANSACTION = BuildCompat.isPie() ? ActivityThread.H.EXECUTE_TRANSACTION.get() : -1;
    }

    private static final String TAG = HCallbackStub.class.getSimpleName();
    private static final HCallbackStub sCallback = new HCallbackStub();

    private final AvoidRecursive mAvoidRecurisve = new AvoidRecursive();


    private Handler.Callback otherCallback;

    private HCallbackStub() {
    }

    public static HCallbackStub getDefault() {
        return sCallback;
    }

    private static Handler getH() {
        return ActivityThread.mH.get(PCore.mainThread());
    }

    private static Handler.Callback getHCallback() {
        try {
            Handler handler = getH();
            return mirror.android.os.Handler.mCallback.get(handler);
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    @Override
    public boolean handleMessage(Message msg) { // 4.1.2
        if (mAvoidRecurisve.beginCall()) {
            try {
                if (false) { // 打印消息
                    VLog.i("HCallback", "handleMessage(%d,%s)", msg.what, msgCodeConvert(msg.what));
                }
                if (100 == msg.what) { // LAUNCH_ACTIVITY
                    if (!handleLaunchActivity(msg, msg.obj)) {
                        return true;
                    }
                } else if (BuildCompat.isPie() && 159 == msg.what) { // EXECUTE_TRANSACTION
                    if (!handleExecuteTransaction(msg)) {
                        return true;
                    }
                } else if (134 == msg.what) { // SCHEDULE_CRASH
                    String crashReason = (String) msg.obj;
                    new RemoteException(crashReason).printStackTrace();
                    return true;
                } else if (109 == msg.what) { // DESTROY_ACTIVITY
                    handleDestroyActivity(msg);
                }
                if (otherCallback != null) {
                    return otherCallback.handleMessage(msg);
                }
            } finally {
                mAvoidRecurisve.finishCall();
            }
        }
        return false;
    }

    private boolean handleExecuteTransaction(Message msg) {
        Object transaction = msg.obj;
        IBinder token = ClientTransaction.mActivityToken.get(transaction);

        List<Object> activityCallbacks = ClientTransaction.mActivityCallbacks.get(transaction);
        if (activityCallbacks == null || activityCallbacks.isEmpty()) {
            return true;
        }

        Object item = activityCallbacks.get(0);
        if (BuildCompat.isQ() && item.getClass() == TopResumedActivityChangeItem.TYPE) {
            Object activityClientRecord = ActivityThread.mActivities.get(PCore.mainThread()).get(token);
            if (activityClientRecord != null && TopResumedActivityChangeItem.mOnTop.get(item) ==
                    ActivityThreadQ.ActivityClientRecord.isTopResumedActivity.get(activityClientRecord)) {
                return false;
            }
        } else if (item.getClass() == DestroyActivityItem.TYPE) { // 4.1.2
            handleDestroyActivity(token);
            return false;
        }

        if (ClientTransactionHandler.getActivityClient.call(PCore.mainThread(), token) != null) {
            return true;
        }
        if (item.getClass() != LaunchActivityItem.TYPE) {
            return true;
        }

        return handleLaunchActivity(msg, item);
    }

    private boolean handleLaunchActivity(Message msg, Object r) {
        Intent stubIntent;
        if (BuildCompat.isPie()) {
            stubIntent = LaunchActivityItem.mIntent.get(r);
        } else {
            stubIntent = ActivityThread.ActivityClientRecord.intent.get(r);
        }
        if (BuildCompat.isS()) { // 4.1.2
            try {
                IInterface in = ActivityClient.getmKnownInstance();
                VLog.e(TAG, "[snow]in:" + in.toString());
                if (in != null && (ActivityClientStub.getInstance(in).isEnvBad())) {
                    ActivityClientStub.getInstance(in).inject();
                }
            } catch (Throwable v1) {
                v1.printStackTrace();
            }
        }
        StubActivityRecord saveInstance = new StubActivityRecord(stubIntent);
        if (saveInstance.intent == null) {
            return true;
        }
        Intent intent = saveInstance.intent;
        IBinder token;
        if (BuildCompat.isPie()) {
            token = ClientTransaction.mActivityToken.get(msg.obj);
        } else {
            token = ActivityThread.ActivityClientRecord.token.get(r);
        }
        ActivityInfo info = saveInstance.info;
        if (info == null) {
            return true;
        }
        if (PClient.get().getClientConfig() == null) {
            InstalledAppInfo installedAppInfo = PCore.get().getInstalledAppInfo(info.packageName, 0);
            if (installedAppInfo == null) {
                return true;
            }
            VActivityManager.get().processRestarted(info.packageName, info.processName, saveInstance.userId);
            getH().sendMessageAtFrontOfQueue(Message.obtain(msg));
            return false;
        }
        RuntimeEnv.putRecord(token, saveInstance, null); // 4.1.2
        if (!PClient.get().isAppRunning()) {
            PClient.get().bindApplication(info.packageName, info.processName);
            getH().sendMessageAtFrontOfQueue(Message.obtain(msg));
            return false;
        }
        int taskId = IActivityManager.getTaskForActivity.call(
                ActivityManagerNative.getDefault.call(),
                token,
                false
        );
        if (info.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            try {
                IActivityManager.setRequestedOrientation.call(ActivityManagerNative.getDefault.call(),
                        token, info.screenOrientation);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        if ((TextUtils.equals(PClient.get().getCurrentPackage(), "com.zhiliaoapp.musically")) && Build.VERSION.SDK_INT == 26) { // 4.1.2
            InvocationStubManager.getInstance().checkEnv(AppInstrumentation.class);
        }

        VActivityManager.get().onActivityCreate(saveInstance.virtualToken, token, taskId);
        ClassLoader appClassLoader = PClient.get().getClassLoader(info.applicationInfo);
        intent.setExtrasClassLoader(appClassLoader);
        if(BuildCompat.isS()) { // 4.1.2
            Object launchActivity = ActivityThreadSnow.getLaunchingActivity(token);
            if (launchActivity != null) {
                VLog.e(TAG, "[snow]launchActivity:" + launchActivity);
                ActivityThreadSnow.ActivityClientRecord.intent(launchActivity, intent);
                ActivityThreadSnow.ActivityClientRecord.activityInfo(launchActivity, info);
                ActivityThreadSnow.ActivityClientRecord.packageInfo(launchActivity, null);
            }
        } else {
            if (BuildCompat.isPie()) {
                LaunchActivityItem.mIntent.set(r, intent);
                LaunchActivityItem.mInfo.set(r, info);
            } else {
                ActivityThread.ActivityClientRecord.intent.set(r, intent);
                ActivityThread.ActivityClientRecord.activityInfo.set(r, info);
            }
        }
        return true;
    }

    @Override
    public void inject() {
        otherCallback = getHCallback();
        mirror.android.os.Handler.mCallback.set(getH(), this);
    }

    @Override
    public boolean isEnvBad() {
        Handler.Callback callback = getHCallback();
        boolean envBad = callback != this;
        if (callback != null && envBad) {
            VLog.d(TAG, "HCallback has bad, other callback = " + callback);
        }
        return envBad;
    }

    private void handleDestroyActivity(IBinder token) { // 4.1.2
        RecordItem rItem = RuntimeEnv.getRecord(token);
        if (rItem != null) {
            RuntimeEnv.removeRecord(token);
        }
    }

    private void handleDestroyActivity(Message msg) { // 4.1.2
        handleDestroyActivity(((IBinder) msg.obj));
    }

    String msgCodeConvert(int what) { // 4.1.2
        if (what != 0x9F) {
            switch (what) {
                case 100: {
                    return "LAUNCH_ACTIVITY";
                }
                case 101: {
                    return "PAUSE_ACTIVITY";
                }
                case 102: {
                    return "PAUSE_ACTIVITY_FINISHING";
                }
                case 103: {
                    return "STOP_ACTIVITY_SHOW";
                }
                case 104: {
                    return "STOP_ACTIVITY_HIDE";
                }
                case 105: {
                    return "SHOW_WINDOW";
                }
                case 106: {
                    return "HIDE_WINDOW";
                }
                case 107: {
                    return "RESUME_ACTIVITY";
                }
                case 108: {
                    return "SEND_RESULT";
                }
                case 109: {
                    return "DESTROY_ACTIVITY";
                }
                case 110: {
                    return "BIND_APPLICATION";
                }
                case 111: {
                    return "EXIT_APPLICATION";
                }
                case 112: {
                    return "NEW_INTENT";
                }
                case 113: {
                    return "RECEIVER";
                }
                case 114: {
                    return "CREATE_SERVICE";
                }
                case 115: {
                    return "SERVICE_ARGS";
                }
                case 116: {
                    return "STOP_SERVICE";
                }
                default: {
                    switch (what) {
                        case 118: {
                            return "CONFIGURATION_CHANGED";
                        }
                        case 119: {
                            return "CLEAN_UP_CONTEXT";
                        }
                        case 120: {
                            return "GC_WHEN_IDLE";
                        }
                        case 121: {
                            return "BIND_SERVICE";
                        }
                        case 122: {
                            return "UNBIND_SERVICE";
                        }
                        case 123: {
                            return "DUMP_SERVICE";
                        }
                        case 124: {
                            return "LOW_MEMORY";
                        }
                        case 125: {
                            return "ACTIVITY_CONFIGURATION_CHANGED";
                        }
                        case 126: {
                            return "RELAUNCH_ACTIVITY";
                        }
                        case 127: {
                            return "PROFILER_CONTROL";
                        }
                        case 128: {
                            return "CREATE_BACKUP_AGENT";
                        }
                        case 129: {
                            return "DESTROY_BACKUP_AGENT";
                        }
                        case 130: {
                            return "SUICIDE";
                        }
                        case 131: {
                            return "REMOVE_PROVIDER";
                        }
                        case 132: {
                            return "ENABLE_JIT";
                        }
                        case 133: {
                            return "DISPATCH_PACKAGE_BROADCAST";
                        }
                        case 134: {
                            return "SCHEDULE_CRASH";
                        }
                        case 135: {
                            return "DUMP_HEAP";
                        }
                        case 136: {
                            return "DUMP_ACTIVITY";
                        }
                        case 137: {
                            return "SLEEPING";
                        }
                        case 138: {
                            return "SET_CORE_SETTINGS";
                        }
                        case 139: {
                            return "UPDATE_PACKAGE_COMPATIBILITY_INFO";
                        }
                        case 140: {
                            return "TRIM_MEMORY";
                        }
                        case 141: {
                            return "DUMP_PROVIDER";
                        }
                        case 142: {
                            return "UNSTABLE_PROVIDER_DIED";
                        }
                        case 143: {
                            return "REQUEST_ASSIST_CONTEXT_EXTRAS";
                        }
                        case 144: {
                            return "TRANSLUCENT_CONVERSION_COMPLETE";
                        }
                        case 145: {
                            return "INSTALL_PROVIDER";
                        }
                        case 146: {
                            return "ON_NEW_ACTIVITY_OPTIONS";
                        }
                        case 147: {
                            return "CANCEL_VISIBLE_BEHIND";
                        }
                        case 148: {
                            return "BACKGROUND_VISIBLE_BEHIND_CHANGED";
                        }
                        case 149: {
                            return "ENTER_ANIMATION_COMPLETE";
                        }
                    }

                    return Integer.toString(what);
                }
            }
        }

        return "EXECUTE_TRANSACTION";
    }

}
