package com.aimline.pro.client.hook.proxies.appops;

import android.annotation.TargetApi;
import android.app.AppOpsManager;
import android.content.Context;
import android.os.Build;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;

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
            AppOpsManager appOpsManager = (AppOpsManager) PCore.get().getContext().getSystemService(Context.APP_OPS_SERVICE);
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
        addMethodProxy(new ReplaceCallingPkgMethodProxy("startWatchingAsyncNoted"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("stopWatchingAsyncNoted"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("extractAsyncOps"));
        addMethodProxy(new ResultStaticMethodProxy("collectNoteOpCallsForValidation", null));
    }

}
