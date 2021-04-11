package com.aimline.pro.client.hook.proxies.permission;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;

import mirror.android.app.IUriGrantsManager;

public final class UriGrantsManagerStub extends BinderInvocationProxy {
    public UriGrantsManagerStub() {
        super(IUriGrantsManager.Stub.asInterface,"uri_grants");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getUriPermissions"));
    }
}