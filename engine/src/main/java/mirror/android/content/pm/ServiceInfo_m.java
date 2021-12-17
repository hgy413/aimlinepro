package mirror.android.content.pm;

import mirror.RefClass;
import mirror.RefObject;

public class ServiceInfo_m {
    public static Class<?> TYPE = RefClass.load(ServiceInfo_m.class, "android.content.pm.ServiceInfo");
    public static RefObject<Integer> mForegroundServiceType;

    public static int mForegroundServiceType(android.content.pm.ServiceInfo serviceInfo) {
        return (mForegroundServiceType != null ? mForegroundServiceType.get(serviceInfo) : null).intValue();
    }

    public static void mForegroundServiceType(android.content.pm.ServiceInfo serviceInfo, int i2) {
        if (mForegroundServiceType != null) {
            mForegroundServiceType.set(serviceInfo, Integer.valueOf(i2));
        }
    }
}
