package mirror.android.content.pm;

import android.content.pm.VersionedPackage;

import java.util.List;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefConstructor;
import mirror.RefMethod;
import mirror.RefObject;

public class SharedLibraryInfo { // 4.1.2
    public static Class<?> TYPE = RefClass.load(SharedLibraryInfo.class, "android.content.pm.SharedLibraryInfo");
    @MethodParams({String.class, String.class, List.class, String.class, long.class, int.class, VersionedPackage.class, List.class, List.class})
    public static RefConstructor<android.content.pm.SharedLibraryInfo> ctor;
    public static RefMethod<List> getAllCodePaths;
    public static RefObject<List> mCodePaths;
    public static RefObject<String> mName;
    public static RefObject<String> mPath;

    public static List getAllCodePaths(Object obj) {
        if (getAllCodePaths != null) {
            return getAllCodePaths.call(obj);
        }
        return null;
    }

    public static List mCodePaths(Object obj) {
        if (mCodePaths != null) {
            return mCodePaths.get(obj);
        }
        return null;
    }

    public static String mName(Object obj) {
        if (mName != null) {
            return mName.get(obj);
        }
        return null;
    }

    public static String mPath(Object obj) {
        if (mPath != null) {
            return mPath.get(obj);
        }
        return null;
    }
}
