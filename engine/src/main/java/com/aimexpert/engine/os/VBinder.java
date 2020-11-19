package com.aimexpert.engine.os;

import android.os.Binder;

import com.aimexpert.engine.client.ipc.VActivityManager;

/**
 *
 */

public class VBinder {

    public static int getCallingUid() {
        return VActivityManager.get().getUidByPid(Binder.getCallingPid());
    }

    public static int getBaseCallingUid() {
        return VUserHandle.getAppId(getCallingUid());
    }

    public static int getCallingPid() {
        return Binder.getCallingPid();
    }

    /**
     * @see com.aimexpert.engine.os.VUserHandle#getCallingUserHandle
     * @deprecated
     */
    public static VUserHandle getCallingUserHandle() {
        return VUserHandle.getCallingUserHandle();
    }
}
