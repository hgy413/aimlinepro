package com.aimline.pro.helper.utils;

import android.os.IInterface;

import com.aimline.pro.client.core.VirtualCore;

public class IInterfaceUtils {
    public static boolean isAlive(IInterface binder) {
        if (binder == null) {
            return false;
        }
        return VirtualCore.get().isMainProcess() ? binder.asBinder().pingBinder() : binder.asBinder().isBinderAlive(); // lds
    }
}