package com.eballtool.aimexpert.permission;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Bundle;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.MainApp;
import com.eballtool.aimexpert.activity.BaseActivity;
import com.eballtool.aimexpert.utils.Contant;
import com.eballtool.aimexpert.utils.ReportUtils;

public class RequestCaptureActivity extends BaseActivity {

    private static final int REQUEST_MEDIA_PROJECTION = 101;

    private MediaProjectionManager mediaProjectionManager;

    public static void start(Context context) {
        Intent intent = new Intent(context, RequestCaptureActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ReportUtils.getInstance().report(Contant.permission_screen_start, null);
        mediaProjectionManager = (MediaProjectionManager) MainApp.getApp().getSystemService(Context.MEDIA_PROJECTION_SERVICE);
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
            ReportUtils.getInstance().report(Contant.permission_screen_ok, null);
            CaptureHolder.INSTANCE.captureIntent = data;
            PermissionRequestInstance.getInstance().checkPermiss();
        } else {
            if (PermissionRequestInstance.getInstance().callBack != null) {
                PermissionRequestInstance.getInstance().callBack.onFailed();
                PermissionRequestInstance.getInstance().callBack = null;
            }
        }
        finish();
        overridePendingTransition(0, 0);
    }
}
