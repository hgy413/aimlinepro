package mirror.android.permission;

import android.os.IInterface;

import mirror.RefClass;
import mirror.RefObject;

public class PermissionManager {
    public static Class<?> TYPE = RefClass.load(PermissionManager.class, "android.permission.PermissionManager");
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
