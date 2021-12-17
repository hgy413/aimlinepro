package mirror.android.content.pm;

import android.content.pm.ApplicationInfo;

import java.util.List;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;

public class ApplicationInfoSnow { // 4.1.2
    public static Class<?> TYPE = RefClass.load(ApplicationInfoSnow.class, ApplicationInfo.class);
    @MethodParams({int.class})
    public static RefMethod<Void> setHiddenApiEnforcementPolicy;
    public static RefObject<List<SharedLibraryInfo>> sharedLibraryInfos;

    public static List sharedLibraryInfos(ApplicationInfo applicationInfo) {
        if (sharedLibraryInfos != null) {
            return sharedLibraryInfos.get(applicationInfo);
        }
        return null;
    }

    public static void sharedLibraryInfos(ApplicationInfo applicationInfo, List list) {
        if (sharedLibraryInfos != null) {
            sharedLibraryInfos.set(applicationInfo, list);
        }
    }
}
