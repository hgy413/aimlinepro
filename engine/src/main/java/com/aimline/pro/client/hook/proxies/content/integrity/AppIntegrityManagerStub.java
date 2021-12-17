package com.aimline.pro.client.hook.proxies.content.integrity;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.helper.compat.ParceledListSliceCompat;

import java.util.ArrayList;

public class AppIntegrityManagerStub extends BinderInvocationProxy {
    public AppIntegrityManagerStub() {
        super(new AppIntegrityManager(), "app_integrity");
    }

    public void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("updateRuleSet", null));
        addMethodProxy(new ResultStaticMethodProxy("getCurrentRuleSetVersion", ""));
        addMethodProxy(new ResultStaticMethodProxy("getCurrentRuleSetProvider", ""));
        addMethodProxy(new ResultStaticMethodProxy("getCurrentRules", ParceledListSliceCompat.create(new ArrayList())));
        addMethodProxy(new ResultStaticMethodProxy("getWhitelistedRuleProviders", new ArrayList()));
    }
}
