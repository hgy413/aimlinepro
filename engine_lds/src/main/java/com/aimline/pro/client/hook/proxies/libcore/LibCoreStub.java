package com.aimline.pro.client.hook.proxies.libcore;

import com.aimline.pro.client.ProNEngine;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.IProxyArgs;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.client.hook.base.ReplaceUidMethodProxy;

import java.lang.reflect.Method;

import mirror.libcore.io.ForwardingOs;
import mirror.libcore.io.Libcore;

/**
 *
 */
@Inject(MethodProxies.class)
public class LibCoreStub extends MethodInvocationProxy<MethodInvocationStub<Object>> {

    private static final IProxyArgs mProxyArgs = new IProxyArgs() { // myfb
        @Override
        public void process(Method method, Object... args) {
            if (args != null) {
                for (int i = 0; i < args.length; i++) {
                    if (args[i] == null)
                        continue;
                    if (args[i] instanceof String && ((String) args[i]).startsWith("/")) {
                        String orig = (String) args[i];
                        args[i] = ProNEngine.getRedirectedPath(orig);
                    }
                }
            }
        }
    };

    public LibCoreStub() {
        super(new MethodInvocationStub<Object>(getOs(), mProxyArgs));
    }


    private static Object getOs() {
        Object os = Libcore.os.get();
        if (ForwardingOs.os != null) {
            Object posix = ForwardingOs.os.get(os);
            if (posix != null) {
                os = posix;
            }
        }
        return os;
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceUidMethodProxy("chown", 1));
        addMethodProxy(new ReplaceUidMethodProxy("fchown", 1));
        addMethodProxy(new ReplaceUidMethodProxy("getpwuid", 0));
        addMethodProxy(new ReplaceUidMethodProxy("lchown", 1));
        addMethodProxy(new ReplaceUidMethodProxy("setuid", 0));
    }

    @Override
    public void inject() {
        Libcore.os.set(getInvocationStub().getProxyInterface());
    }

    @Override
    public boolean isEnvBad() {
        return getOs() != getInvocationStub().getProxyInterface();
    }
}
