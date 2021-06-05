package com.aimline.pro.client.hook.proxies.pref;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.feature.Features;
import com.aimline.pro.helper.utils.VLog;

import java.lang.reflect.Method;

import mirror.RefStaticObject;
import mirror.com.qualcomm.qti.IPerfManager;
import mirror.com.qualcomm.qti.Performance;

// lds
public class PerfManagerStub extends BinderInvocationProxy {

    public PerfManagerStub() {
        super(IPerfManager.Stub.asInterface, "vendor.perfservice");
    }

    @Override
    public boolean isEnvBad() {
        return getInvocationStub().getProxyInterface() != Performance.sPerfService.get();
    }

    @Override
    public void inject() throws Throwable {
        RefStaticObject sPerfService = Performance.sPerfService;
        if (sPerfService != null) {
            sPerfService.set(null);
        }
        BinderInvocationStub hookBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookBinder.copyMethodProxies(getInvocationStub());
        hookBinder.replaceService("vendor.perfservice");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new StaticMethodProxy("perfUXEngine_events") {
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                if (Features.mLog) {
                    VLog.i("PerfManagerStub", "perfUXEngine_events");
                }
                return super.call(who, method, args);
            }
        });
    }
}
