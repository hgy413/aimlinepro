package com.lj.aimlinelz.ext;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.system.Os;
import android.text.TextUtils;
import android.util.Log;

import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.data.ALDataBase;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.utils.CustomUtils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class RpHelper {
    private static final String TAG = "RpHelper";
    private static final String TEMP_APK = "temp.apk";
    public static final int UNINSTALL_CODE = 201;
    public static String getInputApkPath() {
        String strApkPath = null;
        if (!MainApp.getApp().isMainApp()) {
            return strApkPath;
        }
        Context context = MainApp.getApp();
        try {
            strApkPath = context.getPackageCodePath();
        } catch (Throwable e) {
            Log.e(TAG, e.toString());
        }
        if (TextUtils.isEmpty(strApkPath)) { // 此方式也通过测试
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(new FileInputStream("/proc/self/maps")));
                String odex = null;
                while (true) {
                    String line = in.readLine();
                    if (line != null) {
                        if (line.contains(Contants.MAIN_PKGNAME) && line.contains(".apk")) {
                            String line2 = line.split("\\.apk", 2)[0] + ".apk";
                            if (line2.indexOf(64) == -1) {
                                strApkPath = '/' + line2.split("/", 2)[1].trim();
                                break;
                            }
                            String[] parts = line2.trim().split("/");
                            odex = '/' + parts[parts.length - 1].trim().replace('@', '/');
                        }
                    } else {
                        break;
                    }
                }
                in.close();
                if (strApkPath == null && odex != null) {
                    strApkPath = odex;
                }
            } catch (Throwable e) {
                Log.e(TAG, e.toString());
            }
        }
        Log.e(TAG, "[getMainApkPath]:" + strApkPath);
        return strApkPath;
    }

    public static String getOutputApkPath() {
        File outputApkDirFile = getOutputApkDir();
        if (outputApkDirFile != null) {
            String outputApkPath = new File(outputApkDirFile, TEMP_APK).getAbsolutePath();
            Log.e(TAG, "[getOutputApkPath]:" + outputApkPath);
            return outputApkPath;
        }
        return null;
    }

    private static File getOutputApkDir() {
        Context context = MainApp.getApp();
        ArrayList<File> dirList = new ArrayList<>();
        try {
            dirList.add(context.getExternalCacheDir()); // SDCard/Android/data/你的应用包名/cache/
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        try {
            dirList.add(context.getExternalFilesDir(null)); // SDCard/Android/data/你的应用的包名/files/
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }

        try {
            for (File dir: context.getExternalFilesDirs(null)) {
                dirList.add(dir);
            }
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }

        try {
            dirList.add(new File("/sdcard/Android/data/" + context.getPackageName() + "/files"));
            dirList.add(new File("/mnt/sdcard/Android/data/" + context.getPackageName() + "/files"));
            dirList.add(new File("/sdcard/Android/data/" + context.getPackageName() + "/cache"));
            dirList.add(new File("/mnt/sdcard/Android/data/" + context.getPackageName() + "/cache"));
        } catch (Exception e) {
            Log.e(TAG, e.toString());
        }
        dirList.add(new File("/sdcard"));
        dirList.add(new File("/mnt/sdcard"));
        dirList.add(new File("/data/local/tmp"));
        dirList.add(context.getFilesDir()); // /data/data/你的应用的包名/files
        dirList.add(context.getCacheDir()); // /data/data/你的应用的包名/cache

        // 遍历找到一个合适的dir
        for (File dir : dirList) {
            String reason = isGoodDir(dir);
            if (reason == null) {
                return dir;
            }
        }
        return null;
    }

    private static String isGoodDir(File dir) {
        if (dir == null) {
            return "is null";
        }
        dir.mkdirs();
        try {
            File tempApkFile = new File(dir, TEMP_APK);
            tempApkFile.delete();
            byte[] write = "We need test read/write to this file".getBytes();
            byte[] read = new byte[write.length];
            OutputStream os = new FileOutputStream(tempApkFile);
            chmod(tempApkFile, 384);
            os.write(write);
            os.close();
            InputStream is = new FileInputStream(tempApkFile);
            int readed = is.read(read);
            is.close();
            if (readed != write.length) {
                return "Length mismatch: " + readed + " != " + write.length;
            }
            if (!Arrays.equals(read, write)) {
                return "Data mismatch: '" + new String(read) + "' != '" + new String(write);
            }
            tempApkFile.delete();
            Log.d(TAG, "path: " + dir + " - success");
            return null;
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            return e.getMessage();
        }
    }

    public static void chmod(File path, int mode) { // 针对mode = 493,输出以下测试结果
        boolean writable;
        boolean readable;
        boolean z3 = true;
        path.setExecutable((mode & 0x40) != 0, (mode & 9) == 0);// 1, 0
        if ((mode & 0x80) != 0) {
            writable = true;
        } else {
            writable = false;
        }
        path.setWritable(writable, (mode & 18) == 0); // 1 , 1
        if ((mode & 0x100) != 0) {
            readable = true;
        } else {
            readable = false;
        }
        if ((mode & 36) != 0) {
            z3 = false;
        }
        path.setReadable(readable, z3);//1, 1
        if (Build.VERSION.SDK_INT >= 21) {
            try {
                Os.chmod(path.getAbsolutePath(), mode);
            } catch (Throwable e) {
                Log.w("Failed chmod " + Integer.toOctalString(mode) + " '" + path + "'", e);
            }
        }
    }

    public static String getNewPackageName() {
        String newPackageName;
        do {
            newPackageName = "com." + getRandomString(Contants.MAIN_PKGNAME.length()-4);
        } while(CustomUtils.isAppInstalled(MainApp.getApp(), newPackageName));
        Log.e(TAG, "[getNewPackageName]newPackageName:" + "com." + newPackageName);
        return newPackageName;
    }

    public static String getNewLabel() {
        String oldLabel = Contants.MAIN_LABEL;
        String newLabel = getRandomString(oldLabel.length());
        String preLabel;
        try {
            preLabel = CustomUtils.getAppName(MainApp.getApp(), ALDataBase.getInstance().mRpPkgName);
            if (!TextUtils.isEmpty(preLabel) && preLabel.length() == oldLabel.length()) {
                newLabel = preLabel;
                Log.e(TAG, "[getNewLabel]use preLabel:" + newLabel);
            }
        } catch (Throwable e) {
            //
        }
        Log.e(TAG, "[getNewLabel]newLabel:" + newLabel);
        return newLabel;
    }

    public static String getRandomString(int length) {
        String str = "abcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        StringBuffer sb = new StringBuffer();
        for (int i = 0; i < length; i++) {
            int number = random.nextInt(str.length()-1);
            sb.append(str.charAt(number));
        }
        return sb.toString();
    }

    // https://blog.csdn.net/wenzhi20102321/article/details/82355363
    public static List<Integer> matchIndexListOf(byte[] data, int len, byte[] pattern) {
        List<Integer> ret = new ArrayList<>();
        if (len == 0) {
            return ret;
        }
        int start = 0;
        while (start < len) {
            int iFind = matchIndexOf(data, start, len, pattern);
            if (iFind == -1) {
                break;
            } else {
                Log.e(TAG, String.format("iFind: %08x",iFind));
                ret.add(iFind);
                start = iFind + 1;
            }
        }
        return ret;
    }

    public static int matchIndexOf(byte[] data, int start, int len, byte[] pattern) {
        if (len == 0) {
            return -1;
        }
        int[] failure = computeFailure(pattern);
        int j = 0;
        int i = start;
        while (i < len) {
            while (j > 0 && pattern[j] != data[i]) {
                j = failure[j - 1];
            }
            if (pattern[j] == data[i]) {
                j++;
            }
            if (j == pattern.length) {
                return (i - pattern.length) + 1;
            }
            i++;
        }
        return -1;
    }

    private static int[] computeFailure(byte[] pattern) {
        int[] failure = new int[pattern.length];
        int j = 0;
        int i = 1;
        while (i < pattern.length) {
            while (j > 0 && pattern[j] != pattern[i]) {
                j = failure[j - 1];
            }
            if (pattern[j] == pattern[i]) {
                j++;
            }
            failure[i] = j;
            i++;
        }
        return failure;
    }

    public static void uninstallPackage(Activity activity, String pkgName) {
        uninstallPackageForResult(activity, pkgName, UNINSTALL_CODE);
    }

    public static void uninstallPackageForResult(Activity activity, String pkgName, int requestCode) {
        try {
            Intent intent = new Intent(Intent.ACTION_UNINSTALL_PACKAGE);
            intent.setData(Uri.fromParts("package", pkgName, null));
            intent.putExtra(Intent.EXTRA_RETURN_RESULT, true);
            intent.putExtra("android.intent.extra.UNINSTALL_ALL_USERS", true);
            activity.startActivityForResult(intent, requestCode);
        } catch (Exception e) {
            Log.e(TAG, e.toString());
            try {
                Uri uri = Uri.fromParts("package", pkgName, null);
                Intent intent = new Intent(Intent.ACTION_DELETE, uri);
                activity.startActivityForResult(intent, requestCode);
            } catch (Exception ex) {
                Log.e(TAG, e.toString());
            }
        }
    }
}

