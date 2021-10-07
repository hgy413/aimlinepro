package com.aimline.pro.client.hook.proxies.bluetooth;

import android.os.Build;
import android.text.TextUtils;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.helper.utils.marks.FakeDeviceMark;
import com.aimline.pro.remote.VDeviceConfig;

import java.lang.reflect.Method;

import mirror.android.bluetooth.IBluetooth;

import static android.os.Build.VERSION_CODES.JELLY_BEAN_MR1;

/**
 * @see android.bluetooth.BluetoothManager
 */
public class BluetoothStub extends BinderInvocationProxy {
    private final static String SERVER_NAME = Build.VERSION.SDK_INT >= JELLY_BEAN_MR1 ?
            "bluetooth_manager" : "bluetooth";

    public BluetoothStub() {
        super(IBluetooth.Stub.asInterface, SERVER_NAME);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        // 4.0.2
        addMethodProxy(new GetAddress());
        addMethodProxy(new ReplaceLastPkgMethodProxy("enable"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("disable"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("enableNoAutoConnect"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("updateBleAppCount"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("enableBle"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("disableBle"));
    }

    @FakeDeviceMark("fake MAC")
    private static class GetAddress extends ReplaceLastPkgMethodProxy {
        public GetAddress() {
            super("getAddress");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            VDeviceConfig config = getDeviceConfig();
            if (config.enable) {
                String mac = getDeviceConfig().bluetoothMac;
                if (!TextUtils.isEmpty(mac)) {
                    return mac;
                }
            }
            return super.call(who, method, args);
        }
    }
}
