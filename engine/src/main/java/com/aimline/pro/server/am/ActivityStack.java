package com.aimline.pro.server.am;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;
import android.text.TextUtils;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.Constants;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.collection.SparseArray;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.ObjectsCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.ClassUtils;
import com.aimline.pro.helper.utils.ComponentUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.remote.AppTaskInfo;
import com.aimline.pro.remote.StubActivityRecord;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;

import mirror.android.app.ActivityManagerNative;
import mirror.android.app.ActivityThread;
import mirror.android.app.IApplicationThread;
import mirror.com.android.internal.R_Hide;

import static android.content.pm.ActivityInfo.LAUNCH_MULTIPLE;
import static android.content.pm.ActivityInfo.LAUNCH_SINGLE_INSTANCE;
import static android.content.pm.ActivityInfo.LAUNCH_SINGLE_TASK;
import static android.content.pm.ActivityInfo.LAUNCH_SINGLE_TOP;

/**
 *
 */

/* package */ class ActivityStack {
    private static final String TAG = "ActivityStack";
    private final ActivityManager mAM;
    private final VActivityManagerService mService;

    /**
     * [Key] = TaskId [Value] = TaskRecord
     */
    private final SparseArray<TaskRecord> mHistory = new SparseArray<>();
    private final List<ActivityRecord> mLaunchingActivities = new ArrayList<>();


    ActivityStack(VActivityManagerService mService) {
        this.mService = mService;
        mAM = (ActivityManager) PCore.get().getContext().getSystemService(Context.ACTIVITY_SERVICE);
    }

    private static void removeFlags(Intent intent, int flags) {
        intent.setFlags(intent.getFlags() & ~flags);
    }

    private static boolean containFlags(Intent intent, int flags) {
        return (intent.getFlags() & flags) != 0;
    }

    private void deliverNewIntentLocked(int userId, ActivityRecord sourceRecord, ActivityRecord targetRecord, Intent intent) {
        if (targetRecord == null) {
            return;
        }
        String creator = getCallingPackage(userId, sourceRecord);
        if (creator == null) {
            creator = "android";
        }
        try {
            targetRecord.process.client.scheduleNewIntent(creator, targetRecord.token, intent);
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (NullPointerException npe) {
            npe.printStackTrace();
        }
    }

    private TaskRecord findTaskByAffinityLocked(int userId, String affinity) {
        for (int i = 0; i < this.mHistory.size(); i++) {
            TaskRecord r = this.mHistory.valueAt(i);
            if (userId == r.userId && affinity.equals(r.affinity)) {
                return r;
            }
        }
        return null;
    }

    private TaskRecord findTaskByIntentLocked(int userId, Intent intent) {
        for (int i = 0; i < this.mHistory.size(); i++) {
            TaskRecord r = this.mHistory.valueAt(i);
            if (userId == r.userId && r.taskRoot != null
                    && ObjectsCompat.equals(intent.getComponent(), r.taskRoot.getComponent())) {
                return r;
            }
        }
        return null;
    }

    private ActivityRecord findActivityByToken(int userId, IBinder token) {
        ActivityRecord target = null;
        if (token != null) {
            for (int i = 0; i < this.mHistory.size(); i++) {
                TaskRecord task = this.mHistory.valueAt(i);
                if (task.userId != userId) {
                    continue;
                }
                synchronized (task.activities) {
                    for (ActivityRecord r : task.activities) {
                        if (r.token == token) {
                            target = r;
                        }
                    }
                }
            }
        }
        return target;
    }

    /**
     * App started in VA may be removed in OverView screen, then AMS.removeTask
     * will be invoked, all data struct about the task in AMS are released,
     * while the client's process is still alive. So remove related data in VA
     * as well. A new TaskRecord will be recreated in `onActivityCreated`
     */
    private void optimizeTasksLocked() {
        List<ActivityManager.RecentTaskInfo> recentTask = PCore.get().getRecentTasksEx(Integer.MAX_VALUE,
                ActivityManager.RECENT_WITH_EXCLUDED | ActivityManager.RECENT_IGNORE_UNAVAILABLE);
        int N = mHistory.size();
        while (N-- > 0) {
            TaskRecord task = mHistory.valueAt(N);
            ListIterator<ActivityManager.RecentTaskInfo> iterator = recentTask.listIterator();
            boolean taskAlive = false;
            while (iterator.hasNext()) {
                ActivityManager.RecentTaskInfo info = iterator.next();
                if (info.id == task.taskId) {
                    taskAlive = true;
                    iterator.remove();
                    break;
                }
            }
            if (!taskAlive) {
                mHistory.removeAt(N);
            }
        }
    }


    int startActivitiesLocked(int userId, Intent[] intents, ActivityInfo[] infos, String[] resolvedTypes, IBinder resultTo, Bundle options, int callingUid) {
        for (int i = 0; i < intents.length; i++) {
            startActivityLocked(userId, intents[i], infos[i], resultTo, options, null, 0, callingUid, null);
        }
        return 0;
    }


    private boolean isAllowUseSourceTask(ActivityRecord source, ActivityInfo info) {
        if (source == null) {
            return false;
        }
        if (source.info.launchMode == ActivityInfo.LAUNCH_SINGLE_INSTANCE) {
            return false;
        }
        return true;
    }

    // lds
    private boolean isFaceBookMessenger(String affinity, ActivityRecord sourceRecord, TaskRecord sourceTask, ActivityInfo info) {
        if (sourceTask != null && sourceRecord != null) {
            try {
                if (sourceRecord.info != null && sourceRecord.component != null) {
                    if (info == null) {
                        return false;
                    }

                    if (("com.facebook.orca".equals(affinity))
                            && ("com.facebook.messenger.intents.IntentHandlerActivity".equals(sourceRecord.component.getClassName()))
                            && ("com.facebook.messenger.neue.MainActivity".equals(info.name))) {
                        return sourceRecord.info.launchMode == LAUNCH_SINGLE_INSTANCE ? true : false;
                    }
                }
            } catch (Throwable unused_ex) {
            }

            return false;
        }

        return false;
    }

    // lds
    private static int getInfoFlags(ActivityInfo info) {
        int v0 = (info.flags & 0x80) == 0 ? 0 : 0x40000000;
        return (info.flags & 0x20) == 0 ? v0 : v0 | 0x800000;
    }

    int startActivityLocked(int userId, Intent intent, ActivityInfo info, IBinder resultTo, Bundle options, String resultWho, int requestCode, int callingUid, Intent newIntent) { // 4.0.2
        synchronized (mHistory) {
            optimizeTasksLocked();
        }
        ActivityRecord sourceRecord = findActivityByToken(userId, resultTo);
        if (sourceRecord == null) {
            resultTo = null;
        }
        String affinity = ComponentUtils.getTaskAffinity(info);
        int mLauncherFlags = 0;
        boolean newTask = containFlags(intent, Intent.FLAG_ACTIVITY_NEW_TASK);
        boolean clearTop = containFlags(intent, Intent.FLAG_ACTIVITY_CLEAR_TOP);
        boolean clearTask = containFlags(intent, Intent.FLAG_ACTIVITY_CLEAR_TASK);
        boolean multipleTask = newTask && containFlags(intent, Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
        boolean reorderToFront = containFlags(intent, Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
        boolean singleTop = containFlags(intent, Intent.FLAG_ACTIVITY_SINGLE_TOP);

        if ((info.flags & ActivityInfo.FLAG_EXCLUDE_FROM_RECENTS) != 0
                || containFlags(intent, Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS)) {
            mLauncherFlags |= Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS;
        }

        boolean notStartToFront = false;
        if (clearTop || singleTop || clearTask) {
            notStartToFront = true;
        }
        if (!newTask) {
            clearTask = false;
        }
        TaskRecord sourceTask = null;
        if (sourceRecord != null) {
            sourceTask = sourceRecord.task;
        }

        TaskRecord reuseTask = null;
        if (!multipleTask) {
            switch (info.launchMode) {
                case LAUNCH_SINGLE_INSTANCE:
                case LAUNCH_SINGLE_TASK: { // lds
                    reuseTask = findTaskByAffinityLocked(userId, affinity);
                    break;
                }
                case LAUNCH_MULTIPLE:
                case LAUNCH_SINGLE_TOP: {
                    if (newTask || sourceTask == null) {
                        reuseTask = findTaskByAffinityLocked(userId, affinity);
                    } else if (isAllowUseSourceTask(sourceRecord, info)) {
                        reuseTask = sourceTask;
                    } else if (isFaceBookMessenger(affinity, sourceRecord, sourceTask, info)) { // lds
                        reuseTask = findTaskByAffinityLocked(userId, affinity);
                    }
                    break;
                }
                default:
                    break;
            }
        }
        if (reuseTask == null || reuseTask.isFinishing()) {
            // lds
            if ((PCore.get().isRun32BitPlugin(intent.getComponent().getPackageName()))
                    && !Intent.ACTION_MAIN.equals(intent.getAction())) {
                Intent intent_2 = startActivityProcess(userId, sourceRecord,
                        newActivityRecord(sourceRecord, intent, info, null), intent, info,
                        callingUid);
                if (intent_2 != null) {
                    startActivityFromSourceTask(null, null, intent_2, resultWho, requestCode, options, StubManifest.PACKAGE_NAME_32BIT);
                }
                return 0;
            }
            return startActivityInNewTaskLocked(mLauncherFlags, sourceRecord, userId, intent, info
                    , options,
                    callingUid, newIntent);
        }

        mAM.moveTaskToFront(reuseTask.taskId, 0);
        /*
         * 一个APP的界面已经打开，我们按Home，再从桌面打开App，不会重新启动App的界面，
         * 而是直接仅仅把界面切到前台。
         *
         */
        boolean startTaskToFront = !notStartToFront
                && ComponentUtils.intentFilterEquals(reuseTask.taskRoot, intent)
                && reuseTask.taskRoot.getFlags() == intent.getFlags();

        if (startTaskToFront) {
            return 0;
        }
        ActivityRecord notifyNewIntentActivityRecord = null;
        boolean marked = false;
        ComponentName component = ComponentUtils.toComponentName(info);
        if (info.launchMode == LAUNCH_SINGLE_INSTANCE) {
            synchronized (reuseTask.activities) {
                for (ActivityRecord r : reuseTask.activities) {
                    if (r.component.equals(component)) {
                        notifyNewIntentActivityRecord = r;
                        break;
                    }
                }
            }
        }
        boolean notReorderToFront = false;
        if (info.launchMode == LAUNCH_SINGLE_TASK || clearTop) {
            synchronized (reuseTask.activities) {
                notReorderToFront = true;
                /*
                 * (1）如果当前task包含这个Activity，这个Activity以上的Activity出栈，这个Activity到达栈顶。
                 */
                int N = reuseTask.activities.size();
                while (N-- > 0) {
                    ActivityRecord r = reuseTask.activities.get(N);
                    if (!r.marked) {
                        if (r.component.equals(component)) {
                            notifyNewIntentActivityRecord = r;
                            marked = true;
                            break;
                        } else { // 4.1.2
                            if (info.targetActivity == null || r.info == null || r.info.targetActivity == null) {
                                continue;
                            } else {
                                if (!TextUtils.equals(info.targetActivity, r.info.targetActivity) || !TextUtils.equals(info.packageName, r.info.packageName)) {
                                    continue;
                                } else {
                                    notifyNewIntentActivityRecord = r;
                                    marked = true;
                                    break;
                                }
                            }
                        }

                    }
                }

                if (marked) {
                    while (N++ < reuseTask.activities.size() - 1) {
                        reuseTask.activities.get(N).marked = true;
                    }
                    /*
                     *  处理 ClearTop:
                     * （2）如果这个Activity是standard模式，这个Activity也出栈，并且重新实例化到达栈顶。
                     */
                    boolean isNo = !ActivityStack.containFlags(intent, Intent.FLAG_ACTIVITY_CLEAR_TASK) || (info.launchMode != LAUNCH_SINGLE_TASK ? false : true);
                    if (clearTop && info.launchMode == LAUNCH_MULTIPLE || isNo) { // 4.1.2
                        notifyNewIntentActivityRecord.marked = true;
                        notifyNewIntentActivityRecord = null;
                    }
                }
            }
        }
        if (info.launchMode == LAUNCH_SINGLE_TOP || singleTop) {
            notReorderToFront = true;
            /*
             * 打开的Activity如果在栈顶，则不创建新的实例，并且会触发onNewIntent事件。
             */
            ActivityRecord top = reuseTask.getTopActivityRecord();
            if (top != null && !top.marked && top.component.equals(component)) {
                notifyNewIntentActivityRecord = top;
            }
        }
        if (reorderToFront) {
            ActivityRecord top = reuseTask.getTopActivityRecord();
            if (top.component.equals(component)) {
                notifyNewIntentActivityRecord = top;
            } else {
                /*
                 * 由于无法直接实现将要启动的Activity从栈中拉到栈顶，
                 * 我们直接将它finish掉，并在栈顶重新启动。
                 * 然而，某些Activity不能这样做（典例：网易新闻分享到微博然后点取消）
                 * 好在还可以workaround之。
                 */
                synchronized (reuseTask.activities) {
                    int N = reuseTask.activities.size();
                    while (N-- > 0) {
                        ActivityRecord r = reuseTask.activities.get(N);
                        if (r.component.equals(component)) {
                            if (SpecialComponentList.isSinaActivity(component.getClassName())) { // 4.1.2
                                notifyNewIntentActivityRecord = r;
                            } else {
                                r.marked = true;
                                marked = true;
                            }
                            break;
                        }
                    }
                }
            }
        }


        // 4.0.2
        if (((ActivityStack.isCleanWhenTaskResetFlags(intent)) || (ActivityStack.isDocumentLaunchMode(info))) && findActivityRcord(userId, affinity, intent, info) == null) {
            clearTask = false;
        }

        if (clearTask) {
            synchronized (reuseTask.activities) {
                for (ActivityRecord r : reuseTask.activities) {
                    r.marked = true;
                }
            }
            marked = true;
        }
        if (marked) {
            finishMarkedActivity();
        }
        if (notifyNewIntentActivityRecord != null) {
            deliverNewIntentLocked(userId, sourceRecord, notifyNewIntentActivityRecord, intent);
            if (!notifyNewIntentActivityRecord.marked) {
                return 0;
            }
        }
        ActivityRecord targetRecord = newActivityRecord(sourceRecord, intent, info, resultTo);
        Intent destIntent = startActivityProcess(userId, sourceRecord, targetRecord, intent, info,
                callingUid);

        if (destIntent != null) {
            destIntent.addFlags(mLauncherFlags);
            destIntent.addFlags(intent.getFlags() & Intent.FLAG_ACTIVITY_FORWARD_RESULT | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            destIntent.addFlags(getInfoFlags(info));
            ActivityRecord startFrom;
            if (sourceTask == reuseTask) {
                startFrom = sourceRecord;
            } else {
                startFrom = reuseTask.getTopActivityRecord();
            }
            VLog.e(TAG, "startFrom " + startFrom + ", destIntent " + destIntent);
            if (Build.VERSION.SDK_INT >= 30) { // 4.0.2
                if (newIntent != null && destIntent.getComponent() != null) {
                    boolean is32Bit = StubManifest.is32bitPackageName(destIntent.getComponent().getPackageName());
                    if (is32Bit) {
                        fillIn(destIntent, newIntent);
                        return 0;
                    }
                    if (startFrom != null && (startFrom.process != null && (startFrom.process.isExt) && !is32Bit)) {
                        fillIn(destIntent, newIntent);
                        return 0;
                    }
                }
            }

            if (startFrom != null) {
                String hostPkg = PCore.get().getHostPackageName(startFrom.info.packageName);
                if (Build.VERSION.SDK_INT >= 30) {
                    hostPkg = StubManifest.PACKAGE_NAME;
                }
                startActivityFromSourceTask(startFrom.process, startFrom.token, destIntent, resultWho, requestCode, options, hostPkg); // todo ludashi modify
            } else {
                startActivityFromSourceTask(null, null, destIntent, resultWho, requestCode, options, null);
            }
            return 0;
        } else {
            synchronized (mLaunchingActivities) {
                mLaunchingActivities.remove(targetRecord);
            }
            return -1;
        }
    }

    private ActivityRecord newActivityRecord(ActivityRecord sourceRecord, Intent intent, ActivityInfo info, IBinder resultTo) {
        ComponentName caller = sourceRecord != null ? sourceRecord.component : null;
        ActivityRecord targetRecord = new ActivityRecord(caller, intent, info, resultTo);
        synchronized (mLaunchingActivities) {
            mLaunchingActivities.add(targetRecord);
        }
        return targetRecord;
    }


    private int startActivityInNewTaskLocked(int launcherFlags, ActivityRecord sourceRecord,
                                             final int userId, Intent intent, final ActivityInfo info, final Bundle options, int callingUid, Intent newIntent) {
        ActivityRecord targetRecord = newActivityRecord(sourceRecord, intent, info, null);
        final Intent destIntent = startActivityProcess(userId, sourceRecord, targetRecord, intent,
                info,
                callingUid);
        if (destIntent != null) {
            destIntent.addFlags(launcherFlags);
            destIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            destIntent.addFlags(Intent.FLAG_ACTIVITY_MULTIPLE_TASK);
            destIntent.addFlags(Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED);
            destIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT); // lds
            boolean noAnimation = false;
            try {
                noAnimation = intent.getBooleanExtra("_VA_|no_animation", false);
            } catch (Throwable e) {
                // ignore
            }
            if (noAnimation) {
                destIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            }
            if (newIntent != null) { // 4.0.2
                this.fillIn(destIntent, newIntent);
                return 0;
            }
            if (options != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
                PCore.get().getContext().startActivity(destIntent, options);
            } else {
                PCore.get().getContext().startActivity(destIntent);
            }
            return 0;
        } else {
            mLaunchingActivities.remove(targetRecord);
            return -1;
        }

    }

    private void finishMarkedActivity() {
        synchronized (mHistory) {
            int N = mHistory.size();
            while (N-- > 0) {
                final TaskRecord task = mHistory.valueAt(N);
                synchronized (task.activities) {
                    for (ActivityRecord r : task.activities) {
                        if (!r.marked) {
                            continue;
                        }
                        try {
                            r.process.client.finishActivity(r.token);
                        } catch (RemoteException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    public boolean finishActivityAffinity(int userId, IBinder token) {
        synchronized (mHistory) {
            ActivityRecord r = findActivityByToken(userId, token);
            if (r == null) {
                return false;
            }
            String taskAffinity = ComponentUtils.getTaskAffinity(r.info);
            synchronized (r.task.activities) {
                for (int index = r.task.activities.indexOf(r); index >= 0; --index) {
                    ActivityRecord cur = r.task.activities.get(index);
                    if (!ComponentUtils.getTaskAffinity(cur.info).equals(taskAffinity)) {
                        break;
                    }
                    cur.marked = true;
                }
            }
        }
        finishMarkedActivity();
        return false;
    }

    private void startActivityFromSourceTask(ProcessRecord r, final IBinder resultTo, final Intent intent, final String resultWho,
                                             final int requestCode, final Bundle options, String hostPkg) {
        realStartActivityLocked(r.appThread, resultTo, intent, resultWho, requestCode, options, hostPkg);
    }


    private void realStartActivityLocked(IInterface appThread, IBinder resultTo, Intent intent, String resultWho, int requestCode,
                                         Bundle options, String hostPkg) {
        Class<?>[] types = mirror.android.app.IActivityManager.startActivity.paramList();
        Object[] args = new Object[types.length];
        if ((BuildCompat.isVivo()) && appThread != null) { // lds
            args[0] = appThread;
        } else if ((BuildCompat.isQ()) && (StubManifest.PACKAGE_NAME_32BIT.equals(hostPkg)) && appThread != null) {
            args[0] = appThread;
        } else if (types[0] == IApplicationThread.TYPE) {
            args[0] = ActivityThread.getApplicationThread.call(PCore.mainThread(), new Object[0]);
        }
        int intentIndex = ArrayUtils.protoIndexOf(types, Intent.class);
        int resultToIndex = ArrayUtils.protoIndexOf(types, IBinder.class, 2);
        int optionsIndex = ArrayUtils.protoIndexOf(types, Bundle.class);
        int resolvedTypeIndex = intentIndex + 1;
        int resultWhoIndex = resultToIndex + 1;
        int requestCodeIndex = resultToIndex + 2;

        args[intentIndex] = intent;
        args[resultToIndex] = resultTo;
        args[resultWhoIndex] = resultWho;
        args[requestCodeIndex] = requestCode;
        if (optionsIndex != -1) {
            args[optionsIndex] = options;
        }
        args[resolvedTypeIndex] = intent.getType();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            args[intentIndex - 1] = hostPkg;
        }
        ClassUtils.fixArgs(types, args);

        try {
            mirror.android.app.IActivityManager.startActivity.call(ActivityManagerNative.getDefault.call(),
                    (Object[]) args);
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    private String fetchStubActivity(int vpid, ActivityInfo targetInfo) {

        boolean isFloating = false;
        boolean isTranslucent = false;
        boolean showWallpaper = false;
        try {
            int[] R_Styleable_Window = R_Hide.styleable.Window.get();
            int R_Styleable_Window_windowIsTranslucent = R_Hide.styleable.Window_windowIsTranslucent.get();
            int R_Styleable_Window_windowIsFloating = R_Hide.styleable.Window_windowIsFloating.get();
            int R_Styleable_Window_windowShowWallpaper = R_Hide.styleable.Window_windowShowWallpaper.get();

            AttributeCache.Entry ent = AttributeCache.instance().get(targetInfo.packageName, targetInfo.theme,
                    R_Styleable_Window);
            if (ent != null && ent.array != null) {
                showWallpaper = ent.array.getBoolean(R_Styleable_Window_windowShowWallpaper, false);
                isTranslucent = ent.array.getBoolean(R_Styleable_Window_windowIsTranslucent, false);
                isFloating = ent.array.getBoolean(R_Styleable_Window_windowIsFloating, false);
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }

        if ((targetInfo.flags & 0x400000) != 0) { // lds FLAG_SUPPORTS_PICTURE_IN_PICTURE
            return StubManifest.getStubActivityPIPName(vpid);
        }

        boolean isDialogStyle = isFloating || isTranslucent || showWallpaper;
        if (isDialogStyle) {
            return StubManifest.getStubDialogName(vpid);
        } else {
            return StubManifest.getStubActivityName(vpid);
        }
    }

    private Intent startActivityProcess(int userId, ActivityRecord sourceRecord,// my
                                        ActivityRecord targetRecord, Intent intent, ActivityInfo info, int callingUid) {
        ProcessRecord targetApp = mService.startProcessIfNeedLocked(info.processName, userId, info.packageName, -1, callingUid);
        if (targetApp == null) {
            return null;
        }
        return getStartStubActivityIntentInner(intent, sourceRecord, targetApp.isExt,
                targetApp.vpid, userId
                , targetRecord, info);
    }

    private Intent getStartStubActivityIntentInner(Intent intent, ActivityRecord sourceRecord,
                                                   boolean is32bit, int vpid, int userId, ActivityRecord targetRecord, ActivityInfo info) {
        Intent newIntent = new Intent(intent);
        Intent targetIntent = new Intent();
        targetIntent.setClassName(StubManifest.getStubPackageName(is32bit), fetchStubActivity(vpid, info));
        ComponentName component = newIntent.getComponent();
        if (component == null) {
            component = ComponentUtils.toComponentName(info);
        }
        targetIntent.setType(component.flattenToString());
        ComponentName caller = sourceRecord != null ? sourceRecord.component : null;
        StubActivityRecord saveInstance = new StubActivityRecord(newIntent, info, userId,
                targetRecord, caller);
        saveInstance.saveToIntent(targetIntent);
        return targetIntent;
    }


    void onActivityCreated(ProcessRecord targetApp, IBinder token, int taskId, ActivityRecord record) {
        synchronized (mLaunchingActivities) {
            mLaunchingActivities.remove(record);
        }
        synchronized (mHistory) {
            optimizeTasksLocked();
            TaskRecord task = mHistory.get(taskId);
            if (task == null) {
                task = new TaskRecord(taskId, targetApp.userId, ComponentUtils.getTaskAffinity(record.info), record.intent);
                mHistory.put(taskId, task);
                Intent intent = new Intent(Constants.ACTION_NEW_TASK_CREATED);
                intent.putExtra(Constants.EXTRA_USER_HANDLE, record.userId);
                intent.putExtra(Constants.EXTRA_PACKAGE_NAME, record.info.packageName);
                PCore.get().getContext().sendBroadcast(intent);
            }
            record.init(task, targetApp, token);
            synchronized (task.activities) {
                task.activities.add(record);
            }
        }
    }

    void onActivityResumed(int userId, IBinder token) {
        synchronized (mHistory) {
            optimizeTasksLocked();
            ActivityRecord r = findActivityByToken(userId, token);
            if (r != null) {
                synchronized (r.task.activities) {
                    r.task.activities.remove(r);
                    r.task.activities.add(r);
                }
            }
        }
    }


    void onActivityFinish(int userId, IBinder token) {
        synchronized (mHistory) {
            ActivityRecord r = findActivityByToken(userId, token);
            if (r != null) {
                r.marked = true;
            }
        }
    }

    ActivityRecord onActivityDestroyed(int userId, IBinder token) {
        synchronized (mHistory) {
            optimizeTasksLocked();
            ActivityRecord r = findActivityByToken(userId, token);
            if (r != null) {
                r.marked = true;
                synchronized (r.task.activities) {
                    // We shouldn't remove task at this point,
                    // it will be removed by optimizeTasksLocked().
                    r.task.activities.remove(r);
                }
            }
            return r;
        }
    }

    void processDied(ProcessRecord record) {
        synchronized (mHistory) {
            optimizeTasksLocked();
            int N = mHistory.size();
            while (N-- > 0) {
                TaskRecord task = mHistory.valueAt(N);
                synchronized (task.activities) {
                    try {
                        Iterator<ActivityRecord> iterator = task.activities.iterator();
                        while (iterator.hasNext()) {
                            ActivityRecord r = iterator.next();
                            if (r.process.pid != record.pid) {
                                continue;
                            }
                            iterator.remove();
                            if (task.activities.isEmpty()) {
                                mHistory.remove(task.taskId);
                            }
                        }
                    } catch (Throwable e) { // 4.0.2
                        //
                    }
                }
            }
        }
    }

    String getPackageForToken(int userId, IBinder token) {
        synchronized (mHistory) {
            ActivityRecord r = findActivityByToken(userId, token);
            if (r != null) {
                return r.info.packageName;
            }
            return null;
        }
    }

    ComponentName getCallingActivity(int userId, IBinder token) { // 4.1.2
        ActivityRecord r = this.getCallingRecordLocked(userId, token);
        return r == null ? null : r.intent.getComponent();
    }

    public String getCallingPackage(int userId, IBinder token) { // 4.1.2
        ActivityRecord r = this.getCallingRecordLocked(userId, token);
        return r == null ? null : r.info.packageName;
    }

    AppTaskInfo getTaskInfo(int taskId) {
        synchronized (mHistory) {
            TaskRecord task = mHistory.get(taskId);
            if (task != null) {
                return task.getAppTaskInfo();
            }
            return null;
        }
    }

    ComponentName getActivityClassForToken(int userId, IBinder token) {
        synchronized (mHistory) {
            ActivityRecord r = findActivityByToken(userId, token);
            if (r != null) {
                return r.component;
            }
            return null;
        }
    }

    @SuppressLint("WrongConstant")
    private void fillIn(Intent destIntent, Intent newIntent) { // 4.0.2
        if(newIntent != null) {
            newIntent.fillIn(destIntent, 0xFF);
        }
    }

    public static boolean isCleanWhenTaskResetFlags(Intent intent) { // 4.0.2
        return Build.VERSION.SDK_INT >= 21 && intent != null && (intent.getFlags() & 0x80000) == 0x80000;
    }

    public static boolean isDocumentLaunchMode(ActivityInfo info) { // 4.0.2
        return Build.VERSION.SDK_INT >= 21
                && info != null ? info.documentLaunchMode == ActivityInfo.DOCUMENT_LAUNCH_INTO_EXISTING || info.documentLaunchMode == ActivityInfo.DOCUMENT_LAUNCH_ALWAYS : false;
    }

    private ActivityRecord findActivityRcord(int userId, String affinity, Intent intent, ActivityInfo info) { // 4.0.2
        int size = this.mHistory.size();
        List<ActivityManager.RunningTaskInfo> runningTaskList = size <= 0 ? null : this.mAM.getRunningTasks(size + 1);
        boolean isOk = (ActivityStack.isCleanWhenTaskResetFlags(intent)) || (ActivityStack.isDocumentLaunchMode(info)) ? true : false;
        Uri uri = isOk == false ? null : intent.getData();
        ComponentName component = intent.getComponent();
        if (info.targetActivity != null) {
            component = new ComponentName(info.packageName, info.targetActivity);
        }

        if (runningTaskList != null && Build.VERSION.SDK_INT >= 21) {
            for (ActivityManager.RunningTaskInfo tif : runningTaskList) {
                TaskRecord task = mHistory.get(tif.id);
                if (task == null || task.userId != userId) {
                    continue;
                }

                ActivityRecord r = findActivityRcordByTask(task);
                if (r == null || r.info.launchMode == 3) {
                    continue;
                }
                Intent taskRoot = task.taskRoot;
                Uri newUri = taskRoot != null && (ActivityStack.isCleanWhenTaskResetFlags(taskRoot)) ? taskRoot.getData() : null;
                if (taskRoot == null || taskRoot.getComponent() == null || taskRoot.getComponent().compareTo(component) != 0 || !ObjectsCompat.equals(uri, newUri)) {
                    continue;
                }

                return r;
            }
        }

        for (int i=0; i< mHistory.size(); i++) {
            TaskRecord task = mHistory.valueAt(i);
            if (userId == task.userId && (TextUtils.equals(task.affinity, affinity))) {
                if (Build.VERSION.SDK_INT >= 21) {
                    Intent taskRoot = task.taskRoot;
                    boolean isData = ActivityStack.isCleanWhenTaskResetFlags(taskRoot);
                    Uri myUri = taskRoot != null && (isData) ? taskRoot.getData() : null;
                    if ((isOk != false || (isData)) && (taskRoot == null || taskRoot.getComponent() == null || taskRoot.getComponent().compareTo(component) != 0 || !ObjectsCompat.equals(uri, myUri))) {
                        continue;
                    }
                }

                for (int j = task.activities.size() - 1; j >= 0; --j) {
                    ActivityRecord r = task.activities.get(j);
                    if (!r.marked && r.info.launchMode != 3) {
                        return r;
                    }
                }
            }
        }

        return null;
    }

    private ActivityRecord findActivityRcordByTask(TaskRecord task) { // 4.0.2
        int N = task.activities.size() - 1;
        while (N >= 0) {
            ActivityRecord r = task.activities.get(N);
            if (r.marked) {
                --N;
                continue;
            }

            return r;
        }

        return null;
    }

    public ActivityRecord getTopActivityRecord() { // 4.0.2
        synchronized (mHistory) {
            try {
                List<ActivityManager.RunningTaskInfo> runningTaskList = mAM.getRunningTasks(1);
                ActivityManager.RunningTaskInfo rtf = runningTaskList == null || runningTaskList.size() <= 0 ? null : runningTaskList.get(0);
                if (rtf != null) {
                    TaskRecord task = mHistory.get(rtf.id);
                    if (task != null) {
                        ActivityRecord r = this.findActivityRcordByTask(task);
                        return r;
                    }
                }
            } catch (Throwable e) {
                //
            }
        }
        return null;
    }

    boolean topActivityIsLoging() { // 4.0.2
        ActivityRecord r = getTopActivityRecord();
        if (r != null) {
            return r.process == null || r.component == null
                    || !TextUtils.equals(r.process.processName, "com.google.android.gms.ui")
                    || !TextUtils.equals(r.component.getClassName(), "com.google.android.gms.auth.uiflows.minutemaid.MinuteMaidActivity")
                    && !TextUtils.equals(r.component.getClassName(), "com.google.android.gms.auth.uiflows.addaccount.PreAddAccountActivity") ? false : true;
        }

        return false;
    }

    public boolean isAppTask(int userId, int taskId, String callingPackage) { // 4.1.2
        synchronized (mHistory) {
            TaskRecord taskRecord = mHistory.get(taskId);
            Object tasktargetBase = null;
            if (taskRecord != null && taskRecord.userId == userId && taskRecord.taskRoot != null) {
                tasktargetBase = taskRecord.taskRoot.getComponent();
            }

            boolean isRet = false;
            VLog.i("ActivityStack", "isAppTask " + userId + " taskId " + taskId + " taskRecord " + taskRecord + " tasktargetBase " + tasktargetBase + " callingPackage " + callingPackage);
            if (tasktargetBase != null && (TextUtils.equals(((ComponentName) tasktargetBase).getPackageName(), callingPackage))) {
                isRet = true;
            }

            return isRet;
        }
    }

    private ActivityRecord getCallingRecordLocked(int userId, IBinder token) { // 4.1.2
        ActivityRecord r = this.findActivityByToken(userId, token);
        if (r == null) {
            return null;
        }

        ActivityRecord rTo = this.findActivityByToken(userId, r.resultTo);
        if (rTo != null && rTo.resultTo != null && (r.hasForwardResultFlag())) {
            ActivityRecord rNew = this.findActivityByToken(userId, rTo.resultTo);
            return rNew == null ? rTo : rNew;
        }

        return rTo;
    }
}