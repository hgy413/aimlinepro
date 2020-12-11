package com.aimassist.pro.client.hook.proxies.input;

import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.hook.base.BinderInvocationProxy;
import com.aimassist.pro.client.hook.annotations.Inject;

import mirror.com.android.internal.view.inputmethod.InputMethodManager;

/**
 *
 */
@Inject(MethodProxies.class)
@TargetApi(Build.VERSION_CODES.JELLY_BEAN)

public class InputMethodManagerStub extends BinderInvocationProxy {

	public InputMethodManagerStub() {
		super(
				InputMethodManager.mService.get(
						AAEngine.get().getContext().getSystemService(Context.INPUT_METHOD_SERVICE)),
				Context.INPUT_METHOD_SERVICE);
	}

	@Override
	public void inject() throws Throwable {
		Object inputMethodManager = getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		InputMethodManager.mService.set(inputMethodManager, getInvocationStub().getProxyInterface());
		getInvocationStub().replaceService(Context.INPUT_METHOD_SERVICE);
	}


	@Override
	public boolean isEnvBad() {
		Object inputMethodManager = getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
		return InputMethodManager
				.mService.get(inputMethodManager) != getInvocationStub().getBaseInterface();
	}

}