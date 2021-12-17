package mirror.android.app;

import java.io.File;

import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;

public class ContextImplSnow { // 4.1.2
    public static Class<?> TYPE = RefClass.load(ContextImplSnow.class, "android.app.ContextImpl");
    public static RefMethod<Object> getAttributionSource;
    public static RefObject<Object> mAttributionSource;

    public static Object getAttributionSource(Object obj) {
        if (getAttributionSource != null) {
            return getAttributionSource.call(obj);
        }
        return null;
    }

    public static Object mAttributionSource(Object obj) {
        if (mAttributionSource != null) {
            return mAttributionSource.get(obj);
        }
        return null;
    }

    public static void mAttributionSource(Object obj, Object obj2) {
        if (mAttributionSource != null) {
            mAttributionSource.set(obj, obj2);
        }
    }
}
