package com.lj.aimlinepro.utils;

import android.util.Log;

import java.net.URL;
import java.net.URLConnection;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class APTimeUtils {
    private static final String TAG = "APTimeUtils";
    private static volatile APTimeUtils instance;
    public static APTimeUtils getInstance() {
        if (instance == null) {
            synchronized (APTimeUtils.class) {
                if (instance == null) {
                    instance = new APTimeUtils();
                }
            }
        }
        return instance;
    }

    long mInitNetTime = 0;
    public void init() {
        new Thread(() -> {
            try {
                if (mInitNetTime == 0) {
                    URL url = new URL("https://www.bing.com");
                    URLConnection urlConnection = url.openConnection();
                    urlConnection.connect();
                    mInitNetTime = urlConnection.getDate();
                    Date date = new Date(urlConnection.getDate());
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd-HH:mm:ss", Locale.CHINA);
                    String dateString = dateFormat.format(date);
                    Log.e(TAG, dateString);
                }
            } catch (Throwable e) {
                Log.e(TAG, e.toString());
            }
        }).start();
    }

    public long getNetTime() {
        return mInitNetTime;
    }
}
