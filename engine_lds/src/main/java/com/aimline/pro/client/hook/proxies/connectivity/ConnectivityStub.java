package com.aimline.pro.client.hook.proxies.connectivity;

import android.content.Context;
import android.os.Build;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.MethodProxy;

import java.lang.reflect.Method;

import mirror.android.net.IConnectivityManager;

/**
 * @author legency
 * @see android.net.ConnectivityManager
 */
public class ConnectivityStub extends BinderInvocationProxy {

    public static class CheckMobileProvisioning extends MethodProxy {
        public CheckMobileProvisioning() {
        }

        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            return -1;
        }

        public String getMethodName() {
            return "checkMobileProvisioning";
        }
    }

    public static class IsTetheringSupported extends MethodProxy {
        public IsTetheringSupported() {
        }

        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            return false;
        }

        public String getMethodName() {
            return "isTetheringSupported";
        }
    }

    public static class ReportInetCondition extends MethodProxy {
        public ReportInetCondition() {
        }

        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            return null;
        }

        public String getMethodName() {
            return "reportInetCondition";
        }
    }

    public ConnectivityStub() {
        super(IConnectivityManager.Stub.asInterface, Context.CONNECTIVITY_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReportInetCondition());
        addMethodProxy(new CheckMobileProvisioning());
        if (Build.VERSION.SDK_INT >= 25) {
            addMethodProxy(new IsTetheringSupported());
        }
    }
}
