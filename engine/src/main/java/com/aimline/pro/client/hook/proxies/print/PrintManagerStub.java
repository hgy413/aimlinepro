package com.aimline.pro.client.hook.proxies.print;

import android.content.Context;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

import mirror.android.print.IPrintManager;

// 4.0.2
public class PrintManagerStub extends BinderInvocationProxy {

    public PrintManagerStub() {
        super(IPrintManager.Stub.TYPE, Context.PRINT_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();

        addMethodProxy(new Print());
        addMethodProxy(new ReplaceRealUidMethodProxy("getPrintJobInfos"));
        addMethodProxy(new ReplaceRealUidMethodProxy("getPrintJobInfo"));
        addMethodProxy(new ReplaceRealUidMethodProxy("cancelPrintJob"));
        addMethodProxy(new ReplaceRealUidMethodProxy("restartPrintJob"));
        addMethodProxy(new ReplaceRealUidMethodProxy("addPrintJobStateChangeListener"));
    }

    static class Print extends MethodProxy {
        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOfFirst(args, Integer.class);
            if (index >= 0) {
                args[index] = getRealUid();
            }

            int v0_1 = ArrayUtils.indexOfLast(args, String.class);
            if (v0_1 >= 0) {
                args[v0_1] = PCore.get().getHostPkg();
            }

            return super.call(who, method, args);
        }

        @Override
        public String getMethodName() {
            return "print";
        }
    }

    static class ReplaceRealUidMethodProxy extends StaticMethodProxy {
        public ReplaceRealUidMethodProxy(String name) {
            super(name);
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOfFirst(args, Integer.class);
            if (index >= 0) {
                args[index] = getRealUid();
            }
            return super.call(who, method, args);
        }
    }
}
