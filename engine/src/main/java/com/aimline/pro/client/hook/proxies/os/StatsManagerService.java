package com.aimline.pro.client.hook.proxies.os;

import android.app.PendingIntent;
import android.os.IBinder;
import android.os.IStatsManagerService;

public class StatsManagerService extends IStatsManagerService.Stub {
    public void addConfiguration(long j, byte[] bArr, String str) {
    }

    public byte[] getData(long j, String str) {
        return new byte[0];
    }

    public byte[] getMetadata(String str) {
        return new byte[0];
    }

    public long[] getRegisteredExperimentIds() {
        return new long[0];
    }

    public void registerPullAtomCallback(int i, long j, long j2, int[] iArr, IBinder iBinder) {
    }

    public void removeActiveConfigsChangedOperation(String str) {
    }

    public void removeConfiguration(long j, String str) {
    }

    public void removeDataFetchOperation(long j, String str) {
    }

    public long[] setActiveConfigsChangedOperation(PendingIntent pendingIntent, String str) {
        return new long[0];
    }

    public void setBroadcastSubscriber(long j, long j2, PendingIntent pendingIntent, String str) {
    }

    public void setDataFetchOperation(long j, PendingIntent pendingIntent, String str) {
    }

    public void unregisterPullAtomCallback(int i) {
    }

    public void unsetBroadcastSubscriber(long j, long j2, String str) {
    }
}