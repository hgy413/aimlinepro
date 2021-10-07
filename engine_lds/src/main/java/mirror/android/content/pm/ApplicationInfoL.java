package mirror.android.content.pm;

import android.content.pm.ApplicationInfo;
import mirror.RefClass;
import mirror.RefObject;

public class ApplicationInfoL {
    public static Class<?> TYPE = RefClass.load(ApplicationInfoL.class, ApplicationInfo.class);
    public static RefObject<String> primaryCpuAbi;
    public static RefObject<String> scanPublicSourceDir;
    public static RefObject<String> scanSourceDir;
    public static RefObject<String> secondaryCpuAbi;
    public static RefObject<String> secondaryNativeLibraryDir;
    public static RefObject<String[]> splitPublicSourceDirs;
    public static RefObject<String[]> splitSourceDirs;

    // 4.0.2
    public static String secondaryCpuAbi(ApplicationInfo arg1) {
        return ApplicationInfoL.secondaryCpuAbi == null ? null : ((String) ApplicationInfoL.secondaryCpuAbi.get(arg1));
    }

    public static void secondaryCpuAbi(ApplicationInfo arg1, String arg2) {
        RefObject v0 = ApplicationInfoL.secondaryCpuAbi;
        if (v0 != null) {
            v0.set(arg1, arg2);
        }
    }

    public static String secondaryNativeLibraryDir(ApplicationInfo arg1) {
        return ApplicationInfoL.secondaryNativeLibraryDir == null ? null : ((String) ApplicationInfoL.secondaryNativeLibraryDir.get(arg1));
    }

    public static void secondaryNativeLibraryDir(ApplicationInfo arg1, String arg2) {
        RefObject v0 = ApplicationInfoL.secondaryNativeLibraryDir;
        if (v0 != null) {
            v0.set(arg1, arg2);
        }
    }
}
