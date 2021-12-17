package com.aimline.pro.client.hook.proxies.am;

import android.os.IInterface;

import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.annotations.LogInvocation;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.helper.utils.VLog;

import java.lang.reflect.Proxy;

import mirror.android.app.ActivityClient;

@Inject(MethodProxies.class)
@LogInvocation
public class ActivityClientStub extends MethodInvocationProxy<MethodInvocationStub<IInterface>> {

    private static final String TAG = "VACC";
    private static ActivityClientStub sInstance;

    public ActivityClientStub() {
        super(new MethodInvocationStub(ActivityClient.ActivityClientControllerSingleton.mKnownInstance(ActivityClient.INTERFACE_SINGLETON())));
    }

    public ActivityClientStub(IInterface in) {
        super(new MethodInvocationStub(in));
    }

    public static ActivityClientStub getInstance(IInterface in) {
        if (sInstance == null) {
            sInstance = new ActivityClientStub(in);
        }

        return sInstance;
    }

    @Override
    public void inject() throws Throwable {
        IInterface in = getInvocationStub().getProxyInterface();
        if (in != null) {
            ActivityClient.setmKnownInstance(in);
        }
        IInterface unIn = ActivityClient.getmKnownInstance();
        VLog.e(TAG, "inject " + unIn + ", isProxy " + Proxy.isProxyClass(unIn.getClass()));
        BinderInvocationStub hookAMBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookAMBinder.copyMethodProxies(getInvocationStub());
    }

    @Override
    public boolean isEnvBad() {
        IInterface unIn = ActivityClient.getmKnownInstance();
        return unIn == null ? false : getInvocationStub().getProxyInterface() != unIn;
    }

    public static ActivityClientStub getInstance() {
        return sInstance;
    }
}
