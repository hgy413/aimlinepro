package com.hj.aimassist.engine;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import com.aimexpert.engine.client.ipc.VDeviceManager;
import com.aimexpert.engine.client.ipc.VirtualEngineCall;
import com.aimexpert.engine.helper.Keep;
import com.aimexpert.engine.remote.VDeviceConfig;
import com.hj.aimassist.AAMainApp;
import com.hj.aimassist.utils.AAMLog;

@Keep
public class VBoxHelper {
    private static final String TAG = "VBoxHelper";

    static boolean isInitHook = false;
    public static void AimHook(ClassLoader classLoader) {
        if (!isInitHook) {
            isInitHook = true;
            VDeviceManager.get().updateDeviceConfig(0, VDeviceConfig.random()); // 每个进程只随机化一次
        }
    }

    // -----------------------------------------------
    public static boolean isAppInstalled(String pkgName) {
        boolean ret = false;
        if (!TextUtils.isEmpty(pkgName)) {
            if (pkgName.equalsIgnoreCase("com.miniclip.eightballpool")) { // 防止自己检测自己
                return true;
            }
            if (pkgName.equalsIgnoreCase("com.eballtool.aimexpert")) {
                return false;
            }
            ret = real_isAppInstalled(pkgName);
            if (ret == true) {
                AAMLog.e(TAG, "pkgName: " + pkgName + " isAppInstalled");
            }
        }
        return ret;
    }

    public static String deviceID(String orgRet) {
        try {
            String uniqueID = VDeviceManager.get().getDeviceConfig(0).androidId;
            Log.e(TAG, "uniqueID:" + uniqueID);
            return uniqueID;
        } catch (Exception e) {
        }
        return orgRet;
    }

    // false表示不弹框，true表示原始弹框
    public static boolean showMessageBox(int msgId, String title, String message, boolean cancelable, String[] buttonTitles) {
        try {
            AAMLog.e(TAG, "msgId:" + msgId + " title:" + title + " message:" + message + " cancelable:" + cancelable);
            // 获得getAntiShowMsgList中的数据，判断 title message buttonTitles中包含这些词，就返回false不弹框
            Bundle bundle = new Bundle();
            bundle.putString("method", "isBanMessageBox");
            bundle.putString("title", title);
            bundle.putString("message", message);
            Bundle ret = VirtualEngineCall.invoke(bundle);
            boolean result = ret.getBoolean("result");
            if (result == false) {
                Log.e(TAG, "[false]msgId:" + msgId + " title:" + title + " message:" + message + " cancelable:" + cancelable);
            }
            return result;
        } catch (Throwable e) {

        }
        return true;
    }

    public static boolean real_isAppInstalled(String strPkgName) {
        try {
            AAMainApp.getApp().getPackageManager().getPackageInfo(strPkgName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }
}
