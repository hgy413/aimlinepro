package com.aimline.pro.server.pm;

import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Parcel;
import android.os.Parcelable;
import android.util.SparseArray;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.remote.InstalledAppInfo;

import java.io.File;

import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_COPY_APK;
import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK;

/**
 *
 */

public class PackageSetting implements Parcelable {

    public static final int FLAG_RUN_32BIT = 0;
    public static final int FLAG_RUN_BOTH_32BIT_64BIT = 1;
    public static final int FLAG_RUN_64BIT = 2;

    public static final int FIRST_V2_VERSION = 5;

    public static final int CURRENT_VERSION = 10;  // lds

    private static final PackageUserState DEFAULT_USER_STATE = new PackageUserState();

    public int version;

    public String packageName;
    public int appId;
    public int appMode;
    SparseArray<PackageUserState> userState = new SparseArray<>();
    public int flag;
    public long firstInstallTime;
    public long lastUpdateTime;
    public boolean is32Bit; // lds

    public int gms_state; //  // 4.0.2 gms状态 0为不安装gms
    public int installSdkVersion;
    public String supportedAbis; // 4.1.2

    public PackageSetting() {
        this.is32Bit = false;
        this.gms_state = 2;
        version = CURRENT_VERSION;
    }


    public String getPackagePath(boolean is32bit) {
        if (appMode == MODE_APP_USE_OUTSIDE_APK) {
            try {
                ApplicationInfo info = PCore.get().getUnHookPackageManager().getApplicationInfo(packageName, 0);
                return info.publicSourceDir;
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
            }
            return null;
        }
        if (is32bit) {
            return VEnvironment.getPackageResourcePath32(packageName).getPath();
        } else {
            return VEnvironment.getPackageResourcePath(packageName).getPath();
        }
    }

    public InstalledAppInfo getAppInfo() {
        return new InstalledAppInfo(packageName, appMode, appId);
    }

    void removeUser(int userId) {
        userState.delete(userId);
    }

    PackageUserState modifyUserState(int userId) {
        PackageUserState state = userState.get(userId);
        if (state == null) {
            state = new PackageUserState();
            userState.put(userId, state);
        }
        return state;
    }

    void setUserState(int userId, boolean launched, boolean hidden, boolean installed) {
        PackageUserState state = modifyUserState(userId);
        state.launched = launched;
        state.hidden = hidden;
        state.installed = installed;
    }

    public PackageUserState readUserState(int userId) {
        PackageUserState state = userState.get(userId);
        if (state != null) {
            return state;
        }
        return DEFAULT_USER_STATE;
    }

    public boolean isLaunched(int userId) {
        return readUserState(userId).launched;
    }

    public boolean isHidden(int userId) {
        return readUserState(userId).hidden;
    }

    public boolean isInstalled(int userId) {
        return readUserState(userId).installed;
    }

    public void setLaunched(int userId, boolean launched) {
        modifyUserState(userId).launched = launched;
    }

    public boolean belowSDKINT() {
        return this.installSdkVersion < Build.VERSION.SDK_INT;
    }

    public void setHidden(int userId, boolean hidden) {
        modifyUserState(userId).hidden = hidden;
    }

    public void setInstalled(int userId, boolean installed) {
        modifyUserState(userId).installed = installed;
    }

    // public boolean isRunOn32BitProcess() {
    //     return this.is32Bit; // lds
    // }

    public boolean isRunOn32BitProcess() {
        boolean isRuntime32 = !VirtualRuntime.is64bit();
        boolean isApp32 = !isRunOn64BitProcess(flag);
        if (isRuntime32 == isApp32) {
            return false;
        }
        return isApp32;
    }

    public static boolean isRunOn64BitProcess(int flag) {
        switch (flag) {
            case FLAG_RUN_64BIT:
            case FLAG_RUN_BOTH_32BIT_64BIT:
                return true;
            default:
                return false;
        }
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.packageName);
        dest.writeInt(this.appId);
        dest.writeInt(this.appMode);
        dest.writeSparseArray((SparseArray) this.userState);
        dest.writeInt(this.flag);
        dest.writeLong(this.firstInstallTime);
        dest.writeLong(this.lastUpdateTime);
        dest.writeInt(this.is32Bit ? 1 : 0); // lds
        // 4.0.2
        dest.writeInt(this.gms_state);
        dest.writeInt(this.installSdkVersion);
        dest.writeString(this.supportedAbis); // 4.1.2
    }

    PackageSetting(int version, Parcel in) {
        this.version = version;
        this.packageName = in.readString();
        this.appId = in.readInt();
        this.appMode = in.readInt();
        this.userState = in.readSparseArray(PackageUserState.class.getClassLoader());
        this.flag = in.readInt();
        this.firstInstallTime = in.readLong();
        this.lastUpdateTime = in.readLong();
        if (version >= 6) { // lds
            this.is32Bit = in.readInt() != 0 ? true : false;
        }
        // 4.0.2
        if (version >= 7) {
            this.gms_state = in.readInt();
        }

        if (version >= 8) {
            this.installSdkVersion = in.readInt();
        }

        if (version >= 9) { // 4.1.2
            this.supportedAbis = in.readString();
        }
    }

    public static final Parcelable.Creator<PackageSetting> CREATOR = new Parcelable.Creator<PackageSetting>() {
        @Override
        public PackageSetting createFromParcel(Parcel source) {
            return new PackageSetting(CURRENT_VERSION, source);
        }

        @Override
        public PackageSetting[] newArray(int size) {
            return new PackageSetting[size];
        }
    };

    public String[] getSplitSourceDirs32(String[] splitSourceDirs) { // 4.0.2
        if (is32Bit && appMode == MODE_APP_COPY_APK && splitSourceDirs != null && splitSourceDirs.length != 0) {
            String[] v0 = new String[splitSourceDirs.length];
            int i;
            for (i = 0; i < splitSourceDirs.length; ++i) {
                File v2 = new File(splitSourceDirs[i]);
                v0[i] = new File(VEnvironment.getPackageResourcePath32(this.packageName).getParent(), v2.getName()).getAbsolutePath();
            }

            return v0;
        }

        return null;
    }

    public String getApkPath() { // 4.0.2
        if (this.appMode == MODE_APP_USE_OUTSIDE_APK) {
            try {
                return PCore.get().getUnHookPackageManager().getApplicationInfo(this.packageName, 0).publicSourceDir;
            } catch (PackageManager.NameNotFoundException e) {
                e.printStackTrace();
                return null;
            }
        }

        if (this.is32Bit) {
            String path = VEnvironment.getPackageResourcePath32(this.packageName).getPath();
            return new File(path).exists() ? path : VEnvironment.getPackageResourcePath(this.packageName).getPath();
        }

        return VEnvironment.getPackageResourcePath(this.packageName).getPath();
    }

    public void setState(int s) { // 4.0.2
        this.gms_state = s;
    }

    public boolean is0State() { // 4.0.2
        return this.gms_state == 0;
    }
}
