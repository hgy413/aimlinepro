package mirror.android.content.pm;

import android.content.pm.VersionedPackage;

import java.util.List;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefConstructor;

public class SharedLibraryInfo26 {
    public static Class<?> TYPE = RefClass.load(SharedLibraryInfo.class, "android.content.pm.SharedLibraryInfo");
    @MethodParams({String.class, long.class, int.class, VersionedPackage.class, List.class})
    public static RefConstructor<android.content.pm.SharedLibraryInfo> ctor;
}
