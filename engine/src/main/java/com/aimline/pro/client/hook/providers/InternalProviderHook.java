package com.aimline.pro.client.hook.providers;

import com.aimline.pro.client.PClient;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.os.VUserHandle;

import java.lang.reflect.Method;

import mirror.android.content.AttributionSource;

/**
 *
 */

public class InternalProviderHook extends ProviderHook {

    public InternalProviderHook(Object base, boolean isInternal) {
        super(base, isInternal);
    }

    @Override
    protected void processArgs(Method method, Object... args) {
        if (BuildCompat.isS()) { // 4.1.2
            int v3 = ArrayUtils.indexOfLast(args, AttributionSource.TYPE, 0);
            if (v3 >= 0) {
                Object v0 = ((ProviderHook) this).getParceMapObj(args[v3], VUserHandle.getAppId(PClient.get().getVUid()));
                if (v0 != null) {
                    args[v3] = v0;
                }
            }
        }
    }
}
