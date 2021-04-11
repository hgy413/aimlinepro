package com.lj.aimlinepro.process.ui;

import android.content.Context;
import android.view.View;
import android.view.WindowManager;

import com.lj.aimlinepro.utils.APMLog;

public class APMyWindowManager {
    private static APMyWindowManager instance;
    private WindowManager mWindowManager;
    public static APMyWindowManager getInstance(Context context) {
        if (null == instance) {
            synchronized (APMyWindowManager.class) {
                if (instance == null) {
                    instance = new APMyWindowManager(context);
                }
            }
        }
        return instance;
    }

    public APMyWindowManager(Context context) {
        mWindowManager = (WindowManager)context.getSystemService(Context.WINDOW_SERVICE);
    }

    public void removeView(View view) {
        try {
            mWindowManager.removeViewImmediate(view);
        } catch (Exception e) {
            APMLog.e("", e.toString());
        }
    }

    public void addView(View view, WindowManager.LayoutParams layoutParams) {
        try {
            if (view.getWindowToken() == null) {
                mWindowManager.addView(view, layoutParams);
            }
        } catch (Exception e) {
            APMLog.e("", e.toString());
            try {
                mWindowManager.removeViewImmediate(view);
            } catch (Exception ex) {
                //
            }
            try {
                mWindowManager.addView(view, layoutParams);
            } catch (Throwable ignore) {
                //
            }
        }
    }

    public void updateView(View view, WindowManager.LayoutParams layoutParams) {
        try {
            mWindowManager.updateViewLayout(view, layoutParams);
        } catch (Exception e) {
            APMLog.e("", e.toString());
        }
    }
}
