package com.lj.aimlinepro.permission;

import android.content.Intent;

public enum CaptureHolder {
    INSTANCE; // 单例模式

    public volatile Intent captureIntent;

    CaptureHolder() {
        this.captureIntent = null; // 在 APRequestCaptureActivity 中赋值
    }
}
