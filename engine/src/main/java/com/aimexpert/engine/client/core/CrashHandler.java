package com.aimexpert.engine.client.core;

/**
 *
 */

public interface CrashHandler {

    void handleUncaughtException(Thread t, Throwable e);

}
