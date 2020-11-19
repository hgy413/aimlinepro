package com.aimexpert.engine.client.hook.proxies.task;

import android.annotation.TargetApi;

import com.aimexpert.engine.client.hook.annotations.Inject;
import com.aimexpert.engine.client.hook.base.BinderInvocationProxy;

import mirror.android.app.IActivityTaskManager;

@TargetApi(29)
@Inject(MethodProxies.class)
public class ActivityTaskManagerStub extends BinderInvocationProxy {

    public ActivityTaskManagerStub() {
        super(IActivityTaskManager.Stub.asInterface, "activity_task");
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
    }
}
