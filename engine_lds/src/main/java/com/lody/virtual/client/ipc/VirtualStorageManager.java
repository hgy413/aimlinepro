package com.lody.virtual.client.ipc;


import android.os.IInterface;
import android.os.RemoteException;

import com.lody.virtual.client.env.VirtualRuntime;
import com.lody.virtual.server.interfaces.IVirtualStorageService;

/**
 *
 */

public class VirtualStorageManager extends BaseVManager<IVirtualStorageService> {

    private static final VirtualStorageManager sInstance = new VirtualStorageManager();

    public static VirtualStorageManager get() {
        return sInstance;
    }

    @Override
    public String getBinderName() {
        return ServiceManagerNative.VS;
    }

    @Override
    public IInterface getStubInterface() { // lds
        return IVirtualStorageService.Stub
                .asInterface(asBinder());
    }

    public String getVirtualStorage(String packageName, int userId) {
        try {
            return getService().getVirtualStorage(packageName, userId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void setVirtualStorageState(String packageName, int userId, boolean enable) {
        try {
            getService().setVirtualStorageState(packageName, userId, enable);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }

    public boolean isVirtualStorageEnable(String packageName, int userId) {
        try {
            return getService().isVirtualStorageEnable(packageName, userId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void setVirtualStorage(String packageName, int userId, String vsPath) {
        try {
            getService().setVirtualStorage(packageName, userId, vsPath);
        } catch (RemoteException e) {
            VirtualRuntime.crash(e);
        }
    }
}
