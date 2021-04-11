package com.lj.aimlinepro.permission;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.lj.aimlinepro.APMainApp;
import com.lj.aimlinepro.activity.APBaseActivity;
import com.lj.aimlinepro.utils.APContant;
import com.lj.aimlinepro.utils.APReportUtils;

public class APRequestCaptureActivity extends APBaseActivity {

    private static final int REQUEST_MEDIA_PROJECTION = 101;

    private MediaProjectionManager mediaProjectionManager;

    public static void start(Context context) {
        Intent intent = new Intent(context, APRequestCaptureActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        APReportUtils.getInstance().report(APContant.permission_screen_start, null);
        mediaProjectionManager = (MediaProjectionManager) APMainApp.getApp().getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        try {
            startActivityForResult(mediaProjectionManager.createScreenCaptureIntent(), REQUEST_MEDIA_PROJECTION);
        } catch (Exception e) {
            e.printStackTrace();
        }
        overridePendingTransition(0, 0);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (REQUEST_MEDIA_PROJECTION == requestCode && resultCode == RESULT_OK && null != data) {
            APReportUtils.getInstance().report(APContant.permission_screen_ok, null);
            APCaptureHolder.INSTANCE.captureIntent = data;
            APPermissionRequestInstance.getInstance().checkPermiss();
        } else {
            if (APPermissionRequestInstance.getInstance().callBack != null) {
                APPermissionRequestInstance.getInstance().callBack.onFailed();
                APPermissionRequestInstance.getInstance().callBack = null;
            }
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
