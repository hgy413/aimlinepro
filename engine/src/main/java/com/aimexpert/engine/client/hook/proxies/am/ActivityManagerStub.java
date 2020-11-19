package com.aimexpert.engine.client.hook.proxies.am;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.IInterface;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.client.hook.annotations.Inject;
import com.aimexpert.engine.client.hook.base.BinderInvocationStub;
import com.aimexpert.engine.client.hook.base.MethodInvocationProxy;
import com.aimexpert.engine.client.hook.base.MethodInvocationStub;
import com.aimexpert.engine.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimexpert.engine.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimexpert.engine.client.hook.base.ResultStaticMethodProxy;
import com.aimexpert.engine.client.hook.base.StaticMethodProxy;
import com.aimexpert.engine.client.ipc.VActivityManager;
import com.aimexpert.engine.helper.compat.BuildCompat;

import java.lang.reflect.Method;

import mirror.android.app.ActivityManagerNative;
import mirror.android.app.ActivityManagerOreo;
import mirror.android.app.IActivityManager;
import mirror.android.os.ServiceManager;
import mirror.android.util.Singleton;

/**
 *
 * @see IActivityManager
 * @see android.app.ActivityManager
 */
//@LogInvocation
@Inject(MethodProxies.class)
public class ActivityManagerStub extends MethodInvocationProxy<MethodInvocationStub<IInterface>> {

    public ActivityManagerStub() {
        super(new MethodInvocationStub<>(ActivityManagerNative.getDefault.call()));
    }

    @Override
    public void inject() {
        if (BuildCompat.isOreo()) {
            //Android Oreo(8.X)
            Object singleton = ActivityManagerOreo.IActivityManagerSingleton.get();
            Singleton.mInstance.set(singleton, getInvocationStub().getProxyInterface());
        } else {
            if (ActivityManagerNative.gDefault.type() == IActivityManager.TYPE) {
                ActivityManagerNative.gDefault.set(getInvocationStub().getProxyInterface());
            } else if (ActivityManagerNative.gDefault.type() == Singleton.TYPE) {
                Object gDefault = ActivityManagerNative.gDefault.get();
                Singleton.mInstance.set(gDefault, getInvocationStub().getProxyInterface());
            }
        }
        BinderInvocationStub hookAMBinder = new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookAMBinder.copyMethodProxies(getInvocationStub());
        ServiceManager.sCache.get().put(Context.ACTIVITY_SERVICE, hookAMBinder);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        if (ACore.get().isVAppProcess()) {
            addMethodProxy(new StaticMethodProxy("setRequestedOrientation") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    try {
                        return super.call(who, method, args);
                    } catch (Throwable e) {
                        e.printStackTrace();
                    }
                    return 0;
                }
            });
            addMethodProxy(new ResultStaticMethodProxy("registerUidObserver", 0));
            addMethodProxy(new ResultStaticMethodProxy("unregisterUidObserver", 0));
            addMethodProxy(new ReplaceLastPkgMethodProxy("getAppStartMode"));
            addMethodProxy(new ResultStaticMethodProxy("updateConfiguration", 0));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("setAppLockedVerifying"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("reportJunkFromApp"));
            addMethodProxy(new StaticMethodProxy("activityResumed") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    IBinder token = (IBinder) args[0];
                    VActivityManager.get().onActivityResumed(token);
                    return super.call(who, method, args);
                }
            });
            addMethodProxy(new StaticMethodProxy("activityDestroyed") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    IBinder token = (IBinder) args[0];
                    VActivityManager.get().onActivityDestroy(token);
                    return super.call(who, method, args);
                }
            });
            addMethodProxy(new StaticMethodProxy("checkUriPermission") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    return PackageManager.PERMISSION_GRANTED;
                }
            });
            addMethodProxy(new StaticMethodProxy("finishActivity") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    IBinder token = (IBinder) args[0];
                    VActivityManager.get().onFinishActivity(token);
                    return super.call(who, method, args);
                }

                @Override
                public boolean isEnable() {
                    return isAppProcess();
                }
            });
            addMethodProxy(new StaticMethodProxy("finishActivityAffinity") {
                @Override
                public Object call(Object who, Method method, Object... args) {
                    IBinder token = (IBinder) args[0];
                    return VActivityManager.get().finishActivityAffinity(getAppUserId(), token);
                }

                @Override
                public boolean isEnable() {
                    return isAppProcess();
                }
            });
        }
    }

    @Override
    public boolean isEnvBad() {
        return ActivityManagerNative.getDefault.call() != getInvocationStub().getProxyInterface();
    }

}
