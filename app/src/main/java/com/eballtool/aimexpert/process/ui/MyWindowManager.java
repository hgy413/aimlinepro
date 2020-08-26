package com.eballtool.aimexpert.process.ui;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;

import com.eballtool.aimexpert.utils.MLog;

public class MyWindowManager {
    private static MyWindowManager instance;
    private WindowManager mWindowManager;
    public static MyWindowManager getInstance(Context context) {
        if (null == instance) {
            synchronized (MyWindowManager.class) {
                if (instance == null) {
                    instance = new MyWindowManager(context);
                }
            }
        }
        return instance;
    }

    public MyWindowManager(Context context) {
        mWindowManager = (WindowManager)context.getSystemService(Context.WINDOW_SERVICE);
    }

    public void removeView(View view) {
        try {
            mWindowManager.removeViewImmediate(view);
        } catch (Exception e) {
            MLog.e("", e.toString());
        }
    }

    public void addView(View view, WindowManager.LayoutParams layoutParams) {
        try {
            if (view.getWindowToken() == null) {
                mWindowManager.addView(view, layoutParams);
            }
        } catch (Exception e) {
            MLog.e("", e.toString());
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
            MLog.e("", e.toString());
        }
    }
}
