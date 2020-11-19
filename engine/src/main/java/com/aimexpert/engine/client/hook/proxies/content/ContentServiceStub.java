package com.aimexpert.engine.client.hook.proxies.content;

import com.aimexpert.engine.client.hook.annotations.Inject;
import com.aimexpert.engine.client.hook.base.BinderInvocationProxy;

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


}
