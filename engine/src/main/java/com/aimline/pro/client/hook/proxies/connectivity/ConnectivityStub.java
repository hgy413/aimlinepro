package com.aimline.pro.client.hook.proxies.connectivity;

import android.content.Context;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.os.VUserHandle;

import java.lang.reflect.Method;

import mirror.android.net.IConnectivityManager;

/**
 * @author legency
 * @see android.net.ConnectivityManager
 */
public class ConnectivityStub extends BinderInvocationProxy {

    public ConnectivityStub() {
        super(IConnectivityManager.Stub.asInterface, Context.CONNECTIVITY_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();

        // 4.1.2
        addMethodProxy(new ResultStaticMethodProxy("isTetheringSupported", Boolean.valueOf(true)));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("requestNetwork"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getNetworkCapabilities"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("listenForNetwork"));

        // dk
        addMethodProxy(new ResultStaticMethodProxy( "reportInetCondition", null));
        addMethodProxy(new ResultStaticMethodProxy("checkMobileProvisioning", (int)-1));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getDefaultNetworkCapabilitiesForUser") {
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                try {
                    if ((int)args[0] == VUserHandle.myUserId()) {
                        args[0] = VUserHandle.realUserId();
                    }
                    return super.call(who, method, args);
                } catch (Throwable throwable) {
                    return null;
                }
            }
        });

        // http://aospxref.com/android-11.0.0_r21/xref/frameworks/base/core/java/android/net/IConnectivityManager.aidl#175
        if (BuildCompat.isR()) { // dk
            addMethodProxy(new ReplaceCallingPkgMethodProxy("pendingRequestForNetwork"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("pendingListenForNetwork"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("registerConnectivityDiagnosticsCallback"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNetworkCapabilities"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("requestRouteToHostAddress"));
        }
    }
}
