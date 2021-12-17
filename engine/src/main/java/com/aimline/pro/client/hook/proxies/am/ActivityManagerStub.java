package com.aimline.pro.client.hook.proxies.am;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.IBinder;
import android.os.IInterface;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.ad.AdProxyManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.ProxyFCPUriCompat;
import com.aimline.pro.helper.utils.ArrayUtils;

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
        if (PCore.get().isVAppProcess()) {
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
                    if (!AdProxyManager.get().isInited()) { // 4.0.2
                        PCore.get().sendBroadcast(getHostPkg() + ".app.FINISH_ACTIVITY", "resume_activity_pkg_name", PClient.get().getCurrentPackage());
                    }
                    IBinder token = (IBinder) args[0];
                    VActivityManager.get().onFinishActivity(token);
                    // 4.0.2
                    int index = ArrayUtils.indexOfLast(args, Intent.class, 0);
                    if (index > 0) {
                        Intent intent = ProxyFCPUriCompat.get().fakeFileUri(((Intent) args[index]));
                        if (intent != null) {
                            args[index] = intent;
                        }
                    }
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
