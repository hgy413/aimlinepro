package com.aimassist.pro.client.stub;

import android.annotation.TargetApi;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.Build;

import com.aimassist.pro.R;
import com.aimassist.pro.client.core.AAEngine;

import static android.content.Context.NOTIFICATION_SERVICE;

@TargetApi(Build.VERSION_CODES.O)
public class ForegroundNotificationUtil {
    public static final String NOTIFICATION_CHANNEL_ID = "foreground_channel_id_2";

    public static void startNotificationForService(Service service, int notificationId) {
        try {
            // 设置点击通知跳转的Intent
            Intent nfIntent = service.getPackageManager().getLaunchIntentForPackage(service.getPackageName());
            // 最后一个参数可以为PendingIntent.FLAG_CANCEL_CURRENT 或者 PendingIntent.FLAG_UPDATE_CURRENT
            PendingIntent pendingIntent = PendingIntent.getActivity(service.getApplicationContext(), 0, nfIntent, PendingIntent.FLAG_CANCEL_CURRENT);
            Drawable icon = getIcon(service);
            Bitmap iconBitmap = drawableToBitmap(icon);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                NotificationChannel channel = new NotificationChannel(NOTIFICATION_CHANNEL_ID, service.getString(R.string.notification_channel_name), NotificationManager.IMPORTANCE_LOW);
                channel.setDescription(service.getString(R.string.notification_channel_des));
                channel.enableLights(false);
                channel.enableVibration(false);
                channel.setShowBadge(false);
                NotificationManager nm = ((NotificationManager) service.getSystemService(NOTIFICATION_SERVICE));
                if (nm != null) {
                    nm.createNotificationChannel(channel);
                }
                Notification notification = new Notification.Builder(service.getApplicationContext(), NOTIFICATION_CHANNEL_ID)
                        .setContentIntent(pendingIntent)  // 设置点击跳转界面
                        .setContentTitle(service.getString(AAEngine.getConfig().getNotificationTitleResId())) // 设置下拉列表里的标题
                        .setContentText(service.getString(AAEngine.getConfig().getNotificationContentResId())) // 设置详细内容
                        .setSmallIcon(Icon.createWithBitmap(iconBitmap))
                        .setLargeIcon(iconBitmap)
                        .build();
                service.startForeground(notificationId, notification);
            }
        } catch (Throwable e) {
            //
        }
    }

    private static Drawable getIcon(Context context) {
        return context.getResources().getDrawable(
                AAEngine.getConfig().getNotificationIconResId(),
                context.getTheme()
        );
    }

    private static Bitmap drawableToBitmap(Drawable drawable) {
        if (drawable instanceof BitmapDrawable) {
            return ((BitmapDrawable) drawable).getBitmap();
        }

        int width = drawable.getIntrinsicWidth();
        width = width > 0 ? width : 1;
        int height = drawable.getIntrinsicHeight();
        height = height > 0 ? height : 1;

        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        drawable.setBounds(0, 0, canvas.getWidth(), canvas.getHeight());
        drawable.draw(canvas);

        return bitmap;
    }
}
