package com.aimline.pro.client.hook.proxies.os;

import android.os.IUpdateEngine;
import android.os.IUpdateEngineCallback;
import android.util.Log;

public class FakeUpdateEngine extends IUpdateEngine.Stub {
    public void applyPayload(String str, long j, long j2, String[] strArr) {
        Log.e("FakeUpdateEngine", "applyPayload");
    }

    public boolean bind(IUpdateEngineCallback iUpdateEngineCallback) {
        Log.e("FakeUpdateEngine", "bind");
        return false;
    }

    public void cancel() {
        Log.e("FakeUpdateEngine", "cancel");
    }

    public void resetStatus() {
        Log.e("FakeUpdateEngine", "resetStatus");
    }

    public void resume() {
        Log.e("FakeUpdateEngine", "resume");
    }

    public void suspend() {
        Log.e("FakeUpdateEngine", "suspend");
    }

    public boolean unbind(IUpdateEngineCallback iUpdateEngineCallback) {
        Log.e("FakeUpdateEngine", "unbind");
        return false;
    }

    public boolean verifyPayloadApplicable(String str) {
        Log.e("FakeUpdateEngine", "verifyPayloadApplicable:" + str);
        return false;
    }
}