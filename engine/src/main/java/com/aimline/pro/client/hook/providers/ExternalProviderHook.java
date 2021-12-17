package com.aimline.pro.client.hook.providers;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

import mirror.android.content.AttributionSource;

/**
 *
 */

public class ExternalProviderHook extends ProviderHook {

    public ExternalProviderHook(Object base) {
        super(base);
    }

    @Override
    protected void processArgs(Method method, Object... args) {
        if (args != null && args.length > 0 && args[0] instanceof String) {
            String pkg = (String) args[0];
            if (PCore.get().isAppInstalled(pkg)) {
                args[0] = PCore.get().getHostPkg();
            }
        }
        if (BuildCompat.isS()) { // 4.1.2
            int index = ArrayUtils.indexOfLast(args, AttributionSource.TYPE, 0);
            if (index >= 0) {
                Object v0 = ((ProviderHook) this).getParceMapObj(args[index], ProviderHook.myUid());
                if (v0 != null) {
                    args[index] = v0;
                }
            }
        }
    }
}
