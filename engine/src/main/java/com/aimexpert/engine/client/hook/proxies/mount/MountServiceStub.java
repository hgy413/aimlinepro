package com.aimexpert.engine.client.hook.proxies.mount;

import android.os.IInterface;

import com.aimexpert.engine.client.hook.annotations.Inject;
import com.aimexpert.engine.client.hook.base.BinderInvocationProxy;
import com.aimexpert.engine.helper.compat.BuildCompat;

import mirror.RefStaticMethod;
import mirror.android.os.mount.IMountService;
import mirror.android.os.storage.IStorageManager;

/**
 *
 */
@Inject(MethodProxies.class)
public class MountServiceStub extends BinderInvocationProxy {

    public MountServiceStub() {
        super(getInterfaceMethod(), "mount");
    }

    private static RefStaticMethod<IInterface> getInterfaceMethod() {
        if (BuildCompat.isOreo()) {
            return IStorageManager.Stub.asInterface;
        } else {
            return IMountService.Stub.asInterface;
        }
    }
}
