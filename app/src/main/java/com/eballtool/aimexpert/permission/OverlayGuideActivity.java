package com.eballtool.aimexpert.permission;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;

import com.eballtool.aimexpert.R;
import com.eballtool.aimexpert.activity.BaseActivity;
import com.eballtool.aimexpert.utils.DeviceUtils;

public class OverlayGuideActivity extends BaseActivity {

    private LinearLayout tokmask = null;
    private TextView subtitle = null;
    private TextView overlayhint = null;

    public static void start(Context context) {
        Intent intent = new Intent(context, OverlayGuideActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.ae_activity_overlay_guide_samsung);

        WindowManager.LayoutParams layoutParams = getWindow().getAttributes();
        layoutParams.width = getResources().getDisplayMetrics().widthPixels;
        setFinishOnTouchOutside(false);
        getWindow().setAttributes(layoutParams);
        setFullScreenModeSafe();
        tokmask = findViewById(R.id.top_mask);
        subtitle = findViewById(R.id.app_subtitle);
        overlayhint = findViewById(R.id.overlay_hint);
        overlayhint.setText(Html.fromHtml(getString(R.string.request_draw_over_other_apps_permission)));
        if (DeviceUtils.isSamsung()) {
            float density = Resources.getSystem().getDisplayMetrics().density;
            if (Build.VERSION.SDK_INT >= 28) {
                subtitle.setVisibility(View.VISIBLE);
                tokmask.setPadding((int) (88.0f * density), (int) (106.0f * density), 0, (int) (density * 13.0f));
            } else {
                subtitle.setVisibility(View.GONE);
                tokmask.setPadding((int) (88.0f * density), (int) (106.0f * density), 0, (int) (density * 8.0f));
            }
        }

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
