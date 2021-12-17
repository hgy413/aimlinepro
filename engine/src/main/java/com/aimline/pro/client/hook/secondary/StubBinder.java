package com.aimline.pro.client.hook.secondary;

import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

import com.aimline.pro.client.core.PCore;

import java.io.FileDescriptor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;

/**
 *
 */
abstract class StubBinder implements IBinder {
    private ClassLoader mClassLoader;
    private IBinder mBase;
    private IInterface mInterface;

    StubBinder(ClassLoader classLoader, IBinder base) {
        this.mClassLoader = classLoader;
        this.mBase = base;
    }

    public String getHostPkg() {
        return PCore.get().getHostPkg();
    }

    @Override
    public String getInterfaceDescriptor() throws RemoteException {
        return mBase.getInterfaceDescriptor();
    }

    @Override
    public boolean pingBinder() {
        return mBase.pingBinder();
    }

    @Override
    public boolean isBinderAlive() {
        return mBase.isBinderAlive();
    }

    /**
     * Anti the Proguard.
     * <p>
     * Search the AidlClass.Stub.asInterface(IBinder) method by the StackTrace.
     */
    @Override
    public IInterface queryLocalInterface(String descriptor) {
        if (mInterface == null) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            if (stackTrace.length <= 1) {
                return null;
            }
            Class<?> aidlType = null;
            IInterface targetInterface = null;

            for (StackTraceElement element : stackTrace) {
                if (!element.isNativeMethod() && !element.getClassName().startsWith("dalvik.") &&
                        !element.getClassName().startsWith("java.") &&
                        !element.getClassName().startsWith("com.clone") &&
                        !element.getClassName().startsWith("com.android.") &&
                        !element.getClassName().startsWith("android.")) {
                    try {
                        Method method = mClassLoader.loadClass(element.getClassName())
                                .getDeclaredMethod(element.getMethodName(), IBinder.class);
                        if ((method.getModifiers() & Modifier.STATIC) != 0) {
                            method.setAccessible(true);
                            Class<?> returnType = method.getReturnType();
                            if (returnType.isInterface() &&
                                    IInterface.class.isAssignableFrom(returnType)) {
                                aidlType = returnType;
                                targetInterface = (IInterface) method.invoke(null, mBase);
                            }
                        }
                    } catch (Exception e) {
                        // go to the next cycle
                    }
                }
            }
            if (aidlType == null || targetInterface == null) {
                return null;
            }
            InvocationHandler handler = createHandler(aidlType, targetInterface);
            mInterface = (IInterface) Proxy
                    .newProxyInstance(mClassLoader, new Class[]{aidlType}, handler);
        }
        return mInterface;

    }

    public abstract InvocationHandler createHandler(Class<?> interfaceClass, IInterface iInterface);

    @Override
    public void dump(FileDescriptor fd, String[] args) throws RemoteException {
        mBase.dump(fd, args);
    }

    @Override
    public void dumpAsync(FileDescriptor fd, String[] args) throws RemoteException {
        mBase.dumpAsync(fd, args);
    }

    @Override
    public boolean transact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        boolean transact = mBase.transact(code, data, reply, flags);
        if (flags == 46) {
            try {
                reply.readException();
            } catch (Exception e) {
                String message = e.getMessage();
                boolean isManageWork = message != null && !message.contains(
                        "manage work");
                if (!(e instanceof SecurityException) || isManageWork) {
                    reply.recycle();
                    Parcel.obtain().writeException(e);
                } else {
                    return true;
                }
            }
        }
        return transact;
    }

    @Override
    public void linkToDeath(DeathRecipient recipient, int flags) throws RemoteException {
        mBase.linkToDeath(recipient, flags);
    }

    @Override
    public boolean unlinkToDeath(DeathRecipient recipient, int flags) {
        return mBase.unlinkToDeath(recipient, flags);
    }
}
