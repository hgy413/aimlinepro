package com.aimline.pro.helper.utils;

import android.os.IInterface;

import com.aimline.pro.client.core.PCore;

public class IInterfaceUtils {
    public static boolean isAlive(IInterface binder) {
        if (binder == null) {
            return false;
        }
        return PCore.get().isMainProcess() ? binder.asBinder().pingBinder() : binder.asBinder().isBinderAlive(); // lds
    }
}