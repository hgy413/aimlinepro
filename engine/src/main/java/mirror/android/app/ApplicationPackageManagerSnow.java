package mirror.android.app;

import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;
import mirror.RefStaticMethod;

public class ApplicationPackageManagerSnow { // 4.1.2
    public static Class<?> TYPE = RefClass.load(ApplicationPackageManagerSnow.class, "android.app.ApplicationPackageManager");
    public static RefStaticMethod<Void> disableGetPackagesForUidCache;
    public static RefMethod<Object> getPermissionManager;
    public static RefObject<Object> mPermissionManager;

    public static void disableGetPackagesForUidCache() {
        if (disableGetPackagesForUidCache != null) {
            disableGetPackagesForUidCache.call(new Object[0]);
        }
    }

    public static Object getPermissionManager(Object obj) {
        if (getPermissionManager != null) {
            return getPermissionManager.call(obj, new Object[0]);
        }
        return null;
    }

    public static Object mPermissionManager(Object obj) {
        if (mPermissionManager != null) {
            return mPermissionManager.get(obj);
        }
        return null;
    }

    public static void mPermissionManager(Object obj, Object obj2) {
        if (mPermissionManager != null) {
            mPermissionManager.set(obj, obj2);
        }
    }
}
