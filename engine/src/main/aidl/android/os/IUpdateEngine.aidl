package android.os;

import android.os.IUpdateEngineCallback;

interface IUpdateEngine {
    void applyPayload(String str, long j, long j2, in String[] strArr);

    boolean bind(in IUpdateEngineCallback iUpdateEngineCallback);

    void cancel();

    void resetStatus();

    void resume();

    void suspend();

    boolean unbind(in IUpdateEngineCallback iUpdateEngineCallback);

    boolean verifyPayloadApplicable(String str);
}