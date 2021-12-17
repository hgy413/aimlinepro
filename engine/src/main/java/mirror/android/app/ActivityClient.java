package mirror.android.app;

import android.os.IInterface;

import mirror.RefClass;
import mirror.RefObject;
import mirror.RefStaticObject;

public class ActivityClient { // 4.1.2
    public static RefStaticObject<Object> INTERFACE_SINGLETON;
    public static Class<?> TYPE = RefClass.load(ActivityClient.class, "android.app.ActivityClient");

    public static class ActivityClientControllerSingleton {
        public static Class<?> TYPE = RefClass.load(ActivityClientControllerSingleton.class, "android.app.ActivityClient$ActivityClientControllerSingleton");
        public static RefObject<IInterface> mKnownInstance;

        public static IInterface mKnownInstance(Object obj) {
            if (mKnownInstance != null) {
                return mKnownInstance.get(obj);
            }
            return null;
        }

        public static void mKnownInstance(Object obj, IInterface iInterface) {
            if (mKnownInstance != null) {
                mKnownInstance.set(obj, iInterface);
            }
        }
    }

    public static Object INTERFACE_SINGLETON() {
        if (INTERFACE_SINGLETON != null) {
            return INTERFACE_SINGLETON.get();
        }
        return null;
    }

    public static IInterface getmKnownInstance() {
        if (INTERFACE_SINGLETON() != null) {
            return ActivityClientControllerSingleton.mKnownInstance(INTERFACE_SINGLETON());
        }
        return null;
    }

    public static void setmKnownInstance(IInterface iInterface) {
        if (INTERFACE_SINGLETON() != null) {
            ActivityClientControllerSingleton.mKnownInstance(INTERFACE_SINGLETON(), iInterface);
        }
    }

    public static void INTERFACE_SINGLETON(Object obj) {
        if (INTERFACE_SINGLETON != null) {
            INTERFACE_SINGLETON.set(obj);
        }
    }
}
