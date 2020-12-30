package com.aimassist.pro.client.hook.proxies.connectivity;

import android.content.Context;

import com.aimassist.pro.client.hook.base.BinderInvocationProxy;
import com.aimassist.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimassist.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimassist.pro.helper.compat.BuildCompat;

import mirror.android.net.IConnectivityManager;

/**
 * @author legency
 * @see android.net.ConnectivityManager
 */
public class ConnectivityStub extends BinderInvocationProxy {

    public ConnectivityStub() {
        super(IConnectivityManager.Stub.asInterface, Context.CONNECTIVITY_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("isTetheringSupported", true));
        if (BuildCompat.isR()) {
            addMethodProxy(new ReplaceLastPkgMethodProxy("getNetworkCapabilities"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("listenForNetwork"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("requestNetwork"));
        }
    }
}
