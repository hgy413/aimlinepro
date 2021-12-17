package com.aimline.pro.client.hook.proxies.system;

import android.app.PendingIntent;
import android.os.IBinder;

import com.android.internal.widget.ILockSettings;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;

import java.util.Map;

import mirror.android.os.ServiceManager;

/**
 *
 */
public class LockSettingsStub extends BinderInvocationProxy {

    private static final String SERVICE_NAME = "lock_settings";

    public LockSettingsStub() {
        super(new EmptyLockSettings(), SERVICE_NAME);
    }

    @Override
    public void inject() throws Throwable {
        if (ServiceManager.checkService.call(SERVICE_NAME) == null) {
            super.inject();
        }
    }

    public void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ResultStaticMethodProxy("getKeyChainSnapshot", null));
        addMethodProxy(new ResultStaticMethodProxy("setKey", ""));
        addMethodProxy(new ResultStaticMethodProxy("startRecoverySessionWithCertPath", new byte[0]));
        addMethodProxy(new ResultStaticMethodProxy("recoverKeyChainSnapshot", null));
        addMethodProxy(new ResultStaticMethodProxy("hasSecureLockScreen", false));
        addMethodProxy(new ResultStaticMethodProxy("tryUnlockWithCachedUnifiedChallenge", true));
        addMethodProxy(new ResultStaticMethodProxy("removeCachedUnifiedChallenge", null));
    }

    static class EmptyLockSettings extends ILockSettings.Stub {

        @Override
        public void setRecoverySecretTypes(int[] secretTypes) {
        }

        @Override
        public int[] getRecoverySecretTypes() {
            return new int[0];
        }

        @Override
        public boolean checkVoldPassword(int i) {
            return false;
        }

        @Override
        public void closeSession(String str) {

        }

        @Override
        public String generateKey(String str) {
            return null;
        }

        @Override
        public boolean getBoolean(String str, boolean z, int i) {
            return false;
        }

        @Override
        public byte[] getHashFactor(String str, int i) {
            return new byte[0];
        }

        @Override
        public String getKey(String str) {
            return null;
        }

        @Override
        public long getLong(String str, long j, int i) {
            return 0;
        }

        @Override
        public Map getRecoveryStatus() {
            return null;
        }

        @Override
        public boolean getSeparateProfileChallengeEnabled(int i) {
            return false;
        }

        @Override
        public String getString(String str, String str2, int i) {
            return null;
        }

        @Override
        public int getStrongAuthForUser(int i) {
            return 0;
        }

        @Override
        public boolean havePassword(int i) {
            return false;
        }

        @Override
        public boolean havePattern(int i) {
            return false;
        }

        @Override
        public String importKey(String str, byte[] bArr) {
            return null;
        }

        @Override
        public void initRecoveryServiceWithSigFile(String str, byte[] bArr, byte[] bArr2)
                {

        }

        @Override
        public void registerStrongAuthTracker(IBinder iBinder) {

        }

        @Override
        public void removeKey(String str) {

        }

        @Override
        public void requireStrongAuth(int i, int i2) {

        }

        @Override
        public void resetKeyStore(int i) {

        }

        @Override
        public void setLockCredential(String str, int i, String str2, int i2, int i3)
                {

        }

        @Override
        public void setLong(String str, long j, int i) {

        }

        @Override
        public void setRecoveryStatus(String str, int i) {

        }

        @Override
        public void setSeparateProfileChallengeEnabled(int i, boolean z, String str)
                {

        }

        @Override
        public void setServerParams(byte[] bArr) {

        }

        @Override
        public void setSnapshotCreatedPendingIntent(PendingIntent pendingIntent)
                {

        }

        @Override
        public void setString(String str, String str2, int i) {

        }

        @Override
        public void systemReady() {

        }

        @Override
        public void unregisterStrongAuthTracker(IBinder iBinder) {

        }

        @Override
        public void userPresent(int i) {

        }
    }
}