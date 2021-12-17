package com.aimline.pro.client.hook.base;

import java.lang.reflect.Method;

public class FallbackReplaceLastUserIdMethodProxy extends ReplaceLastUidMethodProxy {
    public Object d;

    public FallbackReplaceLastUserIdMethodProxy(String str, Object obj) {
        super(str);
        this.d = obj;
    }

    public Object call(Object obj, Method method, Object... objArr) throws Throwable {
        try {
            return super.call(obj, method, objArr);
        } catch (Exception unused) {
            return this.d;
        }
    }
}
