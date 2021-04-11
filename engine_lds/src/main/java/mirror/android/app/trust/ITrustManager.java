package mirror.android.app.trust;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.android.accounts.IAccountManager;

// lds
public class ITrustManager {
    public static Class<?> TYPE = RefClass.load(IAccountManager.class, "android.app.trust.ITrustManager");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IAccountManager.Stub.class, "android.app.trust.ITrustManager$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
