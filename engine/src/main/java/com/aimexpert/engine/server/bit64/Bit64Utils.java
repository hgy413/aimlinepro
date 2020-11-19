package com.aimexpert.engine.server.bit64;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.text.TextUtils;

import com.aimexpert.engine.client.core.ACore;
import com.aimexpert.engine.helper.compat.NativeLibraryHelperCompat;
import com.aimexpert.engine.helper.utils.VLog;
import com.aimexpert.engine.server.pm.PackageSetting;

import java.util.Set;

public class Bit64Utils {
    public static class Result {
        public boolean support64bit = false;
        public boolean support32bit = false;
        public int flag;
    }

    public static Result getSupportAbi(String packageName, String apkPath) {
        String appLibPath = null;
        try {
            appLibPath = ACore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0).nativeLibraryDir;
        } catch (PackageManager.NameNotFoundException e) {
            //
        }
        Result result = new Result();
        Set<String> abiList = NativeLibraryHelperCompat.getSupportAbiList(apkPath);
        if (abiList.isEmpty()) {
            result.support64bit = true;
            result.support32bit = true;
        } else {
            if (NativeLibraryHelperCompat.contain64bitAbi(abiList)) {
                result.support64bit = true;
            }
            if (NativeLibraryHelperCompat.contain32bitAbi(abiList)) {
                result.support32bit = true;
            }
        }
        if (!abiList.isEmpty()) {
            if (result.support32bit) {
                if (result.support64bit) {
                    result.flag = PackageSetting.FLAG_RUN_BOTH_32BIT_64BIT;
                } else {
                    result.flag = PackageSetting.FLAG_RUN_32BIT;
                }
            } else {
                result.flag = PackageSetting.FLAG_RUN_64BIT;
            }
        } else {
            result.flag = PackageSetting.FLAG_RUN_32BIT;
            if (!TextUtils.isEmpty(appLibPath)) {
                if (appLibPath.contains("arm64")) {
                    result.flag = PackageSetting.FLAG_RUN_64BIT;
                }
            }
        }
        return result;
    }

    public static boolean isRunOn64BitProcess(String packageName, String apkPath) {
        int flag = getSupportAbi(packageName, apkPath).flag;
        return PackageSetting.isRunOn64BitProcess(flag);
    }

    public static boolean isRunOn64BitProcess(String packageName) {
        try {
            PackageInfo packageInfo = ACore.get().getUnHookPackageManager().getPackageInfo(packageName, 0);
            String apkPath = packageInfo.applicationInfo.publicSourceDir;
            if (apkPath == null || apkPath.isEmpty()) {
                apkPath = packageInfo.applicationInfo.sourceDir;
            }
            boolean isBit64 = isRunOn64BitProcess(packageName, apkPath);
            VLog.i("Bit64", packageName + " isBit64:" + isBit64);
            return isBit64;
        } catch (Exception e) {
            VLog.w("Bit64", "", e);
            return false;
        }
    }

    public static boolean isCanRunOnCurrentProcess(String packageName, String apkPath) {
        int flag = getSupportAbi(packageName, apkPath).flag;
        return PackageSetting.isCanRunOnCurrentProcess(flag);
    }
}
