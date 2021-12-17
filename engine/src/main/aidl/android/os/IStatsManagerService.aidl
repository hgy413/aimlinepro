package android.os;

import android.app.PendingIntent;

interface IStatsManagerService {
    void addConfiguration(long j, in byte[] bArr, String str);

    byte[] getData(long j, String str);

    byte[] getMetadata(String str);

    long[] getRegisteredExperimentIds();

    void registerPullAtomCallback(int i, long j, long j2, in int[] iArr, IBinder iBinder);

    void removeActiveConfigsChangedOperation(String str);

    void removeConfiguration(long j, String str);

    void removeDataFetchOperation(long j, String str);

    long[] setActiveConfigsChangedOperation(in PendingIntent pendingIntent, String str);

    void setBroadcastSubscriber(long j, long j2, in PendingIntent pendingIntent, String str);

    void setDataFetchOperation(long j, in PendingIntent pendingIntent, String str);

    void unregisterPullAtomCallback(int i);

    void unsetBroadcastSubscriber(long j, long j2, String str);
}