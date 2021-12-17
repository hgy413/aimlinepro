package mirror.com.android.internal.os;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;

public class IVibratorManagerService { // 4.1.2
    public static Class<?> TYPE = RefClass.load(IVibratorService.class, "android.os.IVibratorManagerService");
    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IVibratorService.Stub.class, "android.os.IVibratorManagerService$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
