package com.hj.aimassist.utils;

import android.content.Context;
import android.os.Bundle;

import com.hj.aimassist.AAMainApp;
import com.google.firebase.analytics.FirebaseAnalytics;

public class AAReportUtils {
    private static volatile AAReportUtils instance;
    private static FirebaseAnalytics mFirebaseAnalytics;

    public static AAReportUtils getInstance() {
        if (null == instance) {
            synchronized (AAReportUtils.class) {
                if (null == instance) {
                    instance = new AAReportUtils();
                }
            }
        }
        return instance;
    }

    private AAReportUtils() {
        Context context = AAMainApp.getApp();
        mFirebaseAnalytics = FirebaseAnalytics.getInstance(context);
    }

    public void report(String key, Bundle value) {
        if (value == null) {
            value = new Bundle();
        }
        mFirebaseAnalytics.logEvent(key, value);
    }
}
