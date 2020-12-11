package com.aimassist.pro.client.core;

/**
 *
 */

public interface CrashHandler {

    void handleUncaughtException(Thread t, Throwable e);

}
