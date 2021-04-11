package com.lj.aimlinepro.process.ui;

import android.content.Context;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.lj.aimlinepro.APMainApp;

public abstract class APBaseFloatingView extends FrameLayout {

    protected WindowManager.LayoutParams mLayoutParams;

    public abstract void initLayoutParams();

    public APBaseFloatingView(@NonNull Context context) {
        super(context);
        mLayoutParams = null;
        initLayoutParams();
    }

    public void removeView() {
        APMainApp.getApp().post(() -> APMyWindowManager.getInstance(APMainApp.getApp()).removeView(this));
    }

    public void showOrHideView() {
        if (this.getParent() != null) {
            APMainApp.getApp().post(() -> APMyWindowManager.getInstance(APMainApp.getApp()).removeView(this));
        }

        if (this.mLayoutParams != null) {
            APMainApp.getApp().post(() -> APMyWindowManager.getInstance(APMainApp.getApp()).addView(this, this.mLayoutParams));
        }
    }

    public void updateView() {
        APMainApp.getApp().post(() -> APMyWindowManager.getInstance(APMainApp.getApp()).updateView(this, this.mLayoutParams));
    }
}
