package com.aimline.pro.server.bit32;

import android.app.ActivityManager;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.os.MemoryFile;
import android.os.ParcelFileDescriptor;
import android.os.Process;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.VirtualRuntime;
import com.aimline.pro.client.ipc.ProviderCall;
import com.aimline.pro.helper.ArtDexOptimizer;
import com.aimline.pro.helper.compat.NativeLibraryHelperCompat;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.os.VEnvironment;
import com.aimline.pro.os.VUserInfo;
import com.aimline.pro.os.VUserManager;

import java.io.File;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import dalvik.system.DexFile;

/**
 *
 */
public class VExtPackageAccessor extends ContentProvider {


    private static final String[] METHODS = {
            "getRunningAppProcess",
            "getRunningTasks",
            "getRecentTasks",
            "forceStop",
            "copyPackage",
            "uninstallPackage",
            "cleanPackageData",
            "invoke" // my
    };

    private static String getAuthority32() {
        return PCore.getConfig().get32bitHelperAuthority();
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] strings, String s, String[] strings1, String s1) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues contentValues) {
        return null;
    }

    @Override
    public int delete(Uri uri, String s, String[] strings) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues contentValues, String s, String[] strings) {
        return 0;
    }


    @Override
    public Bundle call(String method, String arg, Bundle extras) {
        if (METHODS[0].equals(method)) {
            return getRunningAppProcess32(extras);
        } else if (METHODS[1].equals(method)) {
            return getRunningTasks32(extras);
        } else if (METHODS[2].equals(method)) {
            return getRecentTasks32(extras);
        } else if (METHODS[3].equals(method)) {
            return forceStop32(extras);
        } else if (METHODS[4].equals(method)) {
            return copyPackage32(extras);
        } else if (METHODS[5].equals(method)) {
            return uninstallPackage32(extras);
        } else if (METHODS[6].equals(method)) {
            return cleanPackageData32(extras);
        } else if (METHODS[7].equals(method)) { // my
            return invokeInner(extras);
        }
        return null;
    }

    private Bundle invokeInner(Bundle extras) { // my
        Bundle param = extras.getBundle("param_bundle");
        return PCore.get().get32BitHelperCallback().invokeFromAnyWhere(param);
    }

    private Bundle cleanPackageData32(Bundle extras) {
        int userId = extras.getInt("user_id", -1); // lds
        String packageName = extras.getString("package_name");
        if (packageName == null) {
            return null;
        }
        if (userId == -1) {// lds
            List<VUserInfo> userInfos = VUserManager.get().getUsers();
            if (userInfos != null) {
                for (VUserInfo info : userInfos) {
                    FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory32(info.id, packageName));
                }
            }
        } else {
            FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory32(userId, packageName));
        }
        return null;
    }

    private Bundle uninstallPackage32(Bundle extras) {
        int userId = extras.getInt("user_id", -1); // lds
        String packageName = extras.getString("package_name");
        if (packageName == null) {
            return null;
        }
        if (userId == -1) {
            VEnvironment.getPackageResourcePath32(packageName).delete();
            FileUtils.deleteDir(VEnvironment.getDataAppPackageDirectory32(packageName));
            VEnvironment.getOdexFile32(packageName).delete();
            List<VUserInfo> userInfos = VUserManager.get().getUsers();
            if (userInfos != null) {
                for (VUserInfo info : userInfos) {
                    FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory32(info.id, packageName));
                }
            }
        } else {
            FileUtils.deleteDir(VEnvironment.getDataUserPackageDirectory32(userId, packageName));
        }
        return null;
    }

    private Bundle getRunningAppProcess32(Bundle extras) {
        ActivityManager am = (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);
        ArrayList<ActivityManager.RunningAppProcessInfo> processes = new ArrayList<>(am.getRunningAppProcesses());
        Bundle res = new Bundle();
        res.putParcelableArrayList("running_processes", processes);
        return res;
    }

    private Bundle getRunningTasks32(Bundle extras) {
        ActivityManager am = (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);
        int maxNum = extras.getInt("max_num", Integer.MAX_VALUE);
        ArrayList<ActivityManager.RunningTaskInfo> tasks = new ArrayList<>(am.getRunningTasks(maxNum));
        Bundle res = new Bundle();
        res.putParcelableArrayList("running_tasks", tasks);
        return res;
    }

    private Bundle getRecentTasks32(Bundle extras) {
        ActivityManager am = (ActivityManager) getContext().getSystemService(Context.ACTIVITY_SERVICE);
        int maxNum = extras.getInt("max_num", Integer.MAX_VALUE);
        int flags = extras.getInt("flags", 0);
        ArrayList<ActivityManager.RecentTaskInfo> tasks = new ArrayList<>(am.getRecentTasks(maxNum, flags));
        Bundle res = new Bundle();
        res.putParcelableArrayList("recent_tasks", tasks);
        return res;
    }

    private Bundle forceStop32(Bundle extras) {
        Object pidOrPids = extras.get("target");
        if (pidOrPids instanceof Integer) {
            int pid = (int) pidOrPids;
            Process.killProcess(pid);
        } else if (pidOrPids instanceof int[]) {
            int[] pids = (int[]) pidOrPids;
            for (int pid : pids) {
                Process.killProcess(pid);
            }
        }
        return null;
    }

    private Bundle copyPackage32(Bundle extras) {
        boolean success = false;
        ParcelFileDescriptor fd = extras.getParcelable("fd");
        String name = extras.getString("name");
        String packageName = extras.getString("package_name");
        if (fd != null && packageName != null && name != null) {
            File targetPath = new File(VEnvironment.getPackageResourcePath32(packageName).getParentFile(), name); // 4.0.2
            try {
                FileInputStream is = new FileInputStream(fd.getFileDescriptor());
                FileUtils.writeToFile(is, targetPath);
                FileUtils.closeQuietly(is);
                VEnvironment.chmodPackageDictionary(targetPath);
                File libDir = VEnvironment.getAppLibDirectory32(packageName);
                NativeLibraryHelperCompat.copyNativeBinaries(targetPath, libDir);
                if (VirtualRuntime.isArt()) {
                    try { // lds
                        ArtDexOptimizer.dexoatAndDisableInline(targetPath.getPath(), VEnvironment.getOdexFile32(packageName).getPath());
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                } else { // lds
                    try {
                        DexFile.loadDex(targetPath.getPath(), VEnvironment.getOdexFile32(packageName).getPath(), 0).close();
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                }
                success = true;
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        Bundle res = new Bundle();
        res.putBoolean("res", success);
        return res;
    }

    public static Bundle invoke(Bundle param) { // my
        if (PCore.get().is32BitEngineInstalled()) {
            try {
                Bundle res = getHelper()
                        .methodName(METHODS[7])
                        .addArg("param_bundle", param).callSafely();
                return res;
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static boolean has32BitEngineStartPermission() {
        try {
            getHelper().methodName("@").call();
            return true;
        } catch (IllegalAccessException e) {
            // ignore
        }
        return false;
    }

    private static ProviderCall.Builder getHelper() {
        return new ProviderCall.Builder(PCore.get().getContext(), getAuthority32());
    }

    public static List<ActivityManager.RunningAppProcessInfo> getRunningAppProcess32() {
        if (PCore.get().is32BitEngineInstalled()) {
            Bundle res = getHelper().methodName(METHODS[0]).callSafely();
            if (res != null) {
                return res.getParcelableArrayList("running_processes");
            }
        }
        return Collections.emptyList();
    }

    public static List<ActivityManager.RunningTaskInfo> getRunningTasks32(int maxNum) {
        if (PCore.get().is32BitEngineInstalled()) {
            Bundle res = getHelper().methodName(METHODS[1]).addArg("max_num", maxNum).callSafely();
            if (res != null) {
                return res.getParcelableArrayList("running_tasks");
            }
        }
        return Collections.emptyList();
    }


    public static List<ActivityManager.RecentTaskInfo> getRecentTasks32(int maxNum, int flags) {
        if (PCore.get().is32BitEngineInstalled()) {
            Bundle res = getHelper()
                    .methodName(METHODS[2])
                    .addArg("max_num", maxNum)
                    .addArg("flags", flags)
                    .callSafely();
            if (res != null) {
                return res.getParcelableArrayList("recent_tasks");
            }
        }
        return Collections.emptyList();
    }

    public static void forceStop32(int pid) {
        if (PCore.get().is32BitEngineInstalled()) {
            getHelper().methodName(METHODS[3]).addArg("target", pid).callSafely();
        }
    }

    public static void forceStop32(int[] pids) {
        if (PCore.get().is32BitEngineInstalled()) {
            getHelper().methodName(METHODS[3]).addArg("target", pids).callSafely();
        }
    }


    public static void uninstallPackage32(int userId, String packageName) {
        if (PCore.get().is32BitEngineInstalled()) { // lds
            getHelper().methodName(METHODS[5])
                    .addArg("user_id", userId)
                    .addArg("package_name", packageName)
                    .callSafely();
        }
    }

    public static void cleanPackageData32(int userId, String packageName) {
        if (PCore.get().is32BitEngineInstalled()) { // lds
            getHelper().methodName(METHODS[6])
                    .addArg("user_id", userId)
                    .addArg("package_name", packageName)
                    .callSafely();
        }
    }


    public static boolean copyPackage32(String packagePath, String packageName) { // 4.0.2
        if (packagePath == null) {
            return false;
        }

        File file = new File(packagePath);
        if (file.isDirectory()) {
            File[] listFiles = file.listFiles();
            if (listFiles != null) {
                for (int i = 0; i < listFiles.length; ++i) {
                    File f = listFiles[i];
                    if ((f.isFile()) && (NativeLibraryHelperCompat.isApk(f))) {
                        VExtPackageAccessor.copyPackageInner32(f.getAbsolutePath(), packageName, f.getName());
                    }
                }
            }

            return false;
        }

        return VExtPackageAccessor.copyPackageInner32(packagePath, packageName, "base.apk");
    }

    public static boolean copyPackageInner32(String packagePath, String packageName, String fileName) { // 4.0.2
        if (PCore.get().is32BitEngineInstalled()) {
            try {
                FileInputStream is = new FileInputStream(packagePath);
                byte[] content = FileUtils.toByteArray(is);
                FileUtils.closeQuietly(is);
                final MemoryFile memoryFile = new MemoryFile("file_" + packageName, content.length);
                memoryFile.allowPurging(false);
                memoryFile.getOutputStream().write(content);
                FileDescriptor fd = mirror.android.os.MemoryFile.getFileDescriptor.call(memoryFile);
                ParcelFileDescriptor pfd = ParcelFileDescriptor.dup(fd);
                Bundle res = getHelper()
                        .methodName(METHODS[4])
                        .addArg("fd", pfd)
                        .addArg("name", fileName) // 4.0.2
                        .addArg("package_name", packageName)
                        .callSafely();
                memoryFile.close();
                if (res != null) {
                    return res.getBoolean("res");
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return false;
    }
}
