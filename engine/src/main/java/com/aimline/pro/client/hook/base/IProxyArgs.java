package com.aimline.pro.client.hook.base;

import java.lang.reflect.Method;

public interface IProxyArgs {
    void process(Method method, Object... args);
}
