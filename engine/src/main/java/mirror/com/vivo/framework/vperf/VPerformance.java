package mirror.com.vivo.framework.vperf;

import android.os.IInterface;

import mirror.RefClass;
import mirror.RefStaticObject;

// lds
public class VPerformance { 
    public static Class<?> TYPE = RefClass.load(VPerformance.class, "com.vivo.framework.vperf.VPerformance");
    public static RefStaticObject<IInterface> sPerfService;
}
