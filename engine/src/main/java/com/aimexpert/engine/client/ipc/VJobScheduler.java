package com.aimexpert.engine.client.ipc;

import android.annotation.TargetApi;
import android.app.job.JobInfo;
import android.app.job.JobWorkItem;
import android.os.Build;
import android.os.RemoteException;

import com.aimexpert.engine.client.AClient;
import com.aimexpert.engine.client.env.VirtualRuntime;
import com.aimexpert.engine.helper.compat.BuildCompat;
import com.aimexpert.engine.helper.utils.IInterfaceUtils;
import com.aimexpert.engine.remote.VJobWorkItem;
import com.aimexpert.engine.server.interfaces.IJobService;

import java.util.List;

/**
 *
 */

public class VJobScheduler {

    private static final VJobScheduler sInstance = new VJobScheduler();

    public static VJobScheduler get() {
        return sInstance;
    }

    private IJobService mService;

    public IJobService getService() {
        if (mService == null || !IInterfaceUtils.isAlive(mService)) {
            synchronized (this) {
                Object binder = getRemoteInterface();
                mService = LocalProxyUtils.genProxy(IJobService.class, binder);
            }
        }
        return mService;
    }

    private Object getRemoteInterface() {
        return IJobService.Stub
                .asInterface(ServiceManagerNative.getService(ServiceManagerNative.JOB));
    }
    public int schedule(JobInfo job) {
        try {
            return getService().schedule(AClient.get().getVUid(), job);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
        }
    }

    public List<JobInfo> getAllPendingJobs() {
        try {
            return getService().getAllPendingJobs(AClient.get().getVUid());
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    public void cancelAll() {
        try {
            getService().cancelAll(AClient.get().getVUid());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void cancel(int jobId) {
        try {
            getService().cancel(AClient.get().getVUid(), jobId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public JobInfo getPendingJob(int jobId) {
        try {
            return getService().getPendingJob(AClient.get().getVUid(), jobId);
        } catch (Exception e) {
            return VirtualRuntime.crash(e, null);
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    public int enqueue(JobInfo job, JobWorkItem workItem) {
        if (workItem == null) return -1;
        if (BuildCompat.isOreo()) {
            try {
                return getService().enqueue(AClient.get().getVUid(), job, new VJobWorkItem(workItem));
            } catch (Exception e) {
            return VirtualRuntime.crash(e, 0);
            }
        }
        return -1;
    }
}
