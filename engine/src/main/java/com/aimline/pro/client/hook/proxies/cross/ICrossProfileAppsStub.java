package com.aimline.pro.client.hook.proxies.cross;

import android.content.Context;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

import mirror.android.content.pm.ICrossProfileApps;

// 4.0.2
public class ICrossProfileAppsStub extends BinderInvocationProxy {

    public ICrossProfileAppsStub() {
        super(ICrossProfileApps.Stub.asInterface, Context.CROSS_PROFILE_APPS_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceHostPkgMethodProxy("getTargetUserProfiles"));
        addMethodProxy(new ReplaceHostPkgMethodProxy("startActivityAsUser"));
    }


    static class ReplaceHostPkgMethodProxy extends StaticMethodProxy {
        public ReplaceHostPkgMethodProxy(String name) {
            super(name);
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOf(args, String.class, 0);
            if (index >= 0) {
                args[index] = PCore.get().getHostPkg();
            }
            return super.call(who, method, args);
        }
    }
}
