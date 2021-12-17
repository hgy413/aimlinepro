package com.aimline.pro.client.hook.proxies.pm;

import android.os.Build;
import android.os.IInterface;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.os.VUserHandle;

import java.lang.reflect.Method;

import mirror.android.app.ActivityThread;

/**
 *
 */
@Inject(MethodProxies.class)
public final class PackageManagerStub extends MethodInvocationProxy<MethodInvocationStub<IInterface>> {

    public PackageManagerStub() {
        super(new MethodInvocationStub<>(ActivityThread.sPackageManager.get()));
    }

    // http://aospxref.com/android-11.0.0_r21/xref/frameworks/base/services/tests/servicestests/src/com/android/server/backup/testutils/PackageManagerStub.java#214
    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("addPermissionAsync", true));
        addMethodProxy(new IsPermissionRevokedByPolicy("isPermissionRevokedByPolicy")); //  dk
        addMethodProxy(new ResultStaticMethodProxy("addPermission", true));
        addMethodProxy(new ResultStaticMethodProxy("performDexOpt", true));
        addMethodProxy(new ResultStaticMethodProxy("performDexOptIfNeeded", false));
        addMethodProxy(new ResultStaticMethodProxy("performDexOptSecondary", true));
        addMethodProxy(new ResultStaticMethodProxy("addOnPermissionsChangeListener", 0));
        addMethodProxy(new ResultStaticMethodProxy("removeOnPermissionsChangeListener", 0));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("shouldShowRequestPermissionRationale"));
        if (Build.VERSION.SDK_INT >= 24) { // 4.1.2
            addMethodProxy(new ResultStaticMethodProxy("checkPackageStartable", 0));
        }
        if (BuildCompat.isOreo()) {
            addMethodProxy(new ResultStaticMethodProxy("notifyDexLoad", 0));
            addMethodProxy(new ResultStaticMethodProxy("notifyPackageUse", 0));
            addMethodProxy(new ResultStaticMethodProxy("setInstantAppCookie", false));
            addMethodProxy(new ResultStaticMethodProxy("isInstantApp", false));
        }

    }

    @Override
    public void inject() throws Throwable {
        final IInterface hookedPM = getInvocationStub().getProxyInterface();
        ActivityThread.sPackageManager.set(hookedPM);
        BinderInvocationStub pmHookBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        pmHookBinder.copyMethodProxies(getInvocationStub());
        pmHookBinder.replaceService("package");
    }

    @Override
    public boolean isEnvBad() {
        return getInvocationStub().getProxyInterface() != ActivityThread.sPackageManager.get();
    }

    private static void replaceLastAppUid(Object[] args) { // dk
        int indexOfLast = ArrayUtils.indexOfLast(args, Integer.class);
        if (indexOfLast != -1) {
            int uid = (int) args[indexOfLast];
            if (uid == VUserHandle.myUserId()) {
                args[indexOfLast] = PCore.get().myUserId();
            }
        }
    }

    public static class IsPermissionRevokedByPolicy extends ReplaceLastPkgMethodProxy { // dk
        public IsPermissionRevokedByPolicy(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppUid(objArr);
                return super.call(who, method, objArr);
            } catch (Throwable unused) {
                return false;
            }
        }
    }

}
