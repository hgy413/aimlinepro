package com.lody.virtual.client.core;

/**
 *
 */

public interface CrashHandler {
    public static final CrashHandler EMPTY = new CrashHandler() { // lds

        @Override
        public void handleUncaughtException(Thread thread, Throwable th) {

        }

        @Override
        public void handle(Throwable th) {

        }
    };

    void handleUncaughtException(Thread thread, Throwable th);

    void handle(Throwable th);
}
