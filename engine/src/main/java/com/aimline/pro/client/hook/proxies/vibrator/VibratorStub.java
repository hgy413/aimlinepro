package com.aimline.pro.client.hook.proxies.vibrator;

import android.content.Context;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;

import java.lang.reflect.Method;

import mirror.com.android.internal.os.IVibratorManagerService;
import mirror.com.android.internal.os.IVibratorService;

/**
 *
 * @see android.os.Vibrator
 */
public class VibratorStub extends BinderInvocationProxy {

    public VibratorStub() {
        super(IVibratorService.Stub.asInterface, Context.VIBRATOR_SERVICE);
    }

    public VibratorStub(boolean isS) { // 4.1.2
        super(IVibratorManagerService.Stub.asInterface, "vibrator_manager"); // VIBRATOR_MANAGER_SERVICE
    }

    @Override
    protected void onBindMethods() {
        //Samsung  {
        addMethodProxy(new VibrateMethodProxy("vibrateMagnitude"));
        addMethodProxy(new VibrateMethodProxy("vibratePatternMagnitude"));
        // }
        addMethodProxy(new VibrateMethodProxy("vibrate"));
        addMethodProxy(new VibrateMethodProxy("vibratePattern"));
    }

    private final static class VibrateMethodProxy extends ReplaceCallingPkgMethodProxy {

        private VibrateMethodProxy(String name) {
            super(name);
        }

        @Override
        public boolean beforeCall(Object who, Method method, Object... args) {
            if (args[0] instanceof Integer) {
                args[0] = getRealUid();
            }
            return super.beforeCall(who, method, args);
        }
    }
}
