package mirror.android.common;

import mirror.RefClass;
import mirror.RefStaticMethod;

// 4.0.2
public class HwFrameworkFactory {
    public static Class<?> TYPE = RefClass.load(HwFrameworkFactory.class, "android.common.HwFrameworkFactory");
    public static RefStaticMethod<Object> getHwApiCacheManagerEx;

    public static Object getHwApiCacheManagerEx() {
        if (getHwApiCacheManagerEx != null) {
            return getHwApiCacheManagerEx.call();
        }
        return null;
    }

    public static Class sClass() {
        return TYPE;
    }
}
