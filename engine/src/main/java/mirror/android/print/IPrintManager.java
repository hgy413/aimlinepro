package mirror.android.print;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;

// 4.0.2
public class IPrintManager {
    public static Class<?> TYPE = RefClass.load(IPrintManager.class, "android.print.IPrintManager");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(Stub.class, "android.print.IPrintManager$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
