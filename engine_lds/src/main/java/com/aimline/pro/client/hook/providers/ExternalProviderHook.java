package com.aimline.pro.client.hook.providers;

import com.aimline.pro.client.core.PCore;

import java.lang.reflect.Method;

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
    }
}
