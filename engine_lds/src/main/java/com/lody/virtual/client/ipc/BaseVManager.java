package com.lody.virtual.client.ipc;

import android.os.IBinder;
import android.os.IInterface;
import android.os.RemoteException;

import com.lody.virtual.helper.utils.IInterfaceUtils;

// lds
public abstract class BaseVManager<T extends IInterface> {
    protected T obj;

    public abstract String getBinderName();
    public abstract IInterface getStubInterface();

    public IBinder asBinder() {
        return ServiceManagerNative.getService(getBinderName());
    }

    public T getService() {
        if (!IInterfaceUtils.isAlive(obj)) {
            synchronized (this) {
                obj = (T) getStubInterface();
                if (obj != null) {
                    try {
                        obj.asBinder().linkToDeath(new IBinder.DeathRecipient() {
                            @Override
                            public void binderDied() {
                                if (obj != null) {
                                    obj.asBinder().unlinkToDeath(this, 0);
                                    obj = null;
                                }
                            }
                        }, 0);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return obj;
    }
}
