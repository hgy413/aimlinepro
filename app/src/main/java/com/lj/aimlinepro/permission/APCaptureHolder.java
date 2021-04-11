package com.lj.aimlinepro.permission;

import android.content.Intent;

public enum APCaptureHolder {
    INSTANCE; // 单例模式

    public volatile Intent captureIntent;

    APCaptureHolder() {
        this.captureIntent = null; // 在 APRequestCaptureActivity 中赋值
    }
}
