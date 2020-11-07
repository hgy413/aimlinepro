package com.hj.aimassist.permission;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.activity.AABaseActivity;
import com.hj.aimassist.utils.AAContant;
import com.hj.aimassist.utils.AAReportUtils;

public class AARequestCaptureActivity extends AABaseActivity {

    private static final int REQUEST_MEDIA_PROJECTION = 101;

    private MediaProjectionManager mediaProjectionManager;

    public static void start(Context context) {
        Intent intent = new Intent(context, AARequestCaptureActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AAReportUtils.getInstance().report(AAContant.permission_screen_start, null);
        mediaProjectionManager = (MediaProjectionManager) AAMainApp.getApp().getSystemService(Context.MEDIA_PROJECTION_SERVICE);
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
            AAReportUtils.getInstance().report(AAContant.permission_screen_ok, null);
            AACaptureHolder.INSTANCE.captureIntent = data;
            AAPermissionRequestInstance.getInstance().checkPermiss();
        } else {
            if (AAPermissionRequestInstance.getInstance().callBack != null) {
                AAPermissionRequestInstance.getInstance().callBack.onFailed();
                AAPermissionRequestInstance.getInstance().callBack = null;
            }
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
