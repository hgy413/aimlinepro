package mirror.android.content.pm;

import android.content.pm.PackageParser;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefConstructor;

public class SigningInfo { // 4.0.2
    public static Class<?> TYPE = RefClass.load(SigningInfo.class, "android.content.pm.SigningInfo");
    @MethodParams({PackageParser.SigningDetails.class})
    public static RefConstructor<Object> ctor;
}
