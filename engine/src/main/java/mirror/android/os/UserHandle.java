package mirror.android.os;

import mirror.RefClass;
import mirror.RefStaticMethod;

public class UserHandle {
    public static Class<?> TYPE = RefClass.load(UserHandle.class, "android.os.UserHandle");
    public static RefStaticMethod<Integer> getCallingUserId;
    public static RefStaticMethod<Integer> myUserId;

    public static int getCallingUserId() {
        if (getCallingUserId != null) {
            return getCallingUserId.call().intValue();
        }
        return 0;
    }

    public static int myUserId() {
        if (myUserId != null) {
            return myUserId.call().intValue();
        }
        return 0;
    }
}