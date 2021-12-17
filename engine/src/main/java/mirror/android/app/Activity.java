package mirror.android.app;


import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.IBinder;

import mirror.RefBoolean;
import mirror.RefClass;
import mirror.RefObject;
import mirror.RefInt;

public class Activity {
    public static Class<?> TYPE = RefClass.load(Activity.class, "android.app.Activity");
    public static RefObject<ActivityInfo> mActivityInfo;
    public static RefBoolean mFinished;
    public static RefObject<android.app.Activity> mParent;
    public static RefInt mResultCode;
    public static RefObject<Intent> mResultData;
    public static RefObject<IBinder> mToken;
    public static RefObject<String> mEmbeddedID;

    public static IBinder getToken(android.app.Activity arg1) { // 4.0.2
        return mToken == null ? null : mToken.get(arg1);
    }
}
