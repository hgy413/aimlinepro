package com.aimline.pro.client.ipc;

import android.annotation.TargetApi;
import android.app.job.JobInfo;
import android.app.job.JobWorkItem;
import android.os.Build;
import android.os.IInterface;
import android.os.RemoteException;

import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.PClient;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.remote.VJobWorkItem;
import com.aimline.pro.server.interfaces.IJobService;

import java.util.List;

/**
 *
 */

public class VJobScheduler extends BaseVManager<IJobService> {

    private static final VJobScheduler sInstance = new VJobScheduler();

    public static VJobScheduler get() {
        return sInstance;
    }

    @Override
    public String getBinderName() {
        return ServiceManagerNative.JOB;
    }

    @Override
    public IInterface getStubInterface() { // lds
        return IJobService.Stub
                .asInterface(asBinder());
    }

    public int schedule(JobInfo job) {
        try {
            return getService().schedule(PClient.get().getVUid(), job);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public List<JobInfo> getAllPendingJobs() {
        try {
            return getService().getAllPendingJobs(PClient.get().getVUid());
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    public void cancelAll() {
        try {
            getService().cancelAll(PClient.get().getVUid());
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public void cancel(int jobId) {
        try {
            getService().cancel(PClient.get().getVUid(), jobId);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public JobInfo getPendingJob(int jobId) {
        try {
            return getService().getPendingJob(PClient.get().getVUid(), jobId);
        } catch (RemoteException e) {
            return VirtualRuntime.crash(e);
        }
    }

    @TargetApi(Build.VERSION_CODES.O)
    public int enqueue(JobInfo job, JobWorkItem workItem) {
        if (workItem == null) return -1;
        if (BuildCompat.isOreo()) {
            try {
                return getService().enqueue(PClient.get().getVUid(), job, new VJobWorkItem(workItem));
            } catch (RemoteException e) {
                return VirtualRuntime.crash(e);
            }
        }
        return -1;
    }
}
