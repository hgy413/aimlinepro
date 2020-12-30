package com.aimassist.pro.client.hook.proxies.mount;

import android.content.Context;
import android.os.Build;
import android.os.IInterface;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.hook.annotations.Inject;
import com.aimassist.pro.client.hook.base.BinderInvocationProxy;
import com.aimassist.pro.helper.compat.BuildCompat;
import com.aimassist.pro.helper.utils.Reflect;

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
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                new Reflect(AAEngine.get().getContext().getSystemService(Context.STORAGE_SERVICE)).set("sStorageManager", getInvocationStub().getProxyInterface());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static RefStaticMethod<IInterface> getInterfaceMethod() {
        if (BuildCompat.isOreo()) {
            return IStorageManager.Stub.asInterface;
        } else {
            return IMountService.Stub.asInterface;
        }
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
    }
}
