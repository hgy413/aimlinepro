package com.eballtool.aimexpert.permission;

import android.content.Intent;

public enum CaptureHolder {
    INSTANCE; // 单例模式

    public volatile Intent captureIntent;

    CaptureHolder() {
        this.captureIntent = null; // 在 RequestCaptureActivity 中赋值
    }
}
