package com.lody.virtual.client.hook.proxies.sem;

import com.lody.virtual.client.hook.base.BinderInvocationProxy;
import com.lody.virtual.client.hook.base.ReplaceLastPkgMethodProxy;

import mirror.android.sec.clipboard.IClipboardService;

public class SemClipboardStub extends BinderInvocationProxy {
    public SemClipboardStub() {
        super(IClipboardService.Stub.asInterface, "semclipboard");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceLastPkgMethodProxy("getClipData"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("setClipData"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getClip"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getClips"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("updateClip"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("removeClip"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("addClip"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("removeAll"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("pasteClip"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("addUserChangedListener"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("addClipboardEventListener"));
    }
}
