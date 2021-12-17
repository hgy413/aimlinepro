package mirror.android.os;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;

// lds
public class SystemProperties {
    public static Class<?> TYPE = RefClass.load(SystemProperties.class, "android.os.SystemProperties");
    @MethodParams({String.class, String.class})
    private static RefStaticMethod<String>  get;
    public static String get(String key, String def) {
        if ( get == null) {
            return def;
        }
        return  get.call(key, def);
    }
}
