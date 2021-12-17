package com.aimline.pro.client.hook.proxies.task;

import android.annotation.TargetApi;
import android.content.Intent;
import android.os.IBinder;
import android.os.IInterface;

import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.annotations.LogInvocation;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.hook.proxies.am.ActivityClientStub;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.ProxyFCPUriCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.VLog;

import java.lang.reflect.Method;

import mirror.android.app.IActivityTaskManager;

//
// Created by Swift Gan on 2019/3/18.
//

//Android Q Task Manager
@Inject(MethodProxies.class)
@LogInvocation
@TargetApi(29)
public class ActivityTaskManagerStub extends BinderInvocationProxy {

    public ActivityTaskManagerStub() {
        super(IActivityTaskManager.Stub.asInterface, "activity_task");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
		// lds
        addMethodProxy(new StaticMethodProxy("activityDestroyed") { 
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                IBinder token = (IBinder) args[0];
                VActivityManager.get().onActivityDestroy(token);
                return super.call(who, method, args);
            }
        });
        addMethodProxy(new StaticMethodProxy("activityResumed") {
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                IBinder token = (IBinder) args[0];
                VActivityManager.get().onActivityResumed(token);
                return super.call(who, method, args);
            }
        });
        addMethodProxy(new StaticMethodProxy("finishActivity") {
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                IBinder token = (IBinder) args[0];
                VActivityManager.get().onFinishActivity(token);
                int index = ArrayUtils.indexOfLast(args, Intent.class, 0);
                if (index > 0) { // 4.0.2
                    Intent v2 = ProxyFCPUriCompat.get().fakeFileUri(((Intent) args[index]));
                    if (v2 != null) {
                        args[index] = v2;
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
        addMethodProxy(new StaticMethodProxy("requestAutofillData"));

        addMethodProxy(new GetActivityClientController()); // 4.1.2
    }

    static class GetActivityClientController extends MethodProxy { // 4.1.2
        @Override
        public String getMethodName() {
            return "getActivityClientController";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if ((result instanceof IInterface)) {
                VLog.d("VATM", "getActivityClientController " + result);
                try {
                    ActivityClientStub curStub = ActivityClientStub.getInstance();
                    if (curStub == null) {
                        ActivityClientStub stub = ActivityClientStub.getInstance(((IInterface) result));
                        stub.inject();
                        return stub.getInvocationStub().getProxyInterface();
                    }

                    if (curStub.getInvocationStub().getBaseInterface() == result) {
                        return curStub.getInvocationStub().getProxyInterface();
                    }
                }
                catch(Throwable unused_ex) {
                    return super.afterCall(who, method, args, result);
                }
            }
            return super.afterCall(who, method, args, result);
        }
    }
}
