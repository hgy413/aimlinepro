package com.aimexpert.engine.client.hook.proxies.dropbox;

import android.content.Context;
import android.os.DropBoxManager;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.hook.base.BinderInvocationProxy;
import com.aimexpert.engine.client.hook.base.ResultStaticMethodProxy;

import mirror.com.android.internal.os.IDropBoxManagerService;

/**
 *
 */
public class DropBoxManagerStub extends BinderInvocationProxy {
    public DropBoxManagerStub() {
        super(IDropBoxManagerService.Stub.asInterface, Context.DROPBOX_SERVICE);
    }

    @Override
    public void inject() throws Throwable {
        super.inject();
        DropBoxManager dm = (DropBoxManager) ACore.get().getContext().getSystemService(Context.DROPBOX_SERVICE);
        try {
            mirror.android.os.DropBoxManager.mService.set(dm, getInvocationStub().getProxyInterface());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("getNextEntry", null));
    }
}
