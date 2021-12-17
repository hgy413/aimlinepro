package mirror.android.camera;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;

public class ICameraService {
    /**
     * @see android.hardware.ICameraService
     * */
    public static Class<?> TYPE = RefClass.load(ICameraService.class, "android.hardware.ICameraService");
    /**
     * @see android.hardware.ICameraService.Stub
     * */
    public static class Stub {
        public static Class<?> TYPE = RefClass.load(Stub.class, "android.hardware.ICameraService$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
