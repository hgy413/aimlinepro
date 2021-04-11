package mirror.com.qualcomm.qti;

import android.os.IInterface;

import mirror.RefClass;
import mirror.RefStaticObject;
import mirror.com.vivo.framework.vperf.VPerformance;

// lds
public class Performance {
    public static Class<?> TYPE = RefClass.load(VPerformance.class, "com.qualcomm.qti.Performance");
    public static RefStaticObject<IInterface> sPerfService;
}
