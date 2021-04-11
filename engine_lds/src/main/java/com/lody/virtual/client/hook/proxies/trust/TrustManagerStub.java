package com.lody.virtual.client.hook.proxies.trust;

import com.lody.virtual.client.hook.base.BinderInvocationProxy;
import com.lody.virtual.client.hook.base.ReplaceUserIdMethodProxy;

import mirror.android.app.trust.ITrustManager;

// lds
public class TrustManagerStub extends BinderInvocationProxy {
    public TrustManagerStub() {
        super(ITrustManager.Stub.asInterface, "trust");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceUserIdMethodProxy("isDeviceLocked"));
        addMethodProxy(new ReplaceUserIdMethodProxy("isTrustUsuallyManaged"));
        addMethodProxy(new ReplaceUserIdMethodProxy("isDeviceSecure"));
        addMethodProxy(new ReplaceUserIdMethodProxy("setDeviceLockedForUser"));
        addMethodProxy(new ReplaceUserIdMethodProxy("reportUnlockAttempt"));
        addMethodProxy(new ReplaceUserIdMethodProxy("reportEnabledTrustAgentsChanged"));
    }
}
