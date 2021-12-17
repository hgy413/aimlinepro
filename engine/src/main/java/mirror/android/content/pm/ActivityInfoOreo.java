package mirror.android.content.pm;

import android.content.pm.ActivityInfo;
import android.content.res.TypedArray;

import mirror.MethodParams;
import mirror.MethodReflectParams;
import mirror.RefClass;
import mirror.RefStaticMethod;

// lds
public class ActivityInfoOreo {
    public static Class<?> TYPE = RefClass.load(ActivityInfoOreo.class, ActivityInfo.class);
    @MethodReflectParams({"int"})
    public static RefStaticMethod<Boolean> isFixedOrientation;

    @MethodParams({TypedArray.class})
    public static RefStaticMethod<Boolean> isTranslucentOrFloating;
}
