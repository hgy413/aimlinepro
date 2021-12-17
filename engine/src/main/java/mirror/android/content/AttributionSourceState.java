package mirror.android.content;

import android.os.IBinder;
import android.os.Parcelable;
import android.os.Process;

import mirror.RefClass;
import mirror.RefObject;

public class AttributionSourceState { // 4.1.2
    public static Class<?> TYPE = RefClass.load(AttributionSourceState.class, "android.content.AttributionSourceState");
    public static RefObject<Parcelable[]> next;
    public static RefObject<String> packageName;
    public static RefObject<IBinder> token;
    public static RefObject<Integer> uid;

    public static void next(Object obj, Parcelable[] parcelableArr) {
        if (next != null) {
            next.set(obj, parcelableArr);
        }
    }

    public static void packageName(Object obj, String str) {
        if (packageName != null) {
            packageName.set(obj, str);
        }
    }

    public static void token(Object obj, IBinder iBinder) {
        if (token != null) {
            token.set(obj, iBinder);
        }
    }

    public static void uid(Object obj, int i2) {
        if (uid != null) {
            uid.set(obj, Integer.valueOf(i2));
        }
    }

    public static Parcelable[] next(Object obj) {
        if (next != null) {
            return next.get(obj);
        }
        return null;
    }

    public static String packageName(Object obj) {
        if (packageName != null) {
            return packageName.get(obj);
        }
        return null;
    }

    public static IBinder token(Object obj) {
        if (token != null) {
            return token.get(obj);
        }
        return null;
    }

    public static int uid(Object obj) {
        if (uid != null) {
            return uid.get(obj).intValue();
        }
        return Process.myUid();
    }
}
