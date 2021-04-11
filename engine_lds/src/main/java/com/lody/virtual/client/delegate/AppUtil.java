package com.lody.virtual.client.delegate;

import android.app.Notification;
import android.text.TextUtils;

import com.lody.virtual.client.VClient;

// lds
public class AppUtil {
    public static final String PACKAGE_LINE = "jp.naver.line.android";
    public static final String PACKAGE_WHATSAPP = "com.whatsapp";
    public static final String PACKAGE_WHATSAPP_W4B = "com.whatsapp.w4b";
    public static boolean isenable = true;
    public static final String PACKAGE_TWITTER = "com.twitter.android";

    public static boolean isLineApp(Notification notification, String pkgName) {
        if ((AppUtil.isenable) && ("jp.naver.line.android".equals(pkgName))) {
            int v4 = VClient.get().getCurrentApplication().getResources().getIdentifier("common_google_play_services_notification_ticker", "string", "jp.naver.line.android");
            if (v4 > 0) {
                String v4_1 = VClient.get().getCurrentApplication().getResources().getString(v4);
                return (TextUtils.isEmpty(v4_1)) || !v4_1.equals(notification.tickerText) ? false : true;
            }
        }

        return false;
    }

    public static boolean isTwitter(String pkaName) {
        return "com.twitter.android".equals(pkaName);
    }

    public static boolean isWhatsApp(String pkgName) {
        return (TextUtils.equals(pkgName, "com.whatsapp")) || (TextUtils.equals(pkgName, "com.whatsapp.w4b")) ? true : false;
    }
}
