package com.aimline.pro.helper.compat;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationChannelGroup;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.Constants;

import java.util.List;

import mirror.android.content.pm.ParceledListSlice;

public class NotificationChannelCompat {
    public static final String DAEMON_ID = Constants.NOTIFICATION_DAEMON_CHANNEL;
    public static final String DEFAULT_ID = Constants.NOTIFICATION_CHANNEL;

    public static boolean enable(){
        if(android.os.Build.VERSION.SDK_INT > Build.VERSION_CODES.O){
            return PCore.get().getTargetSdkVersion() >= android.os.Build.VERSION_CODES.O;
        }
        return false;
    }

    @TargetApi(Build.VERSION_CODES.O)
    public static void checkOrCreateChannel(Context context, String channelId, String name) {
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager manager = (NotificationManager) context.getSystemService(
                    Context.NOTIFICATION_SERVICE);
            if (manager == null) { // lds
                return;
            }
            int importance = NotificationManager.IMPORTANCE_LOW;
            if (TextUtils.equals(channelId, NotificationChannelCompat.DEFAULT_ID)) {
                importance = NotificationManager.IMPORTANCE_HIGH;
            }

            NotificationChannel channel = manager.getNotificationChannel(channelId);
            if (channel == null) {
                createNotificationChannel(channelId, name, importance, manager); // 4.0.2
                return;
            }

            if (channel.getImportance() != importance) { // 4.0.2
                manager.deleteNotificationChannel(channelId);
                NotificationChannelCompat.createNotificationChannel(channelId, name, importance, manager);
            }
        }
    }

    // lds
    @TargetApi(26)
    private static void createNotificationChannel(String channelId, String name, int importance, NotificationManager mgr) {
        NotificationChannel channel = new NotificationChannel(channelId, name, importance);
        channel.setDescription("Compatibility of old versions");
        channel.setSound(null, null);
        channel.setShowBadge(false);
        try {
            mgr.createNotificationChannel(channel);
        }catch (Throwable e){
            e.printStackTrace();
        }
    }


    public static Notification.Builder createBuilder(Context context, String channelId){
        if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                 && context.getApplicationInfo().targetSdkVersion >= android.os.Build.VERSION_CODES.O) { // lds在4.0.2改动，因为守护service起得比较早，所以getTargetSdkVersion可能为-1
            return new Notification.Builder(context, channelId);
        }else{
            return new Notification.Builder(context);
        }
    }

    // lds
    @SuppressLint({"NewApi"})
    public static void updateChannelGroups(Object obj) {
        if (obj.getClass() == ParceledListSlice.TYPE) {
            List<NotificationChannelGroup> notificationChannelGroups = ((NotificationManager) PCore.get().getContext().getSystemService(Context.NOTIFICATION_SERVICE)).getNotificationChannelGroups();
            List<?> parceledList = ParceledListSlice.getList.call(obj, new Object[0]);
            if (notificationChannelGroups != null && parceledList != null) {
                for (Object v1: parceledList) {
                    NotificationChannel channel = (NotificationChannel)v1;
                    if (channel.getGroup() == null) {
                        continue;
                    }
                    boolean isMatch = false;
                    for (NotificationChannelGroup group : notificationChannelGroups) {
                        if (group.getId().equals(channel.getGroup())) {
                            isMatch = true;
                            break;
                        }
                    }
                    if (!isMatch) {
                        channel.setGroup(null);
                    }
                }
            }
        }
    }
}
