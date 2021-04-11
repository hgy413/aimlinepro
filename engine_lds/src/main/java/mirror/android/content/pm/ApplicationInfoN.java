package mirror.android.content.pm;

import android.content.pm.ApplicationInfo;

import mirror.RefClass;
import mirror.RefObject;

public class ApplicationInfoN {
    public static Class<?> TYPE = RefClass.load(ApplicationInfoN.class, ApplicationInfo.class);
    public static RefObject<String> deviceProtectedDataDir;
    public static RefObject<String> deviceEncryptedDataDir;
    public static RefObject<String> credentialProtectedDataDir;
    public static RefObject<String> credentialEncryptedDataDir;
    public static RefObject<Integer> networkSecurityConfigRes; // lds

    public static int networkSecurityConfigRes(ApplicationInfo applicationInfo) {
        Integer num = networkSecurityConfigRes != null ? networkSecurityConfigRes.get(applicationInfo) : null;
        if (Integer.class.isInstance(num)) {
            return num.intValue();
        }
        return 0;
    }

    public static void networkSecurityConfigRes(ApplicationInfo applicationInfo, Integer num) {
        if (networkSecurityConfigRes != null) {
            networkSecurityConfigRes.set(applicationInfo, num);
        }
    }
}
