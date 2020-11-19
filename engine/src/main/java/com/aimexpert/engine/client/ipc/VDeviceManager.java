package com.aimexpert.engine.client.ipc;

import android.os.RemoteException;

import com.aimexpert.engine.client.env.VirtualRuntime;
import com.aimexpert.engine.helper.utils.IInterfaceUtils;
import com.aimexpert.engine.helper.utils.Reflect;
import com.aimexpert.engine.helper.utils.ReflectException;
import com.aimexpert.engine.remote.VDeviceConfig;
import com.aimexpert.engine.server.interfaces.IDeviceManager;

import java.util.Map;

import mirror.android.os.Build;

/**
 *
 */

public class VDeviceManager {

    private static final VDeviceManager sInstance = new VDeviceManager();

    public static VDeviceManager get() {
        return sInstance;
    }

    private IDeviceManager mService;

    public IDeviceManager getService() {
        if (!IInterfaceUtils.isAlive(mService)) {
            synchronized (this) {
                Object binder = getRemoteInterface();
                mService = LocalProxyUtils.genProxy(IDeviceManager.class, binder);
            }
        }
        return mService;
    }

    private Object getRemoteInterface() {
        return IDeviceManager.Stub
                .asInterface(ServiceManagerNative.getService(ServiceManagerNative.DEVICE));
    }


    public VDeviceConfig getDeviceConfig(int userId) {
        try {
            return getService().getDeviceConfig(userId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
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
        } catch (Exception e) {
            return VirtualRuntime.crash(e, false);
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
