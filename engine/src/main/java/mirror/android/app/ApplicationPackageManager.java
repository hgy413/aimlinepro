package mirror.android.app;

import android.os.IInterface;

import mirror.RefClass;
import mirror.RefObject;

public class ApplicationPackageManager { // 4.1.2
    public static Class<?> TYPE = RefClass.load(ApplicationPackageManager.class, "android.app.ApplicationPackageManager");
    public static RefObject<IInterface> mPermissionManager;

    public static Object mPermissionManager(Object obj) {
        if (mPermissionManager != null) {
            return mPermissionManager.get(obj);
        }
        return null;
    }

    public static void mPermissionManager(Object obj, IInterface iInterface) {
        if (mPermissionManager != null) {
            mPermissionManager.set(obj, iInterface);
        }
    }
}