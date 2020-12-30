package com.aimassist.pro.client.hook.proxies.appops;

import android.annotation.TargetApi;
import android.app.AppOpsManager;
import android.content.Context;
import android.os.Build;

import com.aimassist.pro.client.core.AAEngine;
import com.aimassist.pro.client.hook.annotations.Inject;
import com.aimassist.pro.client.hook.base.BinderInvocationProxy;
import com.aimassist.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimassist.pro.helper.compat.BuildCompat;

import mirror.com.android.internal.app.IAppOpsService;

/**
 *
 * <p>
 * Fuck the AppOpsService.
 * @see android.app.AppOpsManager
 */
@TargetApi(Build.VERSION_CODES.KITKAT)
@Inject(MethodProxies.class)
public class AppOpsManagerStub extends BinderInvocationProxy {

    public AppOpsManagerStub() {
        super(IAppOpsService.Stub.asInterface, Context.APP_OPS_SERVICE);
    }

    @Override
    public void inject() throws Throwable {
        super.inject();
        if (mirror.android.app.AppOpsManager.mService != null) {
            AppOpsManager appOpsManager = (AppOpsManager) AAEngine.get().getContext().getSystemService(Context.APP_OPS_SERVICE);
            try {
                mirror.android.app.AppOpsManager.mService.set(appOpsManager, getInvocationStub().getProxyInterface());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();

        if (BuildCompat.isR()) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("reportRuntimeAppOpAccessMessageAndGetConfig"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("startWatchingAsyncNoted"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("extractAsyncOps"));
        }
    }

}
