package com.hj.aimassist.permission;

import android.content.Intent;

public enum AACaptureHolder {
    INSTANCE; // 单例模式

    public volatile Intent captureIntent;

    AACaptureHolder() {
        this.captureIntent = null; // 在 AARequestCaptureActivity 中赋值
    }
}
