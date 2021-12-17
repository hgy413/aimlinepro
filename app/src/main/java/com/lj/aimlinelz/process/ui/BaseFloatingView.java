package com.lj.aimlinelz.process.ui;

import android.content.Context;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.hjq.permissions.Permission;
import com.hjq.permissions.XXPermissions;
import com.lj.aimlinelz.MainApp;

public abstract class BaseFloatingView extends FrameLayout {

    protected WindowManager.LayoutParams mLayoutParams;

    public abstract void initLayoutParams();

    public BaseFloatingView(@NonNull Context context) {
        super(context);
        mLayoutParams = null;
        initLayoutParams();
    }

    public void removeView() {
        boolean isFloat = XXPermissions.isGranted(MainApp.getApp(), Permission.SYSTEM_ALERT_WINDOW);
        if (isFloat) {
            MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).removeView(this));
        }
    }

    public void showOrHideView() {
        boolean isFloat = XXPermissions.isGranted(MainApp.getApp(), Permission.SYSTEM_ALERT_WINDOW);
        if (isFloat) {
            if (this.getParent() != null) {
                MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).removeView(this));
            }

            if (this.mLayoutParams != null) {
                MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).addView(this, this.mLayoutParams));
            }
        }
    }

    public void updateView() {
        boolean isFloat = XXPermissions.isGranted(MainApp.getApp(), Permission.SYSTEM_ALERT_WINDOW);
        if (isFloat) {
            MainApp.getApp().post(() -> MyWindowManager.getInstance(MainApp.getApp()).updateView(this, this.mLayoutParams));
        }
    }
}
