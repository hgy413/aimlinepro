package com.aimexpert.engine.server.interfaces;

import android.os.RemoteException;
import java.util.List;
import com.aimexpert.engine.remote.VDeviceConfig;

/**
 *
 */
interface IDeviceManager{

    VDeviceConfig getDeviceConfig(int userId);

    void updateDeviceConfig(int userId,in  VDeviceConfig config);

    boolean isEnable(int userId);

    void setEnable(int userId, boolean enable);

}
