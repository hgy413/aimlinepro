package mirror.android.app;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;

import java.lang.reflect.Method;
import java.util.List;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;

public class ActivityThreadSnow { // 4.1.2
    public static Class<?> Class = RefClass.load(ActivityThreadSnow.class, "android.app.ActivityThread");
    @MethodParams({IBinder.class})
    public static RefMethod<Object> getActivityClient;
    @MethodParams({IBinder.class})
    public static RefMethod<Object> getLaunchingActivity;
    @MethodParams({Object.class, List.class})
    public static RefMethod<Void> handleNewIntent;

    public static class ActivityClientRecord {
        public static Class<?> TYPE = RefClass.load(ActivityClientRecord.class, "android.app.ActivityThread$ActivityClientRecord");
        public static RefObject<ActivityInfo> activityInfo;
        public static RefObject<Intent> intent;
        public static RefObject<Object> packageInfo;

        public static ActivityInfo activityInfo(Object obj) {
            if (activityInfo != null) {
                return activityInfo.get(obj);
            }
            return null;
        }

        public static Intent intent(Object obj) {
            if (intent != null) {
                return intent.get(obj);
            }
            return null;
        }

        public static Object packageInfo(Object obj) {
            if (packageInfo != null) {
                return packageInfo.get(obj);
            }
            return null;
        }

        public static void activityInfo(Object obj, ActivityInfo activityInfo2) {
            if (activityInfo != null) {
                activityInfo.set(obj, activityInfo2);
            }
        }

        public static void intent(Object obj, Intent intent2) {
            if (intent != null) {
                intent.set(obj, intent2);
            }
        }

        public static void packageInfo(Object obj, Object obj2) {
            if (packageInfo != null) {
                packageInfo.set(obj, obj2);
            }
        }
    }

    public static Object getActivityClient(IBinder iBinder) {
        Object currentActivityThread = ActivityThread.currentActivityThread();
        if (currentActivityThread == null || getActivityClient == null) {
            return null;
        }
        return getActivityClient.call(currentActivityThread, iBinder);
    }

    public static Object getLaunchingActivity(IBinder iBinder) {
        Object currentActivityThread = ActivityThread.currentActivityThread();
        if (currentActivityThread == null || getLaunchingActivity == null) {
            return null;
        }
        return getLaunchingActivity.call(currentActivityThread, iBinder);
    }

    public static void handleNewIntent(Object obj, List list) {
        Method declaredMethod;
        try {
            Object currentActivityThread = ActivityThread.currentActivityThread();
            if (currentActivityThread != null && (declaredMethod = currentActivityThread.getClass().getDeclaredMethod("handleNewIntent", obj.getClass(), List.class)) != null) {
                declaredMethod.setAccessible(true);
                declaredMethod.invoke(currentActivityThread, obj, list);
            }
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }
}