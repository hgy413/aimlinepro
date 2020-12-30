package com.aimassist.pro.client.hook.proxies.libcore;

import com.aimassist.pro.client.hook.annotations.Inject;
import com.aimassist.pro.client.hook.base.MethodInvocationProxy;
import com.aimassist.pro.client.hook.base.MethodInvocationStub;
import com.aimassist.pro.client.hook.base.MethodProxy;
import com.aimassist.pro.client.hook.base.ReplaceUidMethodProxy;
import com.aimassist.pro.helper.utils.Reflect;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import mirror.libcore.io.ForwardingOs;
import mirror.libcore.io.Libcore;
import mirror.libcore.io.Os;

/**
 *
 */
@Inject(MethodProxies.class)
public class LibCoreStub extends MethodInvocationProxy<MethodInvocationStub<Object>> {

    public LibCoreStub() {
        super(new MethodInvocationStub<Object>(getOs()));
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
        addMethodProxy(new d());
        addMethodProxy(new e());
        addMethodProxy(new c());
        addMethodProxy(new C0030a());
        addMethodProxy(new b());
//        addMethodProxy(new MethodProxy() {
//            @Override
//            public String getMethodName() {
//                return "connect";
//            }
//
//            @Override
//            public boolean beforeCall(Object who, Method method, Object... args) {
//                return false;
//            }
//
//            @Override
//            public Object call(Object who, Method method, Object... args) throws Throwable {
//                try {
//                    return super.call(who, method, args);
//                } catch (Throwable ignore) {
//                    android.util.Log.e("MyTest", "connect", ignore);
//                }
//                return new Object();
//            }
//
//        });
    }

    @Override
    public void inject() {
        Libcore.os.set(getInvocationStub().getProxyInterface());
    }

    @Override
    public boolean isEnvBad() {
        return getOs() != getInvocationStub().getProxyInterface();
    }

    private class d extends MethodProxy {
        @Override
        public String getMethodName() {
            return "getuid";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            int intValue = (Integer) result;
            android.util.Log.e("MyTest", "intValue=" + result + "," + getBaseVUid());
            if (intValue == getBaseVUid()) {
                return getRealUid();
            }
            return intValue;
        }
    }

    static class e extends MethodProxy {
        private static Field a;

        @Override
        public String getMethodName() {
            return "stat";
        }

        e() {
        }

        static {
            try {
                Field declaredField = Os.TYPE.getMethod("stat", new Class[]{String.class}).getReturnType().getDeclaredField("st_uid");
                a = declaredField;
                declaredField.setAccessible(true);
            } catch (Throwable th) {
                throw new IllegalStateException(th);
            }
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if ((Integer) a.get(result) == getBaseVUid()) {
                a.set(result, getRealUid());
            }
            return result;
        }
    }

    static class c extends e {
        @Override
        public String getMethodName() {
            return "lstat";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (result != null) {
                Reflect a = new Reflect(result);
                if ((Integer) a.get("st_uid") == getBaseVUid()) {
                    a.set("st_uid", getRealUid());
                }
            }
            return result;
        }
    }

    static class C0030a extends e {
        @Override
        public String getMethodName() {
            return "fstat";
        }

        C0030a() {
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (result != null) {
                Reflect a = new Reflect(result);
                if ((Integer) a.get("st_uid") == getBaseVUid()) {
                    a.set("st_uid", getRealUid());
                }
            }
            return result;
        }
    }

    static class b extends MethodProxy {
        @Override
        public String getMethodName() {
            return "getpwnam";
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (result != null) {
                Reflect a = new Reflect(result);
                if ((Integer) a.get("pw_uid") == getBaseVUid()) {
                    a.set("pw_uid", getRealUid());
                }
            }
            return result;
        }
    }

}
