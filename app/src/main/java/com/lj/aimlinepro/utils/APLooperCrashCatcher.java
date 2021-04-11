package com.lj.aimlinepro.utils;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

public class APLooperCrashCatcher {
    private static final String TAG = "APLooperCrashCatcher";
    private static volatile boolean isStart;

    public static synchronized void start() {
        if (isStart) {
            return;
        }
        isStart = true;
        startCatchLooper();
    }

    private static void startCatchLooper() {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    if (!isStart) {
                        return;
                    }
                    try {
                        Looper.loop();
                    } catch (Throwable e) {
                        if (e != null && e.getMessage() != null) {
                            Log.e(TAG, "loop crash:", e);
                            if (e.getMessage().contains("deliver broadcast") || e.getMessage().contains(
                                    "java.lang.NullPointerException: Attempt to invoke virtual method 'void android.media.MediaPlayer.start()'") ||
                                    e.getMessage()
                                            .contains("reportSizeConfigurations: ActivityRecord not found for:")||
                                    e.getMessage().contains("IWindowSession.performDeferredDestroy")||
                                    e.getMessage().contains("android.app.RemoteServiceException") ||
                                    e.getMessage().contains("com.google.android.gms")) {
                                continue;
                            }
                        }
                        throw e;
                    }
                }
            }
        });
    }

    public static synchronized void stop() {
        isStart = false;
    }
}