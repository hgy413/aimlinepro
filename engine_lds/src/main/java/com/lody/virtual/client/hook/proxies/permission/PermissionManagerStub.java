package com.lody.virtual.client.hook.proxies.permission;

import com.lody.virtual.client.hook.base.BinderInvocationProxy;
import com.lody.virtual.client.hook.base.BinderInvocationStub;
import com.lody.virtual.client.hook.base.ResultStaticMethodProxy;

import mirror.android.app.ActivityThread;
import mirror.android.permission.IPermissionManager;

public class PermissionManagerStub extends BinderInvocationProxy {

    public PermissionManagerStub() {
        super(IPermissionManager.Stub.asInterface, "permissionmgr");
    }

    @Override
    public boolean isEnvBad() {
        return getInvocationStub().getProxyInterface() != ActivityThread.sPermissionManager.get();
    }


    @Override
    public void inject() throws Throwable {
        if (ActivityThread.sPermissionManager != null) {
            ActivityThread.sPermissionManager.set(getInvocationStub().getProxyInterface());
        }

        BinderInvocationStub hookBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookBinder.copyMethodProxies(getInvocationStub());
        hookBinder.replaceService("permissionmgr");
    }

    @Override
    protected void onBindMethods() { // lds
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("addOnPermissionsChangeListener", 0));
        addMethodProxy(new ResultStaticMethodProxy("addPermission", true));
    }
}
