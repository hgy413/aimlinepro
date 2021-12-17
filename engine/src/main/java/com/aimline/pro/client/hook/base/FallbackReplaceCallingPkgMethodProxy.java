package com.aimline.pro.client.hook.base;

import java.lang.reflect.Method;

public class FallbackReplaceCallingPkgMethodProxy extends ReplaceCallingPkgMethodProxy {
    public Object defaultValue;

    public FallbackReplaceCallingPkgMethodProxy(String name, Object defaultValue) {
        super(name);
        this.defaultValue = defaultValue;
    }

    @Override
    public Object call(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            return super.call(obj, method, objArr);
        } catch (Exception unused) {
            return this.defaultValue;
        }
    }
}
