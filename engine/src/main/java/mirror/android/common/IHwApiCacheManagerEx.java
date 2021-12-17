package mirror.android.common;

import mirror.RefClass;
import mirror.RefMethod;

// 4.0.2
public class IHwApiCacheManagerEx {
    public static Class<?> TYPE = RefClass.load(IHwApiCacheManagerEx.class, "android.common.IHwApiCacheManagerEx");
    public static RefMethod<Object> disableCache;

    public static void disableCache(Object obj) {
        if (disableCache != null) {
            disableCache.call(obj);
        }
    }

    public static Class sClass() {
        return TYPE;
    }
}
