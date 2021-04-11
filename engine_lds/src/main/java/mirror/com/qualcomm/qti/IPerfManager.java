package mirror.com.qualcomm.qti;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.android.media.IAudioService;

// lds
public class IPerfManager {
    public static Class<?> TYPE = RefClass.load(IAudioService.class, "com.qualcomm.qti.IPerfManager");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IAudioService.Stub.class, "com.qualcomm.qti.IPerfManager$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
