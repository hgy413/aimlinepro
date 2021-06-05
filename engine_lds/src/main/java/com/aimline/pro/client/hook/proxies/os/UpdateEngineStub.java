package com.aimline.pro.client.hook.proxies.os;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;

import mirror.android.os.ServiceManager;

public class UpdateEngineStub extends BinderInvocationProxy {
    public UpdateEngineStub() {
        super(new FakeUpdateEngine(), "android.os.UpdateEngineService");
    }

    public void inject() throws Throwable {
        if (ServiceManager.checkService.call("android.os.UpdateEngineService") == null) {
            try {
                super.inject();
            } catch (Throwable ignored) {
                //
            }
        }
    }
}