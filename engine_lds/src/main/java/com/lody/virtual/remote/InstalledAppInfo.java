package com.lody.virtual.remote;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;

import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.ipc.VPackageManager;
import com.lody.virtual.os.VEnvironment;

import java.io.File;

/**
 *
 */
public final class InstalledAppInfo implements Parcelable {

    public static final int MODE_APP_COPY_APK = 0;
    public static final int MODE_APP_USE_OUTSIDE_APK = 1;

    public String packageName;
    public int appMode;
    public int appId;

    public InstalledAppInfo(String packageName, int appMode, int appId) { // todo ludashi modify
        this.packageName = packageName;
        this.appMode = appMode;
        this.appId = appId;
    }

    public String getApkPath() {
        return getApkPath(VirtualCore.get().is32BitEngine());
    }

    public String getApkPath(boolean is32bit) {
        if (appMode == MODE_APP_USE_OUTSIDE_APK) {
            try {
                ApplicationInfo info = VirtualCore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
                return info.publicSourceDir;
            } catch (PackageManager.NameNotFoundException e) {
                throw new IllegalStateException(e);
            }
        }
        if (("com.whatsapp".equals(packageName))
                && appMode != MODE_APP_USE_OUTSIDE_APK
                && Build.VERSION.SDK_INT > 23) { // lds
            return VirtualCore.get().getWhatsAppPath();
        }

        if (is32bit) {
            return VEnvironment.getPackageResourcePath32(packageName).getPath();
        } else {
            return VEnvironment.getPackageResourcePath(packageName).getPath();
        }
    }

    public String getOdexPath() {
        return getOdexFile().getPath();
    }

    public String getOdexPath(boolean is32Bit) {
        return getOdexFile(is32Bit).getPath();
    }

    public File getOdexFile() {
        return getOdexFile(VirtualCore.get().is32BitEngine());
    }

    public File getOdexFile(boolean is32Bit) {
        if (is32Bit) {
            return VEnvironment.getOdexFile32(packageName);
        }
        return VEnvironment.getOdexFile(packageName);
    }

    public ApplicationInfo getApplicationInfo(int userId) {
        return VPackageManager.get().getApplicationInfo(packageName, 0, userId);
    }

    public PackageInfo getPackageInfo(int userId) {
        return VPackageManager.get().getPackageInfo(packageName, 0, userId);
    }

    public int[] getInstalledUsers() {
        return VirtualCore.get().getPackageInstalledUsers(packageName);
    }

    public boolean isLaunched(int userId) {
        return VirtualCore.get().isPackageLaunched(userId, packageName);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.packageName);
        dest.writeInt(this.appMode);
        dest.writeInt(this.appId);
    }

    protected InstalledAppInfo(Parcel in) {
        this.packageName = in.readString();
        this.appMode = in.readInt();
        this.appId = in.readInt();
    }

    public static final Creator<InstalledAppInfo> CREATOR = new Creator<InstalledAppInfo>() {
        @Override
        public InstalledAppInfo createFromParcel(Parcel source) {
            return new InstalledAppInfo(source);
        }

        @Override
        public InstalledAppInfo[] newArray(int size) {
            return new InstalledAppInfo[size];
        }
    };
}
