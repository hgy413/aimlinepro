package mirror.android.sec.clipboard;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.android.media.IAudioService;

// lds
public class IClipboardService {
    public static Class<?> TYPE = RefClass.load(IAudioService.class, "android.sec.clipboard.IClipboardService");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IAudioService.Stub.class, "android.sec.clipboard.IClipboardService$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}
