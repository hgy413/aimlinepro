package com.aimline.pro.client.hook.base;

import java.lang.reflect.Method;

public class FallbackResultMethodProxy extends StaticMethodProxy {
    public Object d;

    public FallbackResultMethodProxy(String str, Object obj) {
        super(str);
        this.d = obj;
    }

    public Object call(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            return super.call(obj, method, objArr);
        } catch (Throwable unused) {
            return this.d;
        }
    }
}
