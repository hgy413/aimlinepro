package com.aimexpert.engine.server.interfaces;

import android.app.job.JobInfo;
import com.aimexpert.engine.remote.VJobWorkItem;
import android.os.Parcelable;
import android.os.RemoteException;

import java.util.List;

/**
 *
 */
interface IJobService{

    int schedule(int uid,in  JobInfo job);

    void cancel(int uid, int jobId);

    void cancelAll(int uid);

    List<JobInfo> getAllPendingJobs(int uid);

    JobInfo getPendingJob(int uid, int jobId);

    int enqueue(int uid,in JobInfo job, in VJobWorkItem workItem);
}
