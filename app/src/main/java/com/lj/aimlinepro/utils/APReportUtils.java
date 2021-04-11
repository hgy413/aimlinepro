package com.lj.aimlinepro.utils;

import android.content.Context;
import android.os.Bundle;

import com.lj.aimlinepro.APMainApp;
import com.google.firebase.analytics.FirebaseAnalytics;

public class APReportUtils {
    private static volatile APReportUtils instance;
    private static FirebaseAnalytics mFirebaseAnalytics;

    public static APReportUtils getInstance() {
        if (null == instance) {
            synchronized (APReportUtils.class) {
                if (null == instance) {
                    instance = new APReportUtils();
                }
            }
        }
        return instance;
    }

    private APReportUtils() {
        Context context = APMainApp.getApp();
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(context);
    }

    public void report(String key, Bundle value) {
        if (value == null) {
            value = new Bundle();
        }
        mFirebaseAnalytics.logEvent(key, value);
    }
}
