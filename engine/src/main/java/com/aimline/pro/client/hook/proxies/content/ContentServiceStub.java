package com.aimline.pro.client.hook.proxies.content;

import android.accounts.Account;
import android.content.SyncRequest;

import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.ipc.VAccountManager;
import com.aimline.pro.client.ipc.VContentManager;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;

import mirror.android.content.ContentResolver;
import mirror.android.content.IContentService;

/**
 *
 * @see IContentService
 */
//@LogInvocation(LogInvocation.Condition.ALWAYS)
@Inject(MethodProxies.class)
public class ContentServiceStub extends BinderInvocationProxy {
    private static final String TAG = ContentServiceStub.class.getSimpleName();

    public ContentServiceStub() {
        super(IContentService.Stub.asInterface, "content");
    }

    @Override
    public void inject() throws Throwable {
        super.inject();
        ContentResolver.sContentService.set(getInvocationStub().getProxyInterface());
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        // 4.1.2
        addMethodProxy(new ContentMethod("sync"));
        addMethodProxy(new ContentMethod("syncAsUser"));
    }

    static class ContentMethod extends StaticMethodProxy {
        public ContentMethod(String name) {
            super(name);
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if(ArrayUtils.indexOfLast(args, SyncRequest.class, 0) >= 0) {
                SyncRequest v0 = (SyncRequest) args[0];
                if (v0 != null) {
                    try {
                        Account v1 = mirror.android.content.SyncRequest.mAccountToSync(v0);
                        if (v1 != null && (VAccountManager.get().isAppAccountType(v1.type))) {
                            VContentManager.get().sync(v0);
                            return null;
                        }
                    } catch (Throwable e) {
                        //
                    }
                }
            }
            return super.call(who, method, args);
        }
    }
}
