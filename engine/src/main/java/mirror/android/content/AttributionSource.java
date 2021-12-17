package mirror.android.content;

import android.os.Binder;
import android.os.IBinder;
import android.os.Parcelable;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;

public class AttributionSource { // 4.1.2

    public static Class<?> TYPE = RefClass.load(AttributionSource.class, "android.content.AttributionSource");
    @MethodParams({Object.class})
    public static RefMethod<Boolean> equals;
    public static RefMethod<String> getAttributionTag;
    public static RefMethod<String> getPackageName;
    public static RefMethod<IBinder> getToken;
    public static RefObject<Object> mAttributionSourceState;
    @MethodParams({Binder.class})
    public static RefMethod<Parcelable> withToken;

    public static boolean equals(Object obj, Object obj2) {
        if (equals == null) {
            return false;
        }
        return equals.call(obj, obj2).booleanValue();
    }

    public static String getAttributionTag(Object obj) {
        if (getAttributionTag != null) {
            return getAttributionTag.call(obj);
        }
        return null;
    }

    public static String getPackageName(Object obj) {
        if (getPackageName != null) {
            return getPackageName.call(obj);
        }
        return null;
    }

    public static IBinder getToken(Object obj) {
        if (getToken != null) {
            return getToken.call(obj);
        }
        return null;
    }

    public static void mAttributionSourceState(Object obj, Object obj2) {
        if (mAttributionSourceState != null) {
            mAttributionSourceState.set(obj, obj2);
        }
    }

    public static Parcelable newInstance(Object arg3) {
        if (arg3 == null) {
            return null;
        }

        Parcelable v1 = AttributionSource.withToken(arg3, null);
        if (v1 == null) {
            return null;
        }

        Object v2 = AttributionSource.mAttributionSourceState(v1);
        if (v2 != null) {
            AttributionSourceState.token(v2, AttributionSource.getToken(arg3));
            Object v3 = AttributionSource.mAttributionSourceState(arg3);
            if (v3 != null) {
                AttributionSourceState.next(v2, AttributionSourceState.next(v3));
            }

            return v1;
        }

        return null;
    }

    public static Parcelable withToken(Object obj, Binder binder) {
        if (withToken == null) {
            return null;
        }
        return withToken.call(obj, binder);
    }

    public static Object mAttributionSourceState(Object obj) {
        if (mAttributionSourceState != null) {
            return mAttributionSourceState.get(obj);
        }
        return null;
    }
}
