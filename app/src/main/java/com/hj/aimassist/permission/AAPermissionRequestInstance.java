package com.hj.aimassist.permission;

import com.hj.aimassist.AAMainApp;

public class AAPermissionRequestInstance {
    private static AAPermissionRequestInstance instance;
    public PermissionResultCallBack callBack;

    public interface PermissionResultCallBack {
        void onFailed();

        void onOk();
    }

    public static AAPermissionRequestInstance getInstance() {
        if (instance == null) {
            synchronized (AAPermissionRequestInstance.class) {
                if (instance == null) {
                    instance = new AAPermissionRequestInstance();
                }
            }
        }
        return instance;
    }

    public void requestCapture(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        AARequestCaptureActivity.start(AAMainApp.getApp());
    }

    public void checkPermiss(PermissionResultCallBack callBack) {
        this.callBack = callBack;
        if (!AAPermissionUtils.isEnableCapture()) {
            AARequestCaptureActivity.start(AAMainApp.getApp());
        } else if (!AAPermissionUtils.isEnableFloat(AAMainApp.getApp())) {
            AARequestOverlayActivity.start(AAMainApp.getApp());
        } else if (callBack != null) {
            callBack.onOk();
        }
    }

    public void checkPermiss() {
        if (AAPermissionUtils.isEnableFloat(AAMainApp.getApp())) {
            if (callBack != null) {
                callBack.onOk();
            }
        } else {
            AARequestOverlayActivity.start(AAMainApp.getApp());
        }
    }
}
