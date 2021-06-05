package mirror.android.content.pm;

import android.content.pm.ApplicationInfo;

import mirror.RefClass;
import mirror.RefObject;

public class ApplicationInfoO {
    public static Class<?> TYPE = RefClass.load(ApplicationInfoO.class, (Class<?>) ApplicationInfo.class);
    public static RefObject<Integer> privateFlags;
    public static RefObject splitDependencies;
}
