package com.aimline.pro.client.hook.proxies.dropbox;

import android.content.Context;
import android.os.DropBoxManager;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;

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
        DropBoxManager dm = (DropBoxManager) PCore.get().getContext().getSystemService(Context.DROPBOX_SERVICE);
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
        addMethodProxy(new ResultStaticMethodProxy("getNextEntryWithAttribution", null)); // 4.1.2
    }
}
