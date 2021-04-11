package com.lody.virtual.client.hook.base;

import java.lang.reflect.Method;

/**
 *
 */

// lds
public class EmptyStaticMethodProxy extends StaticMethodProxy {


	public EmptyStaticMethodProxy(String name) {
		super(name);
	}

	@Override
	public Object call(Object who, Method method, Object... args) throws Throwable {
		return null;
	}
}
