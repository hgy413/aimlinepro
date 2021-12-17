package com.aimline.pro.client.hook.proxies.os;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;

public class StatsManagerStub extends BinderInvocationProxy {
    public StatsManagerStub() {
        super(new StatsManagerService(), "statsmanager");
    }

    public void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("setDataFetchOperation", null));
        addMethodProxy(new ResultStaticMethodProxy("removeDataFetchOperation", null));
        addMethodProxy(new ResultStaticMethodProxy("removeActiveConfigsChangedOperation", null));
        addMethodProxy(new ResultStaticMethodProxy("setBroadcastSubscriber", null));
        addMethodProxy(new ResultStaticMethodProxy("unsetBroadcastSubscriber", null));
        addMethodProxy(new ResultStaticMethodProxy("setActiveConfigsChangedOperation", new long[0]));
        addMethodProxy(new ResultStaticMethodProxy("getRegisteredExperimentIds", new long[0]));
        addMethodProxy(new ResultStaticMethodProxy("getMetadata", new long[0]));
        addMethodProxy(new ResultStaticMethodProxy("getData", new long[0]));
        addMethodProxy(new ResultStaticMethodProxy("addConfiguration", null));
        addMethodProxy(new ResultStaticMethodProxy("removeConfiguration", null));
        addMethodProxy(new ResultStaticMethodProxy("registerPullAtomCallback", null));
        addMethodProxy(new ResultStaticMethodProxy("unregisterPullAtomCallback", null));
    }
}