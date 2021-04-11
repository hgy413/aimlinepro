package com.aimline.pro.os;

import android.os.Binder;

import com.aimline.pro.client.ipc.VActivityManager;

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
     * @see VUserHandle#getCallingUserHandle
     * @deprecated
     */
    public static VUserHandle getCallingUserHandle() {
        return VUserHandle.getCallingUserHandle();
    }
}
