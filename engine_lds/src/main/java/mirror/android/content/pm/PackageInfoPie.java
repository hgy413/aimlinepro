package mirror.android.content.pm;

import mirror.RefClass;
import mirror.RefObject;

public class PackageInfoPie {
    public static Class<?> TYPE = RefClass.load((Class<?>) PackageInfoPie.class, "android.content.pm.PackageInfo");
    public static RefObject<Object> signingInfo;
}