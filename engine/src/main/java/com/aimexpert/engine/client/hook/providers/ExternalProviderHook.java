package com.aimexpert.engine.client.hook.providers;

import com.aimexpert.engine.client.core.ACore;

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
            if (ACore.get().isAppInstalled(pkg)) {
                args[0] = ACore.get().getHostPkg();
            }
        }
    }
}
