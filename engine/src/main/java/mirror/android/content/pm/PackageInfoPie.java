package mirror.android.content.pm;

import mirror.RefClass;
import mirror.RefObject;

/**
 * @author SwiftGan
 */

public class PackageInfoPie {
    public static Class<?> TYPE = RefClass.load(PackageInfoPie.class, "android.content.pm.PackageInfo");
    public static RefObject<Object> signingInfo;
}