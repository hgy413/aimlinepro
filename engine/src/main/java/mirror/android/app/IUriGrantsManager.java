package mirror.android.app;

import android.os.IBinder;
import android.os.IInterface;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefStaticMethod;
import mirror.RefStaticObject;
import mirror.android.media.IMediaRouterService;

// lds
public class IUriGrantsManager {

    public static Class<?> TYPE = RefClass.load(IMediaRouterService.class, "android.app.IUriGrantsManager");

    public static class Stub {
        public static Class<?> TYPE = RefClass.load(IMediaRouterService.Stub.class, "android.app.IUriGrantsManager$Stub");
        @MethodParams({IBinder.class})
        public static RefStaticMethod<IInterface> asInterface;
    }
}