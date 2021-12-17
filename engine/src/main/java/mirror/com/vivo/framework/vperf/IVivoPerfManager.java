package mirror.com.vivo.framework.vperf;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.android.media.IAudioService;

// lds
public class IVivoPerfManager {
    public static Class<?> TYPE = RefClass.load(IAudioService.class, "com.vivo.framework.vperf.IVivoPerfManager");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IAudioService.Stub.class, "com.vivo.framework.vperf.IVivoPerfManager$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
