package mirror.android.content.pm;

import android.content.pm.*;
import android.content.pm.PackageParser;

import java.io.File;

import mirror.RefClass;
import mirror.RefConstructor;
import mirror.RefMethod;
import mirror.MethodParams;
import mirror.MethodReflectParams;
import mirror.RefObject;
import mirror.RefStaticMethod;

/**
 *
 */

public class PackageParserMarshmallow {
    public static Class<?> TYPE = RefClass.load(PackageParserMarshmallow.class, "android.content.pm.PackageParser");
    @MethodReflectParams({"android.content.pm.PackageParser$Package", "int"})
    public static RefMethod<Void> collectCertificates;
    public static RefConstructor<PackageParser> ctor;
    @MethodReflectParams({"android.content.pm.PackageParser$Activity", "int", "android.content.pm.PackageUserState", "int"})
    public static RefStaticMethod<ActivityInfo> generateActivityInfo;
    @MethodReflectParams({"android.content.pm.PackageParser$Package", "int", "android.content.pm.PackageUserState"})
    public static RefStaticMethod<ApplicationInfo> generateApplicationInfo;
    @MethodReflectParams({"android.content.pm.PackageParser$Package", "[I", "int", "long", "long", "java.util.Set", "android.content.pm.PackageUserState"})
    public static RefStaticMethod<PackageInfo> generatePackageInfo;
    @MethodReflectParams({"android.content.pm.PackageParser$Provider", "int", "android.content.pm.PackageUserState", "int"})
    public static RefStaticMethod<ProviderInfo> generateProviderInfo;
    @MethodReflectParams({"android.content.pm.PackageParser$Service", "int", "android.content.pm.PackageUserState", "int"})
    public static RefStaticMethod<ServiceInfo> generateServiceInfo;
    @MethodParams({File.class, int.class})
    public static RefStaticMethod<Object> parseApkLite; // 4.0.2
    @MethodParams({File.class, int.class})
    public static RefMethod<PackageParser.Package> parsePackage;
    @MethodParams({File.class, int.class})
    public static RefStaticMethod<Object> parsePackageLite; // 4.0.2

    public static class ApkLite { // 4.0.2
        public static Class<?> TYPE = RefClass.load(ApkLite.class, "android.content.pm.PackageParser$ApkLite");
        public static RefObject<String> packageName;
        public static RefObject<String> splitName;
        public static RefObject<Integer> versionCode;

        public static String packageName(Object obj) throws Exception {
            if (packageName != null) {
                return packageName.get(obj);
            }
            return null;
        }

        public static String splitName(Object obj) throws Exception {
            if (splitName != null) {
                return splitName.get(obj);
            }
            return null;
        }

        public static int versionCode(Object obj) throws Exception {
            Integer num = versionCode != null ? versionCode.get(obj) : null;
            if (Integer.class.isInstance(num)) {
                return num.intValue();
            }
            return -1;
        }
    }

    public static class PackageLite { // 4.0.2
        public static Class<?> TYPE = RefClass.load(PackageLite.class, "android.content.pm.PackageParser$PackageLite");
        public static RefObject<String> baseCodePath;
        public static RefObject<String> packageName;
        public static RefObject<String[]> splitCodePaths;
        public static RefObject<String[]> splitNames;

        public static String baseCodePath(Object obj) throws Exception {
            if (baseCodePath != null) {
                return baseCodePath.get(obj);
            }
            return null;
        }

        public static String packageName(Object obj) throws Exception {
            if (packageName != null) {
                return packageName.get(obj);
            }
            return null;
        }

        public static String[] splitCodePaths(Object obj) throws Exception {
            if (splitCodePaths != null) {
                return splitCodePaths.get(obj);
            }
            return null;
        }

        public static String[] splitNames(Object obj) throws Exception {
            if (splitNames != null) {
                return splitNames.get(obj);
            }
            return null;
        }
    }

    public static Object parseApkLite(File file, int i2) throws Throwable {
        if (parseApkLite == null) {
            return null;
        }
        return parseApkLite.callWithException(file, Integer.valueOf(i2));
    }

    public static Object parsePackageLite(File file, int i2) throws Throwable {
        if (parsePackageLite == null) {
            return null;
        }
        return parsePackageLite.callWithException(file, Integer.valueOf(i2));
    }
}
