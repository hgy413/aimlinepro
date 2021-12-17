package mirror.android.app;

import android.app.ActivityManager;
import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefStaticMethod;

public class IAppTask { // 4.1.2
    public static Class<?> TYPE = RefClass.load(IAppTask.class, "android.app.IAppTask");
    public static RefMethod<android.app.ActivityManager.RecentTaskInfo> getTaskInfo;

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(Stub.class, "android.app.IAppTask$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;

        public static Object asInterface(IBinder iBinder) {
            if (asInterface == null) {
                return null;
            }
            return asInterface.call(iBinder);
        }
    }

    public static ActivityManager.RecentTaskInfo getTaskInfo(Object obj) {
        if (getTaskInfo != null) {
            return getTaskInfo.call(obj, new Object[0]);
        }
        return null;
    }
}
