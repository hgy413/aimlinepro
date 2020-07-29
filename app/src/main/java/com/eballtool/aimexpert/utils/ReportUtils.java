package com.eballtool.aimexpert.utils;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;

import com.eballtool.aimexpert.MainApp;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.umeng.analytics.MobclickAgent;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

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
        try {
            if (value.isEmpty()) {
                MobclickAgent.onEvent(MainApp.getApp(), key);
            } else {
                Map<String, String> map = bundleToMap(value);
                MobclickAgent.onEvent(MainApp.getApp(), key, map);
            }
        } catch (Throwable ignore) {
            //
        }
        mFirebaseAnalytics.logEvent(key, value);
    }

    private Map<String, String> bundleToMap(Bundle bundle) {
        Map<String, String> map = new HashMap<>();
        Set<String> ks = bundle.keySet();
        for (String key : ks) {
            map.put(key, bundle.getString(key));
        }
        return map;
    }
}
