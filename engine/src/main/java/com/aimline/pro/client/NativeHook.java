package com.aimline.pro.client;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.text.TextUtils;

import com.aimline.pro.client.core.SettingConfig;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.ipc.VDeviceManager;
import com.aimline.pro.client.ipc.VirtualStorageManager;
import com.aimline.pro.helper.compat.StorageManagerCompat;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.remote.InstalledAppInfo;
import com.aimline.pro.remote.VDeviceConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;

import static com.aimline.pro.client.core.PCore.getConfig;
import static com.aimline.pro.remote.InstalledAppInfo.MODE_APP_USE_OUTSIDE_APK;

// lds
public class NativeHook {
    private static boolean mIsHook = false; // 4.0.2
    private static final String DATA_PATH = "Android/data";
    private static final String OBB_PATH = "Android/obb";
    private static final String MEDIA_PATH = "Android/media";

    private static HashSet<String> mPathSet;

    static {
        mPathSet = new HashSet<>();
        mPathSet.add(DATA_PATH);
        mPathSet.add(OBB_PATH);
        mPathSet.add(MEDIA_PATH);
    }

    public static void init(Context context, int userId, String packageName) {
        String absolutePath;
        int indexOf;
        File[] externalCacheDirs = context.getExternalCacheDirs();
        if (!(externalCacheDirs == null || externalCacheDirs.length == 0)) {
            String hostPkg = PCore.get().getHostPkg();
            HashSet hashSet = new HashSet();
            HashMap hashMap = new HashMap();
            String str2 = hostPkg + File.separator + "virtual" + File.separator + userId + File.separator;
            ArrayList<File> arrayList = new ArrayList();
            for (File file : externalCacheDirs) {
                if (file != null && (indexOf = (absolutePath = file.getAbsolutePath()).indexOf("/Android/data")) > 0) {
                    File file2 = new File(absolutePath.substring(0, indexOf));
                    if (file2.exists()) {
                        arrayList.add(file2);
                    }
                }
            }
            File file3 = new File("/sdcard/Android/data");
            if (file3.exists() && file3.isDirectory()) {
                arrayList.add(new File("/sdcard"));
            }
            for (File file4 : arrayList) {
                Iterator<String> it = mPathSet.iterator();
                while (it.hasNext()) {
                    String next = it.next();
                    String absolutePath2 = new File(file4, next).getAbsolutePath();
                    String str3 = absolutePath2 + File.separator + packageName + File.separator;
                    String str4 = absolutePath2 + File.separator + str2 + packageName + File.separator;
                    if (TextUtils.equals(next, OBB_PATH)) {
                        hashSet.add(str3);
                    } else {
                        new File(str4).mkdirs();
                        hashSet.add(str4);
                        hashMap.put(str3, str4);
                    }
                }
            }
            whitelist((HashSet<String>) hashSet, (String) null, false);
            redirectDirectory((HashMap<String, String>) hashMap, (String) null, false);
        }
    }

    private static void whitelist(HashSet<String> hashSet, String str, boolean z) {
        if (hashSet != null) {
            Iterator<String> it = hashSet.iterator();
            while (it.hasNext()) {
                ProNEngine.whitelist(it.next());
            }
        }
    }

    private static void redirectDirectory(HashMap<String, String> hashMap, String str, boolean z) {
        if (hashMap != null) {
            for (Map.Entry<String, String> entry : hashMap.entrySet()) {
                ProNEngine.redirectDirectory(entry.getKey(), entry.getValue());
            }
        }
    }

    // 4.0.2
    public static VDeviceConfig getDeviceConfig() {
        return VDeviceManager.get().getDeviceConfig(VUserHandle.getUserId(PClient.get().getVUid()));
    }

    @SuppressLint("SdCardPath")
    public static HashSet<String> getMountPoints() {
        HashSet<String> mountPoints = new HashSet<>(3);
        mountPoints.add("/mnt/sdcard/");
        mountPoints.add("/sdcard/");
        mountPoints.add("/storage/emulated/0/");
        String[] points = StorageManagerCompat.getAllPoints(PCore.get().getContext());
        if (points != null) {
            Collections.addAll(mountPoints, points);
        }
        return mountPoints;
    }

    @SuppressLint("SdCardPath")
    public static void startIORelocater(InstalledAppInfo info, boolean is32bit) {
        if (mIsHook) {
            return;
        }

        String packageName = info.packageName;
        int userId = VUserHandle.myUserId();
        String dataDir, de_dataDir, libPath;
        if (is32bit) {
            dataDir = VEnvironment.getDataUserPackageDirectory32(userId, packageName).getPath();
            de_dataDir = VEnvironment.getDeDataUserPackageDirectory32(userId, packageName).getPath();
            libPath = VEnvironment.getAppLibDirectory32(packageName).getAbsolutePath();
        } else {
            dataDir = VEnvironment.getDataUserPackageDirectory(userId, packageName).getPath();
            de_dataDir = VEnvironment.getDeDataUserPackageDirectory(userId, packageName).getPath();
            libPath = VEnvironment.getAppLibDirectory(packageName).getAbsolutePath();
        }
        VDeviceConfig deviceConfig = getDeviceConfig();
        if (deviceConfig.enable) {
            File wifiMacAddressFile = getDeviceConfig().getWifiFile(userId, is32bit);
            if (wifiMacAddressFile != null && wifiMacAddressFile.exists()) {
                String wifiMacAddressPath = wifiMacAddressFile.getPath();
                ProNEngine.redirectFile("/sys/class/net/wlan0/address", wifiMacAddressPath);
                ProNEngine.redirectFile("/sys/class/net/eth0/address", wifiMacAddressPath);
                ProNEngine.redirectFile("/sys/class/net/wifi/address", wifiMacAddressPath);
            }
        }
        LinuxCompat.forgeProcDriver(is32bit);
        File dataAppPkgDir,sysDir,odexFile;
        if (getConfig().isHostIntent()) { // lds
            if (is32bit) {
                odexFile = VEnvironment.getOdexFile32(packageName);
                sysDir = VEnvironment.getSystemDirectory32(userId);
                dataAppPkgDir = VEnvironment.getDataAppPackageDirectory32(packageName);
            } else {
                odexFile = VEnvironment.getOdexFile(packageName);
                sysDir = VEnvironment.getSystemDirectory(userId);
                dataAppPkgDir = VEnvironment.getDataAppPackageDirectory(packageName);
            }
            ProNEngine.whitelistFile(odexFile.getPath());
            ProNEngine.whitelistFile(odexFile.getAbsolutePath());
            ProNEngine.whitelist(sysDir.getPath());
            ProNEngine.whitelist(sysDir.getAbsolutePath());
            ProNEngine.whitelist(dataAppPkgDir.getPath());
            ProNEngine.whitelist(dataAppPkgDir.getAbsolutePath());
            File dataDirFile = new File(dataDir);
            ProNEngine.whitelist(dataDirFile.getPath());
            ProNEngine.whitelist(dataDirFile.getAbsolutePath());
            File v10_2 = new File(PCore.get().getContext().getApplicationInfo().dataDir);
            ProNEngine.forbid(v10_2.getPath(), false);
            ProNEngine.forbid(v10_2.getAbsolutePath(), false);
        }

        ProNEngine.whitelist(VEnvironment.getUserAppLibDirectory(userId, packageName).getPath());
        ProNEngine.whitelist("/dev/");
        ProNEngine.redirectDirectory("/tmp/", new File(dataDir, "cache").getAbsolutePath());
        ProNEngine.redirectDirectory("/data/data/" + packageName, dataDir);
        ProNEngine.redirectDirectory("/data/user/0/" + packageName, dataDir);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            ProNEngine.redirectDirectory("/data/user_de/" + VUserHandle.realUserId() + "/" + packageName, de_dataDir);
        }

        SettingConfig.AppLibConfig appLibConfig = getConfig().getAppLibConfig(packageName);
        if (appLibConfig == SettingConfig.AppLibConfig.UseRealLib) {
            if (info.appMode != MODE_APP_USE_OUTSIDE_APK
                    || !PCore.get().isOutsideInstalled(info.packageName)) {
                appLibConfig = SettingConfig.AppLibConfig.UseOwnLib;
            }
        }
        ProNEngine.whitelist("/data/data/" + packageName + "/lib/");
        ProNEngine.whitelist("/data/user/0/" + packageName + "/lib/");
        if(appLibConfig == SettingConfig.AppLibConfig.UseOwnLib) {
            ProNEngine.redirectDirectory("/data/data/" + packageName + "/lib/", libPath);
            ProNEngine.redirectDirectory("/data/user/0/" + packageName + "/lib/", libPath);
        }

        VirtualStorageManager vsManager = VirtualStorageManager.get();
        String vsPath = vsManager.getVirtualStorage(info.packageName, userId);
        boolean enable = vsManager.isVirtualStorageEnable(info.packageName, userId);
        if (enable && vsPath != null) {
            File vsDirectory = new File(vsPath);
            if (vsDirectory.exists() || vsDirectory.mkdirs()) {
                HashSet<String> mountPoints = getMountPoints();
                for (String mountPoint : mountPoints) {
                    ProNEngine.redirectDirectory(mountPoint, vsPath);
                }
            }
        }
        NativeHook.init(PCore.get().getContext(), userId, packageName); // 4.0.2
        ProNEngine.enableIORedirect(info);
    }
}
