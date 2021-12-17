package com.aimline.pro.server.am;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.pm.ApplicationInfo;
import android.os.Binder;
import android.os.ConditionVariable;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Process;

import com.aimline.pro.client.IVClient;
import com.aimline.pro.client.ad.IAdProxyManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.ClientConfig;
import com.aimline.pro.server.bit32.V32BitPluginHelper;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

final class ProcessRecord extends Binder {

    public final ApplicationInfo info;
    final public String processName;
    final Set<String> pkgList = Collections.synchronizedSet(new HashSet<String>());
    public IVClient client;
    public IAdProxyManager adProxy;  // lds
    public IInterface appThread;
    public int pid;
    public int vuid;
    public int vpid;
    public boolean is32bit;
    public int callingVUid;
    public int userId;
    public boolean isRestart;
    public ConditionVariable initLock = new ConditionVariable();
    public final ServiceConnection conn = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {

        }

        @Override
        public void onServiceDisconnected(ComponentName name) {

        }
    };


    public ProcessRecord(ApplicationInfo info, String processName, int vuid, int vpid, int callingVUid, boolean is32bit) {
        this.info = info;
        this.vuid = vuid;
        this.vpid = vpid;
        this.userId = VUserHandle.getUserId(vuid);
        this.callingVUid = callingVUid;
        this.processName = processName;
        this.is32bit = is32bit;
    }

    public int getCallingVUid() {
        return callingVUid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ProcessRecord record = (ProcessRecord) o;
        return processName != null ? processName.equals(record.processName) : record.processName == null;
    }

    public String getProviderAuthority() {
        return StubManifest.getStubAuthority(vpid, is32bit);
    }

    public ClientConfig getClientConfig() {
        ClientConfig config = new ClientConfig();
        config.is32Bit = is32bit;
        config.vuid = vuid;
        config.vpid = vpid;
        if (adProxy != null) {
            config.adsProxy = adProxy.asBinder();
        }
        config.packageName = info.packageName;
        config.processName = processName;
        config.token = this;
        return config;
    }

    public void kill() {
        try {
            PCore.get().getContext().unbindService(conn);
        } catch (Exception e) {
            e.printStackTrace();
        }
        VActivityManagerService.get().beforeProcessKilled(this);
        if (is32bit) {
            V32BitPluginHelper.forceStop32(pid);
        } else {
            try {
                Process.killProcess(pid);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
    }
}
