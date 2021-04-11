package com.aimline.pro.client.ipc;

import android.os.Bundle;

import com.aimline.pro.client.core.VirtualCore;
import com.aimline.pro.helper.utils.VLog;


/**
 *
 */
public class VirtualEngineCall { // my
    private static final String TAG = "VirtualEngineCall";

    private static String getAuthority() {
        return VirtualCore.getConfig().getBinderProviderAuthority();
    }

    public static Bundle invoke(Bundle param) {
        try {
            return ProviderCall.callSafely(
                    getAuthority(),
                    "_VA_|_invoke_",
                    null,
                    param
            );
        } catch (Throwable e) {
            VLog.e(TAG, e);
        }
        return null;
    }
}
