package com.aimassist.ae.client.hook.proxies.os;

import android.annotation.TargetApi;

import com.aimassist.ae.client.hook.base.BinderInvocationProxy;
import com.aimassist.ae.client.hook.base.ReplaceCallingPkgMethodProxy;

import mirror.android.os.IDeviceIdentifiersPolicyService;

@TargetApi(29)
public class DeviceIdentifiersPolicyServiceHub extends BinderInvocationProxy {
    public DeviceIdentifiersPolicyServiceHub() {
        super(IDeviceIdentifiersPolicyService.Stub.asInterface, "device_identifiers");
    }

    @Override protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getSerialForPackage"));
    }
}