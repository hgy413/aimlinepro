package mirror.android.content.pm;

import android.content.pm.ApplicationInfo;
import android.util.SparseArray;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;
import mirror.RefObject;

public class ApplicationInfoO { // 4.0.2
    public static Class<?> TYPE = RefClass.load(ApplicationInfoO.class, ApplicationInfo.class);
    public static RefObject<Integer> privateFlags;
    @MethodParams({int.class})
    public static RefMethod<Void> setHiddenApiEnforcementPolicy;
    public static RefObject<SparseArray<int[]>> splitDependencies;

    public static int privateFlags(ApplicationInfo applicationInfo) {
        if (privateFlags != null) {
            return privateFlags.get(applicationInfo).intValue();
        }
        return 0;
    }

    public static SparseArray<int[]> splitDependencies(ApplicationInfo info) {
        if (splitDependencies != null) {
            return splitDependencies.get(info);
        }
        return null;
    }

    public static void privateFlags(ApplicationInfo info, int value) {
        if (privateFlags != null) {
            privateFlags.set(info, Integer.valueOf(value));
        }
    }

    public static void splitDependencies(ApplicationInfo info, SparseArray<int[]> value) {
        if (splitDependencies != null) {
            splitDependencies.set(info, value);
        }
    }
}
