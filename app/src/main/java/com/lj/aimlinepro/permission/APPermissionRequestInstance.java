package com.lj.aimlinepro.permission;

import com.lj.aimlinepro.APMainApp;

public class APPermissionRequestInstance {
    private static APPermissionRequestInstance instance;
    public PermissionResultCallBack callBack;

    public interface PermissionResultCallBack {
        void onFailed();

        void onOk();
    }

    public static APPermissionRequestInstance getInstance() {
        if (instance == null) {
            synchronized (APPermissionRequestInstance.class) {
                if (instance == null) {
                    instance = new APPermissionRequestInstance();
                }
            }
        }
        return instance;
    }

    public void requestCapture(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        APRequestCaptureActivity.start(APMainApp.getApp());
    }

    public void checkPermiss(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        if (!APPermissionUtils.isEnableCapture()) {
            APRequestCaptureActivity.start(APMainApp.getApp());
        } else if (!APPermissionUtils.isEnableFloat(APMainApp.getApp())) {
            APRequestOverlayActivity.start(APMainApp.getApp());
        } else if (callBack != null) {
            callBack.onOk();
        }
    }

    public void checkPermiss() {
        if (APPermissionUtils.isEnableFloat(APMainApp.getApp())) {
            if (callBack != null) {
                callBack.onOk();
            }
        } else {
            APRequestOverlayActivity.start(APMainApp.getApp());
        }
    }
}
