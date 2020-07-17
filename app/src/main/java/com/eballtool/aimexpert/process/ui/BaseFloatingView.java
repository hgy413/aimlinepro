package com.eballtool.aimexpert.process.ui;

import android.content.Context;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.eballtool.aimexpert.MainApp;

public abstract class BaseFloatingView extends FrameLayout {

    protected WindowManager.LayoutParams mLayoutParams;

    public abstract void initLayoutParams();

    public BaseFloatingView(@NonNull Context context) {
        super(context);
        mLayoutParams = null;
        initLayoutParams();
    }

    public void removeView() {
        MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).removeView(this));
    }

    public void showOrHideView() {
        if (this.getParent() != null) {
            MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).removeView(this));
        }

        if (this.mLayoutParams != null) {
            MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).addView(this, this.mLayoutParams));
        }
    }

    public void updateView() {
        MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).updateView(this, this.mLayoutParams));
    }
}
