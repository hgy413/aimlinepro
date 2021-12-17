package com.aimline.pro.client.hook.proxies.os;

import android.annotation.TargetApi;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;

import java.lang.reflect.Method;

import mirror.android.os.IDeviceIdentifiersPolicyService;

@TargetApi(29)
public class DeviceIdentifiersPolicyServiceHub extends BinderInvocationProxy {

    public DeviceIdentifiersPolicyServiceHub() {
        super(IDeviceIdentifiersPolicyService.Stub.asInterface, "device_identifiers");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new GetSerialForPackage());
    }

    public static class GetSerialForPackage extends ReplaceCallingPkgMethodProxy {
        public GetSerialForPackage() {
            super("getSerialForPackage");
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                return super.call(who, method, objArr);
            } catch (Throwable ignore) {
                return PClient.get().getDeviceConfig().serial;
            }
        }
    }
}
