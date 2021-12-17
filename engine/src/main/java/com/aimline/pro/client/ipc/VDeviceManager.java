package com.aimline.pro.client.ipc;

import android.os.IInterface;
import android.os.RemoteException;

import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.helper.utils.ReflectException;
import com.aimline.pro.remote.VDeviceConfig;
import com.aimline.pro.server.interfaces.IDeviceManager;

import java.util.Map;

import mirror.android.os.Build;

/**
 *
 */

public class VDeviceManager extends BaseVManager<IDeviceManager>  {

    private static final VDeviceManager sInstance = new VDeviceManager();

    public static VDeviceManager get() {
        return sInstance;
    }

    @Override
    public String getBinderName() {
        return ServiceManagerNative.DEVICE;
    }

    @Override
    public IInterface getStubInterface() { // lds
        return IDeviceManager.Stub
                .asInterface(asBinder());
    }

    public VDeviceConfig getDeviceConfig(int userId) {
        try {
            return getService().getDeviceConfig(userId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void updateDeviceConfig(int userId, VDeviceConfig config) {
        try {
            getService().updateDeviceConfig(userId, config);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public boolean isEnable(int userId) {
        try {
            return getService().isEnable(userId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void setEnable(int userId, boolean enable) {
        try {
            getService().setEnable(userId, enable);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public void applyBuildProp(VDeviceConfig config) {
        VDeviceConfig tempCfg = VDeviceManager.get().getDeviceConfig(-1);
        if (tempCfg != null && !tempCfg.buildProp.isEmpty()) { // 4.1.2
            config = tempCfg;
        }

        for (Map.Entry<String, String> entry : config.buildProp.entrySet()) {
            try {
                Reflect.on(Build.TYPE).set(entry.getKey(), entry.getValue());
            } catch (ReflectException e) {
                e.printStackTrace();
            }
        }
        if (config.serial != null) {
            Reflect.on(Build.TYPE).set("SERIAL", config.serial);
        }
    }
}
