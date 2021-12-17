package mirror.android.content.pm;

import mirror.MethodReflectParams;
import mirror.RefClass;
import mirror.RefObject;
import mirror.RefStaticMethod;

public class PackageParser24 {
    public static Class<?> TYPE = RefClass.load(PackageParser24.class, "android.content.pm.PackageParser");
    @MethodReflectParams({"android.content.pm.PackageParser$Package", "int"})
    public static RefStaticMethod<Void> collectCertificates;

    public static class PackageLite {
        public static Class<?> TYPE = RefClass.load(PackageLite.class, "android.content.pm.PackageParser$PackageLite");
        public static RefObject<Boolean> use32bitAbi;

        public static boolean use32bitAbi(Object obj) throws Exception {
            return (use32bitAbi != null ? Boolean.valueOf(use32bitAbi.get(obj).booleanValue()) : null).booleanValue();
        }
    }
}