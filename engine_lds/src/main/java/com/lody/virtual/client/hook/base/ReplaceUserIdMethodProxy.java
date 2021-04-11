package com.lody.virtual.client.hook.base;

import java.lang.reflect.Method;

public class ReplaceUserIdMethodProxy extends StaticMethodProxy { // lds
    public ReplaceUserIdMethodProxy(String name) {
        super(name);
    }

    @Override
    public boolean beforeCall(Object who, Method method, Object... args) {
        MethodProxy.replacUserId(args);
        return super.beforeCall(who, method, args);
    }
}
