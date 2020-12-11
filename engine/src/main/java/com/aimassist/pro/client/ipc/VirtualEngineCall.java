package com.aimassist.pro.client.ipc;

import android.os.Bundle;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.helper.utils.VLog;

/**
 *
 */
public class VirtualEngineCall {
    private static final String TAG = "VirtualEngineCall";

    private static String getAuthority() {
        return AAEngine.getConfig().getBinderProviderAuthority();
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
