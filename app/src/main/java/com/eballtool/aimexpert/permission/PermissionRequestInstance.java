package com.eballtool.aimexpert.permission;

import com.eballtool.aimexpert.MainApp;

public class PermissionRequestInstance {
    private static PermissionRequestInstance instance;
    public PermissionResultCallBack callBack;

    public interface PermissionResultCallBack {
        void onFailed();

        void onOk();
    }

    public static PermissionRequestInstance getInstance() {
        if (instance == null) {
            synchronized (PermissionRequestInstance.class) {
                if (instance == null) {
                    instance = new PermissionRequestInstance();
                }
            }
        }
        return instance;
    }

    public void requestCapture(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        RequestCaptureActivity.start(MainApp.getApp());
    }

    public void checkPermiss(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        if (!PermissionUtils.isEnableCapture()) {
            RequestCaptureActivity.start(MainApp.getApp());
        } else if (!PermissionUtils.isEnableFloat(MainApp.getApp())) {
            RequestOverlayActivity.start(MainApp.getApp());
        } else if (callBack != null) {
            callBack.onOk();
        }
    }

    public void checkPermiss() {
        if (PermissionUtils.isEnableFloat(MainApp.getApp())) {
            if (callBack != null) {
                callBack.onOk();
            }
        } else {
            RequestOverlayActivity.start(MainApp.getApp());
        }
    }
}
