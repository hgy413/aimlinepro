package com.aimexpert.engine.client.hook.delegate;

import android.app.ActivityManager;

public interface TaskDescriptionDelegate {
    public ActivityManager.TaskDescription getTaskDescription(ActivityManager.TaskDescription oldTaskDescription);
}
