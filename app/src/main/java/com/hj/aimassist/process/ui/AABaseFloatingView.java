package com.hj.aimassist.process.ui;

import android.content.Context;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.hj.aimassist.AAMainApp;

public abstract class AABaseFloatingView extends FrameLayout {

    protected WindowManager.LayoutParams mLayoutParams;

    public abstract void initLayoutParams();

    public AABaseFloatingView(@NonNull Context context) {
        super(context);
        mLayoutParams = null;
        initLayoutParams();
    }

    public void removeView() {
        AAMainApp.getApp().post(() -> AAMyWindowManager.getInstance(AAMainApp.getApp()).removeView(this));
    }

    public void showOrHideView() {
        if (this.getParent() != null) {
            AAMainApp.getApp().post(() -> AAMyWindowManager.getInstance(AAMainApp.getApp()).removeView(this));
        }

        if (this.mLayoutParams != null) {
            AAMainApp.getApp().post(() -> AAMyWindowManager.getInstance(AAMainApp.getApp()).addView(this, this.mLayoutParams));
        }
    }

    public void updateView() {
        AAMainApp.getApp().post(() -> AAMyWindowManager.getInstance(AAMainApp.getApp()).updateView(this, this.mLayoutParams));
    }
}
