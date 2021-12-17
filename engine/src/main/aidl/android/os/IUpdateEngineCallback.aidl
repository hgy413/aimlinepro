package android.os;

import android.app.PendingIntent;

interface IUpdateEngineCallback {
    void onPayloadApplicationComplete(int i);

    void onStatusUpdate(int i, float f);
}