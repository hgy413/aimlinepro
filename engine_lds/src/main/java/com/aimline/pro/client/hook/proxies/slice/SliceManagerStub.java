package com.aimline.pro.client.hook.proxies.slice;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastUidMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;

import mirror.android.app.slice.ISliceManager;

public class SliceManagerStub extends BinderInvocationProxy {
    public SliceManagerStub() {
        super(ISliceManager.Stub.asInterface, "slice");
    }

    public void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("pinSlice"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("unpinSlice"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("hasSliceAccess"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getPinnedSlices"));
        addMethodProxy(new ReplaceLastUidMethodProxy("getBackupPayload"));
        addMethodProxy(new ReplaceLastUidMethodProxy("applyRestore"));
        addMethodProxy(new ResultStaticMethodProxy("checkSlicePermission", 0));
        addMethodProxy(new ResultStaticMethodProxy("grantSlicePermission", null));
        addMethodProxy(new ResultStaticMethodProxy("revokeSlicePermission", null));
        addMethodProxy(new ResultStaticMethodProxy("grantPermissionFromUser", null));
    }
}