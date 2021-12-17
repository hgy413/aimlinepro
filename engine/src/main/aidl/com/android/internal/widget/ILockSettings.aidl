package com.android.internal.widget;

import android.app.PendingIntent;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import java.util.Map;

interface ILockSettings {
    void setRecoverySecretTypes(in int[] secretTypes);
    int[] getRecoverySecretTypes();
    
    boolean checkVoldPassword(int i);
    
    void closeSession(String str);

    String generateKey(String str);

    boolean getBoolean(String str, boolean z, int i);

    byte[] getHashFactor(String str, int i);

    String getKey(String str);

    long getLong(String str, long j, int i);

    Map getRecoveryStatus();

    boolean getSeparateProfileChallengeEnabled(int i);

    String getString(String str, String str2, int i);

    int getStrongAuthForUser(int i);

    boolean havePassword(int i);

    boolean havePattern(int i);

    String importKey(String str, in byte[] bArr);

    void initRecoveryServiceWithSigFile(String str, in byte[] bArr, in byte[] bArr2);

    void registerStrongAuthTracker(IBinder iBinder);

    void removeKey(String str);

    void requireStrongAuth(int i, int i2);

    void resetKeyStore(int i);

    void setLockCredential(String str, int i, String str2, int i2, int i3);

    void setLong(String str, long j, int i);

    void setRecoveryStatus(String str, int i);

    void setSeparateProfileChallengeEnabled(int i, boolean z, String str);

    void setServerParams(in byte[] bArr);

    void setSnapshotCreatedPendingIntent(in PendingIntent pendingIntent);

    void setString(String str, String str2, int i);

    void systemReady();

    void unregisterStrongAuthTracker(IBinder iBinder);

    void userPresent(int i);
}