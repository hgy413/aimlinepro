package com.lj.aimlinelz.engine;

import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VDeviceManager;
import com.aimline.pro.client.ipc.VirtualEngineCall;
import com.aimline.pro.helper.Keep;
import com.aimline.pro.remote.VDeviceConfig;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.RemoteConfig;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.MLog;

@Keep
public class ALHelper {
    private static final String TAG = "ALHelper";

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
        try {
            if (!TextUtils.isEmpty(pkgName)) {
                MLog.e(TAG, "[8 ball]-[isAppInstalled] pkgName: " + pkgName);
                if (pkgName.equalsIgnoreCase("com.miniclip.eightballpool")) { // 防止自己检测自己
                    return true;
                }
                String hostPkgName = PCore.get().getHostPkg();
                if (pkgName.equalsIgnoreCase(hostPkgName)) {
                    MLog.e(TAG, "[8 ball]-[isAppInstalled] hostPkgName: " + hostPkgName);
                    return false;
                }
                String proxyPkgName = RemoteConfig.getInstance().getString(Contants.proxy_pkgname);
                if (!TextUtils.isEmpty(proxyPkgName) && pkgName.equalsIgnoreCase(proxyPkgName)) {
                    MLog.e(TAG, "[8 ball]-[isAppInstalled] proxyPkgName: " + hostPkgName);
                    return false;
                }

                ret = real_isAppInstalled(pkgName);
                if (ret == true) {
                    MLog.e(TAG, "[8 ball]-[isAppInstalled] pkgName: " + pkgName + " isAppInstalled");
                }
            }
        } catch (Exception e) {
            MLog.e(TAG, e.toString());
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
            MLog.e(TAG, "[8 ball]-[showMessageBox]-msgId:" + msgId + " title:" + title + " message:" + message + " cancelable:" + cancelable);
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
            MainApp.getApp().getPackageManager().getPackageInfo(strPkgName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException unused) {
            return false;
        }
    }
}
