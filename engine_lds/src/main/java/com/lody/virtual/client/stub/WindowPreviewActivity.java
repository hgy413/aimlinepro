package com.lody.virtual.client.stub;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.TextView;

import com.lody.virtual.R;
import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.helper.utils.VLog;

import java.util.Arrays;
import java.util.List;

import mirror.android.graphics.drawable.LayerDrawable;

/**
 *
 */
public class WindowPreviewActivity extends Activity {

    private long startTime;
    public static final List<String> mAppList = Arrays.asList(new String[]{"com.whatsapp", "com.instagram.android", "com.facebook.orca"});

    public static void previewActivity(int userId, ActivityInfo info) {
        Context context = VirtualCore.get().getContext();
        Intent windowBackgroundIntent = new Intent(context, WindowPreviewActivity.class);
        windowBackgroundIntent.putExtra("_VA_|user_id", userId);
        windowBackgroundIntent.putExtra("_VA_|activity_info", info);
        windowBackgroundIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        windowBackgroundIntent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        context.startActivity(windowBackgroundIntent);
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        startTime = System.currentTimeMillis();
        overridePendingTransition(0, 0);
        super.onCreate(savedInstanceState);
        Intent intent = getIntent();
        if (intent == null) {
            finish();
            return;
        }
        ActivityInfo info = intent.getParcelableExtra("_VA_|activity_info");
        int userId = intent.getIntExtra("_VA_|user_id", -1);
        if (info == null || userId == -1) {
            finish();
        } else {
            initPreview(info.packageName);
        }
    }

    private boolean isDrawableBroken(Drawable drawable) {
        if (LayerDrawable.TYPE.isInstance(drawable) && LayerDrawable.isProjected != null) {
            try {
                LayerDrawable.isProjected.callWithException(drawable);
                return true;
            } catch (Throwable throwable) {
                VLog.e("WindowPreviewActivity", "Bad preview background!", throwable);
                return false;
            }
        }
        return true;
    }

    @Override
    public void onBackPressed() {
        long time = System.currentTimeMillis();
        if (time - startTime > 5000L) {
            finish();
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        finish();
    }

    // lds
    private void initPreview(String packageName) {
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.WHITE));
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        lp.dimAmount = 0.4f;
        getWindow().setAttributes(lp);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        if (packageName == null) {
            return;
        }
        PackageManager pm = VirtualCore.get().getUnHookPackageManager();
        Drawable iconDrawable = null;
        CharSequence strLabel = null;
        try {
            CharSequence label = pm.getPackageInfo(packageName, 0).applicationInfo.loadLabel(pm);
            iconDrawable = pm.getPackageInfo(packageName, 0).applicationInfo.loadIcon(pm);
            if (label != null) {
                strLabel = label.toString();
            }
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        if (!TextUtils.isEmpty(strLabel) && iconDrawable != null) {
            this.setContentView(R.layout.activity_window_preview);
            ((TextView)findViewById(R.id.tv_open_text)).setText(strLabel);
            ((ImageView)findViewById(R.id.iv_loading)).setImageDrawable(iconDrawable);
        }
    }
}
