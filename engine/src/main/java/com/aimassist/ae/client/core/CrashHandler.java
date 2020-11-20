package com.aimassist.ae.client.core;

/**
 *
 */

public interface CrashHandler {

    void handleUncaughtException(Thread t, Throwable e);

}
