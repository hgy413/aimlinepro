package com.aimline.pro.open;

import android.text.TextUtils;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VDeviceManager;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserInfo;
import com.aimline.pro.os.VUserManager;
import com.aimline.pro.remote.InstalledAppInfo;

import java.util.List;

/**
 *
 */
public class MultiAppHelper {
    public static int installPackageAsUser(int userId, String pkgName) throws IllegalStateException {
        if (!TextUtils.isEmpty(pkgName)) {
            PCore.get().installPackageAsUser(userId, pkgName);
            VLog.d("VaPkgManager", "install " + pkgName + " userId " + userId + " success ");
            return userId;
        }
        throw new IllegalStateException("pkg must not be empty");
    }

    public static int installExistedPackage(String pkg) throws IllegalStateException {
        return installExistedPackage(PCore.get().getInstalledAppInfo(pkg, 0));
    }

    public static int installExistedPackage(InstalledAppInfo info) throws IllegalStateException {
        if (info == null) {
            throw new IllegalStateException("pkg must be installed.");
        }
        int[] userIds = info.getInstalledUsers();
        int nextUserId = userIds.length;
                /*
                  Input : userIds = {0, 1, 3}
                  Output: nextUserId = 2
                 */
        for (int i = 0; i < userIds.length; i++) {
            if (userIds[i] != i) {
                nextUserId = i;
                break;
            }
        }
        if (VUserManager.get().getUserInfo(nextUserId) == null) {
            // user not exist, create it automatically.
            String nextUserName = "Space " + (nextUserId + 1);
            VUserInfo newUserInfo = VUserManager.get().createUser(nextUserName, VUserInfo.FLAG_ADMIN);
            if (newUserInfo == null) {
                throw new IllegalStateException();
            }
        }
        boolean success = PCore.get().installPackageAsUser(nextUserId, info.packageName);
        if (!success) {
            throw new IllegalStateException("install fail");
        }
        return nextUserId;
    }

    public static int getNextUserId(String packageName) {
        int[] userIds = PCore.get().getPackageInstalledUsers(packageName);
        int i;
        for(i = 0; i < userIds.length; ++i) {
            if(userIds[i] != i) {
                return i;
            }
        }

        return userIds.length;
    }

    public static int initNextUserId(String pkgName) {
        int nextUserId;
        synchronized (MultiAppHelper.class) {
            nextUserId = MultiAppHelper.getNextUserId(pkgName);
            if (VUserManager.get().getUserInfo(nextUserId) == null) {
                String strUserName = "Space " + (nextUserId + 1);
                VUserInfo newUserInfo = VUserManager.get().createUser(strUserName, VUserInfo.FLAG_ADMIN);
                if (newUserInfo == null) {
                    VUserManager.get().removeUser(nextUserId);
                    newUserInfo = VUserManager.get().createUser(strUserName, 2);
                    if (newUserInfo == null) {
                        throw new IllegalStateException();
                    }
                }
                if (newUserInfo != null) {
                    VDeviceManager.get().setEnable(newUserInfo.id, true);
                }
            }
        }
        return nextUserId;
    }

    public static int[] getUserIdList() {
        List userInfos = VUserManager.get().getUsers();
        int[] v1 = new int[userInfos.size()];
        int v2;
        for (v2 = 0; v2 < userInfos.size(); ++v2) {
            v1[v2] = ((VUserInfo) userInfos.get(v2)).id;
        }

        return v1;
    }




}
