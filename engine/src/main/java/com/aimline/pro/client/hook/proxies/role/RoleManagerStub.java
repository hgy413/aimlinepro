package com.aimline.pro.client.hook.proxies.role;

import android.content.Context;


import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;

import mirror.android.app.role.IRoleManager;

// 4.0.2
public class RoleManagerStub extends BinderInvocationProxy {

    public RoleManagerStub() {
        super(IRoleManager.Stub.asInterface, Context.ROLE_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceLastPkgMethodProxy("isRoleHeld"));
    }
}
