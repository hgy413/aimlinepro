package com.aimline.pro.server.secondary;

import android.os.Binder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Process;
import android.os.RemoteException;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.server.pm.PackageSetting;

public class FakeLicensingService extends Binder { // 4.1.2

    private Binder mBase;

    public FakeLicensingService(Binder binder) {
        this.mBase = binder;
    }

    public final void attachInterface(IInterface owner, String descriptor) {
        mBase.attachInterface(owner, descriptor);
    }

    public final boolean onTransact(int code, Parcel data, Parcel reply, int flags) throws RemoteException {
        boolean v11_1;
        long clearCallingIdentity = Binder.clearCallingIdentity();
        if (code == 1) {
            try {
                data.enforceInterface("com.android.vending.licensing.ILicensingService");
                long v2_1 = data.readLong();
                String v4 = data.readString();
                long v5 = this.getFakeIdentity(v4);
                if (v5 > 0L) {
                    Binder.restoreCallingIdentity(v5);
                }

                VLog.d("FakeLicensingService", "nonce " + v2_1 + ", pkg " + v4 + ", tid " + Process.myTid() + ", myUid " + Process.myUid() + ", myPid " + this.getFakePid() + ", pid " + ((int) clearCallingIdentity) + ", uid " + ((int) (clearCallingIdentity >> 0x20)));
            } catch (Throwable v2) {
                v2.printStackTrace();
            }
        }

        try {
            v11_1 = this.mBase.transact(code, data, reply, flags);
        } catch (Throwable v11) {
            Binder.restoreCallingIdentity(clearCallingIdentity);
            throw v11;
        }

        Binder.restoreCallingIdentity(clearCallingIdentity);
        return v11_1;
    }

    protected int getFakePid() {
        return Process.myPid();
    }

    protected int getFakeUid() {
        return Process.myUid();
    }

    protected long getFakeIdentity(String pkgName) {
        if (pkgName == null) {
            return 0L;
        }

        PackageSetting ps = PCore.get().getPkgSetting(pkgName);
        return ps == null ? 0L : ((long) ps.appId) << 0x20 | ((long) this.getFakePid());
    }

    public final IInterface queryLocalInterface(String descriptor) {
        return mBase.queryLocalInterface(descriptor);
    }
}
