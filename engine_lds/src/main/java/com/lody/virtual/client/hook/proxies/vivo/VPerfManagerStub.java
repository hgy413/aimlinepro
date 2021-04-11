package com.lody.virtual.client.hook.proxies.vivo;


import com.lody.virtual.client.hook.base.BinderInvocationProxy;
import com.lody.virtual.client.hook.base.BinderInvocationStub;
import com.lody.virtual.client.hook.base.StaticMethodProxy;
import com.lody.virtual.feature.Features;
import com.lody.virtual.helper.utils.VLog;

import java.lang.reflect.Method;

import mirror.RefStaticObject;
import mirror.com.vivo.framework.vperf.IVivoPerfManager;
import mirror.com.vivo.framework.vperf.VPerformance;


public class VPerfManagerStub extends BinderInvocationProxy {
    public VPerfManagerStub() {
        super(IVivoPerfManager.Stub.asInterface, "vendor.vivoperfservice");
    }

    @Override
    public boolean isEnvBad() {
        return getInvocationStub().getProxyInterface() != VPerformance.sPerfService.get();
    }

    @Override
    public void inject() throws Throwable {
        RefStaticObject sPerfService = VPerformance.sPerfService;
        if(sPerfService != null) {
            sPerfService.set(null);
        }
        BinderInvocationStub hookBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookBinder.copyMethodProxies(getInvocationStub());
        hookBinder.replaceService("vendor.vivoperfservice");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new StaticMethodProxy("perfUXEngine_events") {
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                if (Features.mLog) {
                    VLog.i("VPerfManagerStub", "perfUXEngine_events");
                }
                return super.call(who, method, args);
            }
        });
    }
}
