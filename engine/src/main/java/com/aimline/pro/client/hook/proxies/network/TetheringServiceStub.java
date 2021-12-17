package com.aimline.pro.client.hook.proxies.network;

import android.net.IIntResultListener;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

import mirror.android.net.ITetheringConnector;

public class TetheringServiceStub extends BinderInvocationProxy {// 4.1.2

    public static class IsTetheringSupported extends StaticMethodProxy {

        public IsTetheringSupported() {
            super("isTetheringSupported");
        }

        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            int v0 = ArrayUtils.indexOfLast(objArr, IIntResultListener.class, 0);
            if (v0 >= 0) {
                IIntResultListener v0_1 = (IIntResultListener) objArr[v0];
                if (v0_1 != null) {
                    v0_1.onResult(3);
                    return null;
                }
            }

            return super.call(obj, method, objArr);
        }
    }

    public TetheringServiceStub() {
        super(ITetheringConnector.Stub.asInterface, "tethering");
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
        addMethodProxy(new IsTetheringSupported());
        addMethodProxy(new ResultStaticMethodProxy("stopAllTethering", null));
    }
}