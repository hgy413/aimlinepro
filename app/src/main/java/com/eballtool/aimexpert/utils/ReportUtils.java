package com.eballtool.aimexpert.utils;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;

import com.eballtool.aimexpert.MainApp;
import com.google.firebase.analytics.FirebaseAnalytics;

public class ReportUtils {
    private static volatile ReportUtils instance;
    private static FirebaseAnalytics mFirebaseAnalytics;


    public static ReportUtils getInstance() {
        if (null == instance) {
            synchronized (ReportUtils.class) {
                if (null == instance) {
                    instance = new ReportUtils();
                }
            }
        }
        return instance;
    }

    private ReportUtils() {
        Context context = MainApp.getApp();
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(context);
    }

    public void report(String key, Bundle value) {
        if (value == null) {
            value = new Bundle();
        }
        mFirebaseAnalytics.logEvent(key, value);
    }
}
