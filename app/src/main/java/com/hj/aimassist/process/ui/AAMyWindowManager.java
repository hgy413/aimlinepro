package com.hj.aimassist.process.ui;

import android.content.Context;
import android.view.View;
import android.view.WindowManager;

import com.hj.aimassist.utils.AAMLog;

public class AAMyWindowManager {
    private static AAMyWindowManager instance;
    private WindowManager mWindowManager;
    public static AAMyWindowManager getInstance(Context context) {
        if (null == instance) {
            synchronized (AAMyWindowManager.class) {
                if (instance == null) {
                    instance = new AAMyWindowManager(context);
                }
            }
        }
        return instance;
    }

    public AAMyWindowManager(Context context) {
        mWindowManager = (WindowManager)context.getSystemService(Context.WINDOW_SERVICE);
    }

    public void removeView(View view) {
        try {
            mWindowManager.removeViewImmediate(view);
        } catch (Exception e) {
            AAMLog.e("", e.toString());
        }
    }

    public void addView(View view, WindowManager.LayoutParams layoutParams) {
        try {
            if (view.getWindowToken() == null) {
                mWindowManager.addView(view, layoutParams);
            }
        } catch (Exception e) {
            AAMLog.e("", e.toString());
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
            AAMLog.e("", e.toString());
        }
    }
}
