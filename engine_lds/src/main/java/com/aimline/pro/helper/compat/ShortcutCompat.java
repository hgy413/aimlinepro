package com.aimline.pro.helper.compat;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.text.TextUtils;

import java.util.Arrays;
import java.util.List;

public class ShortcutCompat { // 4.0.2
    public static String getTag(String packageName, int userId) {
        return packageName + "@" + userId;
    }

    public static boolean removeShortcut(Context context, Intent intent, String strTag, String strLabel) {
        if (Build.VERSION.SDK_INT >= 26) {
            ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);
            if (shortcutManager != null) {
                List v4 = shortcutManager.getPinnedShortcuts();
                if (v4.size() > 0) {
                    for (Object v6 : v4) {
                        if (!TextUtils.equals(strTag, ((ShortcutInfo) v6).getId())) {
                            continue;
                        }

                        shortcutManager.removeDynamicShortcuts(Arrays.asList(new String[]{strTag}));
                    }
                }
            }
        } else {
            Intent v5 = new Intent();
            v5.putExtra("android.intent.extra.shortcut.INTENT", intent);
            v5.putExtra("android.intent.extra.shortcut.NAME", strLabel);
            v5.putExtra("duplicate", true);
            v5.setAction("com.android.launcher.action.UNINSTALL_SHORTCUT");
            context.sendBroadcast(v5);
        }

        return true;
    }

    public static boolean updateShortcut(Context context, Intent shortcutIntent, String strTag, String strLabel, Bitmap icon, boolean isUpdate) {
        if ((isUpdate) && !ShortcutCompat.isShortcutExist(context, shortcutIntent, strTag)) {
            return false;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ShortcutInfo likeShortcut;
            likeShortcut = new ShortcutInfo.Builder(context, strTag)
                    .setLongLabel(strLabel)
                    .setShortLabel(strLabel)
                    .setIcon(Icon.createWithBitmap(icon))
                    .setIntent(shortcutIntent)
                    .build();
            ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);
            if (shortcutManager != null) {
                List<ShortcutInfo> list = shortcutManager.getPinnedShortcuts();
                if (list.size() > 0) {
                    for (ShortcutInfo sif : list) {
                        if (!TextUtils.equals(strTag, sif.getId()) || (TextUtils.equals(strLabel, sif.getShortLabel()))) {
                            continue;
                        }
                        shortcutManager.updateShortcuts(Arrays.asList(new ShortcutInfo[]{likeShortcut}));
                    }
                }
            }
        } else {
            // todo 4.0.2 这个不重要，先不逆了
        }
        return true;
    }

    public static boolean isShortcutExist(Context context, Intent intent, String strId) {
        if (Build.VERSION.SDK_INT >= 26) {
            ShortcutManager shortcutManager = context.getSystemService(ShortcutManager.class);
            if (shortcutManager != null) {
                List<ShortcutInfo> list = shortcutManager.getPinnedShortcuts();
                if (list.size() <= 0) {
                    return false;
                }
                for (ShortcutInfo sif : list) {
                    if (TextUtils.equals(strId, sif.getId())) {
                        return true;
                    }
                }
            }
            return false;
        }
        return isShortcutExistBefore(context, intent);
    }

    public static boolean isShortcutExistBefore(Context context, Intent intent) {
       // todo 4.0.2 这个不重要，先不逆了
        return false;
    }

}
