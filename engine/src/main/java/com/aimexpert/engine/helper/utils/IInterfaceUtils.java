package com.aimexpert.engine.helper.utils;

import android.os.IInterface;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class IInterfaceUtils {
    private static ExecutorService sExecutorService = Executors.newSingleThreadExecutor();

    public static boolean isAlive(final IInterface binder) {
        if (binder == null) {
            return false;
        }
        boolean isBinderAlive = binder.asBinder().isBinderAlive();
        boolean pingBinder = true;
        if (isBinderAlive) {
            try {
                pingBinder = isPingBinder(binder);
            } catch (Throwable ignore) {
                //
            }
        }
        if (isBinderAlive && !pingBinder) {
            VLog.w("IPC", "Service Process is Not Alive");
        }
        return isBinderAlive && pingBinder;
    }

    private static boolean isPingBinder(final IInterface binder) {
        boolean pingBinder = false;
        Future<Boolean> future = sExecutorService.submit(new Callable<Boolean>() {
            @Override
            public Boolean call() {
                return binder.asBinder().pingBinder();
            }
        });
        try {
            pingBinder = future.get(500, TimeUnit.MILLISECONDS);
        } catch (Throwable e) {
            //
        }
        return pingBinder;
    }
}