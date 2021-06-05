package com.lj.aimlinelz.utils;

import android.annotation.SuppressLint;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

public class ThreadUtil {
    public static Looper mMainLooper = Looper.getMainLooper();
    public static Handler mMainHandler = new Handler(mMainLooper);
    private static ExecutorService mExecutor = null;

    public interface Functor1<I, O> {
        O callback(I i2);
    }

    @SuppressLint({"NewApi"})
    public static ExecutorService getExecutor() {
        if (Build.VERSION.SDK_INT >= 11) {
            return (ExecutorService) AsyncTask.THREAD_POOL_EXECUTOR;
        }
        if (mExecutor == null) {
            mExecutor = new ThreadPoolExecutor(1, 1, 60, TimeUnit.SECONDS, new LinkedBlockingQueue());
        }
        return mExecutor;
    }

    public static void removeCallbacks(Runnable rannable) {
        mMainHandler.removeCallbacks(rannable);
    }

    public static void postMainDelayed(Runnable rannable, long delayTime) {
        mMainHandler.postDelayed(rannable, delayTime);
    }

    @SuppressLint({"NewApi"})
    public static void execute(Runnable runnable) {
        getExecutor().execute(runnable);
    }

    public static void startOrExecute(Runnable runnable, boolean isRun) {
        if (isRun) {
            new Thread(runnable).start();
        } else {
            execute(runnable);
        }
    }

    public static <T> void executeOnMain(Callable<T> callable, Functor1<T, Void> functor1) {
        execute(() -> {
            try {
                ThreadUtil.runOnMain(() -> {
                    try {
                        functor1.callback(callable.call());
                    } catch (Exception e) {
                        //
                    }
                });
            } catch (Exception e) {
                //
            }
        });
    }

    public static void runOnMain(Runnable runnable) {
        if (Thread.currentThread() == mMainLooper.getThread()) {
            runnable.run();
        } else {
            mMainHandler.post(runnable);
        }
    }
}
