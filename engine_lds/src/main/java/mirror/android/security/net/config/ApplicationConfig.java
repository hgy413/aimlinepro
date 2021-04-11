package mirror.android.security.net.config;

import mirror.MethodReflectParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.RefStaticObject;

// lds
public class ApplicationConfig {
    public static Class<?> TYPE = RefClass.load(ApplicationConfig.class, "android.security.net.config.ApplicationConfig");

    public static RefStaticObject<Object> sInstance;
    @MethodReflectParams({"android.security.net.config.ApplicationConfig"})
    public static RefStaticMethod<Void> setDefaultInstance;

    public static void sInstance(Object obj) {
        if (sInstance != null) {
            sInstance.set(obj);
        }
    }

    public static void setDefaultInstance(Object obj) {
        if (setDefaultInstance != null) {
            setDefaultInstance.call(obj);
        }
    }
}
