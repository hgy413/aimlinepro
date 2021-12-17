package mirror.android.app;

import android.app.ActivityManager;

import mirror.RefClass;
import mirror.RefObject;

public class ActivityManagerNew { // 4.1.2
    public static Class<?> TYPE = RefClass.load(ActivityManagerNew.class, ActivityManager.class);

    public static class PendingIntentInfo {
        public static Class<?> TYPE = RefClass.load(PendingIntentInfo.class, "android.app.ActivityManager$PendingIntentInfo");
        public static RefObject<String> mCreatorPackage;
        public static RefObject<Integer> mCreatorUid;

        public static String mCreatorPackage(Object obj) {
            if (mCreatorPackage != null) {
                return mCreatorPackage.get(obj);
            }
            return null;
        }

        public static int mCreatorUid(Object obj) {
            if (mCreatorUid != null) {
                return mCreatorUid.get(obj).intValue();
            }
            return -1;
        }

        public static void mCreatorPackage(Object obj, String str) {
            if (mCreatorPackage != null) {
                mCreatorPackage.set(obj, str);
            }
        }

        public static void mCreatorUid(Object obj, int i2) {
            if (mCreatorUid != null) {
                mCreatorUid.set(obj, Integer.valueOf(i2));
            }
        }
    }
}
