package mirror.android.content;

import android.content.Intent;
import android.os.Bundle;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefMethod;

/**
 *
 */

public class IIntentReceiverJB_Safely { // 4.1.2
    public static Class<?> TYPE = RefClass.load(IIntentReceiverJB_Safely.class, "android.content.IIntentReceiver");

    @MethodParams({Intent.class, int.class,
            String.class, Bundle.class, boolean.class, boolean.class, int.class})
    public static RefMethod<Void> performReceive;

    public static void performReceive(Object obj, Intent intent, int i2, String str, Bundle bundle, boolean z, boolean z2, int i3) {
        if (performReceive != null) {
            performReceive.call(obj, intent, Integer.valueOf(i2), str, bundle, Boolean.valueOf(z), Boolean.valueOf(z2), Integer.valueOf(i3));
        }
    }
}
