package com.aimline.pro.client.hook.proxies.network;

import android.os.IBinder;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.utils.Reflect;

import java.lang.reflect.Method;

import mirror.android.net.ITetheringConnector;

public class TetheringServiceStub extends BinderInvocationProxy {

    public static class IsTetheringSupported extends StaticMethodProxy {
        public IsTetheringSupported(String str) {
            super(str);
        }

        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            try {
                if (objArr.length < 2 || !(objArr[2] instanceof IBinder)) {
                    return null;
                }
                new Reflect(objArr[2]).callBest("onResult", 3);
                return null;
            } catch (Throwable unused) {
                return null;
            }
        }
    }

    public TetheringServiceStub() {
        super(ITetheringConnector.asInterface, "tethering");
    }

    public void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("tether", null));
        addMethodProxy(new ResultStaticMethodProxy("untether", null));
        addMethodProxy(new ResultStaticMethodProxy("setUsbTethering", null));
        addMethodProxy(new ResultStaticMethodProxy("startTethering", null));
        addMethodProxy(new ResultStaticMethodProxy("stopTethering", null));
        addMethodProxy(new ResultStaticMethodProxy("requestLatestTetheringEntitlementResult", null));
        addMethodProxy(new ResultStaticMethodProxy("registerTetheringEventCallback", null));
        addMethodProxy(new ResultStaticMethodProxy("unregisterTetheringEventCallback", null));
        addMethodProxy(new IsTetheringSupported("isTetheringSupported"));
        addMethodProxy(new ResultStaticMethodProxy("stopAllTethering", null));
    }
}