package com.aimline.pro.server.am;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Binder;
import android.os.IBinder;

/**
 *
 *
 */

/* package */ class ActivityRecord extends Binder {
    public TaskRecord task;
    public ActivityInfo info;
    public ComponentName component;
    public ComponentName caller;
    public Intent intent;
    public IBinder token;
    public IBinder resultTo;
    public int userId;
    public ProcessRecord process;
    public boolean marked;


    public ActivityRecord(ComponentName caller, Intent intent, ActivityInfo info,
                          IBinder resultTo) {
        this.caller = caller;
        this.intent = intent;
        this.info = info;
        if (info.targetActivity != null) {
            this.component = new ComponentName(info.packageName, info.targetActivity);
        } else {
            this.component = new ComponentName(info.packageName, info.name);
        }
        this.resultTo = resultTo;
    }

    public boolean hasForwardResultFlag() { // 4.1.2
        return this.intent != null && (this.intent.getFlags() & Intent.FLAG_ACTIVITY_FORWARD_RESULT) != 0;
    }

    public void init(TaskRecord task, ProcessRecord process, IBinder token) {
        this.task = task;
        this.process = process;
        this.token = token;
    }

    public boolean isLaunching() {
        return process == null;
    }
}
