package com.aimexpert.engine.client.ipc;

import android.os.Bundle;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.helper.utils.VLog;

/**
 *
 */
public class VirtualEngineCall {
    private static final String TAG = "VirtualEngineCall";

    private static String getAuthority() {
        return ACore.getConfig().getBinderProviderAuthority();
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
