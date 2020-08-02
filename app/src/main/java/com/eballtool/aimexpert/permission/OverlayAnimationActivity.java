package com.eballtool.aimexpert.permission;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.MotionEvent;
import android.view.WindowManager;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.activity.BaseActivity;

public class OverlayAnimationActivity extends BaseActivity {

    public static void start(Context context) {
        Intent intent = new Intent(context, OverlayAnimationActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ae_activity_overlay_anim);
        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.width = getResources().getDisplayMetrics().widthPixels;
        setFinishOnTouchOutside(false);
        getWindow().setAttributes(layoutParams);
        setFullScreenModeSafe();

        // 循环检测
        check();
        new Handler().postDelayed(() -> {
            if (!isFinishing() && !isDestroyed()) {
                finish();
                overridePendingTransition(0, 0);
            }
        }, 20000L);
    }


    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getAction();
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            finish();
            overridePendingTransition(0, 0);
        }

        return super.onTouchEvent(event);
    }

    private void check() {
        if(!isFinishing() && !isDestroyed()) {
            if(PermissionUtils.isEnableFloat(this)) {
                finish();
                return;
            }

            new Handler().postDelayed(() -> check(), 300L);
        }
    }

}
