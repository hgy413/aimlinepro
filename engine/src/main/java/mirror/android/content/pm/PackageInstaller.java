package mirror.android.content.pm;


import android.graphics.Bitmap;
import android.net.Uri;

import android.content.pm.DataLoaderParams;

import mirror.RefBoolean;
import mirror.RefClass;
import mirror.RefConstructor;
import mirror.RefFloat;
import mirror.RefInt;
import mirror.RefLong;
import mirror.RefObject;

public class PackageInstaller {

    public static class SessionInfo {
        public static Class<?> TYPE = RefClass.load(SessionInfo.class, "android.content.pm.PackageInstaller$SessionInfo");
        public static RefBoolean active;
        public static RefObject<Bitmap> appIcon;
        public static RefObject<CharSequence> appLabel;
        public static RefObject<String> appPackageName;
        public static RefConstructor<android.content.pm.PackageInstaller.SessionInfo> ctor;
        public static RefObject<String> installerPackageName;
        public static RefInt mode;
        public static RefFloat progress;
        public static RefObject<String> resolvedBaseCodePath;
        public static RefBoolean sealed;
        public static RefInt sessionId;
        public static RefLong sizeBytes;
        public static RefInt parentSessionId; // 4.1.2

        public static int parentSessionId(Object arg1) {
            return SessionInfo.parentSessionId == null ? -1 : SessionInfo.parentSessionId.get(arg1);
        }

        public static void parentSessionId(Object arg1, int arg2) {
            if (parentSessionId != null) {
                parentSessionId.set(arg1, arg2);
            }
        }
    }

    public static class SessionParamsLOLLIPOP {
        public static Class<?> TYPE = RefClass.load(SessionParamsLOLLIPOP.class, "android.content.pm.PackageInstaller$SessionParams");
        public static RefObject<String> abiOverride;
        public static RefObject<Bitmap> appIcon;
        public static RefLong appIconLastModified;
        public static RefObject<String> appLabel;
        public static RefObject<String> appPackageName;
        public static RefInt installFlags;
        public static RefInt installLocation;
        public static RefInt mode;
        public static RefObject<Uri> originatingUri;
        public static RefObject<Uri> referrerUri;
        public static RefLong sizeBytes;
    }

    public static class SessionParamsMarshmallow {
        public static Class<?> TYPE = RefClass.load(SessionParamsMarshmallow.class, "android.content.pm.PackageInstaller$SessionParams");
        public static RefObject<String> abiOverride;
        public static RefObject<Bitmap> appIcon;
        public static RefLong appIconLastModified;
        public static RefObject<String> appLabel;
        public static RefObject<String> appPackageName;
        public static RefObject<String[]> grantedRuntimePermissions;
        public static RefInt installFlags;
        public static RefInt installLocation;
        public static RefInt mode;
        public static RefObject<Uri> originatingUri;
        public static RefObject<Uri> referrerUri;
        public static RefLong sizeBytes;
        public static RefObject<String> volumeUuid;
        public static RefObject<Boolean> isMultiPackage; // 4.0.2

        public static boolean isMultiPackage(Object arg1) { // 4.0.2
            return isMultiPackage == null ? false : ((Boolean) isMultiPackage.get(arg1)).booleanValue();
        }

        public static boolean setMultiPackage(Object obj, boolean value) {
            return isMultiPackage == null ? false : isMultiPackage.set(obj, Boolean.valueOf(value));
        }
    }

    public static class SessionParamsNew { // 4.0.2
        public static Class<?> TYPE = RefClass.load(SessionParamsNew.class, "android.content.pm.PackageInstaller$SessionParams");
        public static RefObject<DataLoaderParams> dataLoaderParams;

        public static Object dataLoaderParams(Object obj) {
            if (dataLoaderParams != null) {
                return dataLoaderParams.get(obj);
            }
            return null;
        }

        public static void dataLoaderParams(Object obj, DataLoaderParams value) {
            if (dataLoaderParams != null) {
                dataLoaderParams.set(obj, value);
            }
        }
    }
}