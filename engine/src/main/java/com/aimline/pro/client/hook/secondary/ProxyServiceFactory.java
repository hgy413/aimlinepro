package com.aimline.pro.client.hook.secondary;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.IInterface;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

public class ProxyServiceFactory {
    private static final Map<String, ServiceFetcher> sHookSecondaryServiceMap = new HashMap<>();

    static {
        sHookSecondaryServiceMap
                .put("com.google.android.auth.IAuthManagerService", new AuthManagerService());
        sHookSecondaryServiceMap
                .put("com.android.vending.billing.IInAppBillingService", new InAppBillingService());
        sHookSecondaryServiceMap.put("com.google.android.gms.common.internal.IGmsServiceBroker",
                new GmsServiceBroker());
        sHookSecondaryServiceMap
                .put("com.google.android.gms.ads.internal.ClientApi", new ClientApi());
    }

    public static class AuthManagerService implements ServiceFetcher {

        public static class AuthBinder extends StubBinder {

            public static class AuthBinderHandler implements InvocationHandler {
                public final IInterface iInterface;

                public AuthBinderHandler(IInterface iInterface) {
                    this.iInterface = iInterface;
                }

                @Override
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    try {
                        return method.invoke(this.iInterface, objArr);
                    } catch (InvocationTargetException e) {
                        if (e.getCause() != null) {
                            throw e.getCause();
                        }
                        throw e;
                    }
                }
            }

            public AuthBinder(ClassLoader classLoader, IBinder iBinder) {
                super(classLoader, iBinder);
            }

            @Override
            public InvocationHandler createHandler(Class<?> cls, IInterface iInterface) {
                return new AuthBinderHandler(iInterface);
            }
        }

        @Override
        public IBinder getService(Context context, ClassLoader classLoader, IBinder iBinder) {
            return new AuthBinder(classLoader, iBinder);
        }
    }

    public static class InAppBillingService implements ServiceFetcher {

        public static class InAppBillingBinder extends StubBinder {

            public static class AppBillingHandler implements InvocationHandler {
                public final IInterface iInterface;

                public AppBillingHandler(IInterface iInterface) {
                    this.iInterface = iInterface;
                }

                @Override
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    try {
                        return method.invoke(this.iInterface, objArr);
                    } catch (InvocationTargetException e) {
                        if (method.getName().equals("isBillingSupported")) {
                            return 0;
                        }
                        if (e.getCause() != null) {
                            throw e.getCause();
                        }
                        throw e;
                    }
                }
            }

            public InAppBillingBinder(ClassLoader classLoader, IBinder iBinder) {
                super(classLoader, iBinder);
            }

            @Override
            public InvocationHandler createHandler(Class<?> cls, IInterface iInterface) {
                return new AppBillingHandler(iInterface);
            }
        }

        @Override
        public IBinder getService(Context context, ClassLoader classLoader, IBinder iBinder) {
            return new InAppBillingBinder(classLoader, iBinder);
        }
    }

    public static class GmsServiceBroker implements ServiceFetcher {

        public static class GmsBinder extends StubBinder {
            public static class GmsHandler implements InvocationHandler {
                public final IInterface iInterface;

                public GmsHandler(IInterface iInterface) {
                    this.iInterface = iInterface;
                }

                @Override
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    try {
                        return method.invoke(this.iInterface, objArr);
                    } catch (InvocationTargetException e) {
                        if (e.getCause() != null) {
                            throw e.getCause();
                        }
                        throw e;
                    }
                }
            }

            public GmsBinder(ClassLoader classLoader, IBinder iBinder) {
                super(classLoader, iBinder);
            }

            @Override
            public InvocationHandler createHandler(Class<?> cls, IInterface iInterface) {
                return new GmsHandler(iInterface);
            }
        }

        @Override
        public IBinder getService(Context context, ClassLoader classLoader, IBinder iBinder) {
            return new GmsBinder(classLoader, iBinder);
        }
    }

    public static class ClientApi implements ServiceFetcher {

        public static class ClientApiBinder extends StubBinder {

            public static class ClientApiHandler implements InvocationHandler {
                public final IInterface a;

                public ClientApiHandler(IInterface iInterface) {
                    this.a = iInterface;
                }

                @Override
                public Object invoke(Object obj, Method method, Object[] objArr) throws Throwable {
                    try {
                        return method.invoke(this.a, objArr);
                    } catch (InvocationTargetException e) {
                        if (e.getCause() != null) {
                            throw e.getCause();
                        }
                        throw e;
                    }
                }
            }

            public ClientApiBinder(ClassLoader classLoader, IBinder iBinder) {
                super(classLoader, iBinder);
            }

            @Override
            public InvocationHandler createHandler(Class<?> cls, IInterface iInterface) {
                return new ClientApiHandler(iInterface);
            }
        }

        @Override
        public IBinder getService(Context context, ClassLoader classLoader, IBinder iBinder) {
            return new ClientApiBinder(classLoader, iBinder);
        }
    }

    public static IBinder getProxyService(Context context, ComponentName component,
                                          IBinder binder) {
        if (context == null || binder == null) {
            return null;
        }
        try {
            String description = binder.getInterfaceDescriptor();
            ServiceFetcher fetcher = sHookSecondaryServiceMap.get(description);
            if (fetcher != null) {
                IBinder res = fetcher.getService(context, context.getClassLoader(), binder);
                if (res != null) {
                    return res;
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
        return null;
    }

    private interface ServiceFetcher {
        IBinder getService(Context context, ClassLoader classLoader, IBinder binder);
    }
}
