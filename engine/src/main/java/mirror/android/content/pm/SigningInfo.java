package mirror.android.content.pm;

import android.content.pm.PackageParser;

import mirror.MethodParams;
import mirror.RefClass;
import mirror.RefConstructor;

/**
 * @author SwiftGan
 */

public class SigningInfo {
    public static Class<?> TYPE = RefClass.load(SigningInfo.class, "android.content.pm.SigningInfo");
    @MethodParams({PackageParser.SigningDetails.class})
    public static RefConstructor<Object> ctor;
}
