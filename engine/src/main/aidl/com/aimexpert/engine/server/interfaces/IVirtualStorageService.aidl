package com.aimexpert.engine.server.interfaces;

import android.os.RemoteException;

/**
 *
 */
interface IVirtualStorageService{

    void setVirtualStorage(String packageName, int userId, String vsPath);

    String getVirtualStorage(String packageName, int userId);

    void setVirtualStorageState(String packageName, int userId, boolean enable);

    boolean isVirtualStorageEnable(String packageName, int userId);
}
