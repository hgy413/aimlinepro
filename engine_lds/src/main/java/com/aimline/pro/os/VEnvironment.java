package com.aimline.pro.os;

import android.content.Context;
import android.os.Build;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.stub.StubManifest;
import com.aimline.pro.helper.utils.EncodeUtils;
import com.aimline.pro.helper.utils.FileUtils;

import java.io.File;

/**
 *
 */

public class VEnvironment {

    private static final String TAG = VEnvironment.class.getSimpleName();

    private static final File ROOT;
    private static final File DATA_DIRECTORY;
    private static final File USER_DIRECTORY;
    private static final File USER_DE_DIRECTORY;
    private static final File DALVIK_CACHE_DIRECTORY;

    private static final File ROOT32;
    private static final File DATA_DIRECTORY32;
    private static final File USER_DIRECTORY32;
    private static final File USER_DE_DIRECTORY32;
    private static final File DALVIK_CACHE_DIRECTORY32;

    static {
        File host = new File(getContext().getApplicationInfo().dataDir);
        // Point to: /
        ROOT = ensureCreated(new File(host, "AimAssist"));
        // Point to: /data/
        DATA_DIRECTORY = ensureCreated(new File(ROOT, "data"));
        // Point to: /data/user/
        USER_DIRECTORY = ensureCreated(new File(DATA_DIRECTORY, "user"));

        USER_DE_DIRECTORY = ensureCreated(new File(DATA_DIRECTORY, "user_de"));
        // Point to: /opt/
        DALVIK_CACHE_DIRECTORY = ensureCreated(new File(ROOT, "opt"));

        File host32 = new File("/data/data/" + StubManifest.PACKAGE_NAME_32BIT);
        // Point to: /
        ROOT32 = ensureCreated(new File(host32, "virtual"));
        // Point to: /data/
        DATA_DIRECTORY32 = ensureCreated(new File(ROOT32, "data"));
        // Point to: /data/user/
        USER_DIRECTORY32 = ensureCreated(new File(DATA_DIRECTORY32, "user"));
        USER_DE_DIRECTORY32 = ensureCreated(new File(DATA_DIRECTORY32, "user_de"));
        // Point to: /opt/
        DALVIK_CACHE_DIRECTORY32 = ensureCreated(new File(ROOT32, "opt"));
    }

    public static void systemReady() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try {
                FileUtils.chmod(ROOT.getAbsolutePath(), FileUtils.FileMode.MODE_755);
                FileUtils.chmod(DATA_DIRECTORY.getAbsolutePath(), FileUtils.FileMode.MODE_755);
                FileUtils.chmod(getDataAppDirectory().getAbsolutePath(), FileUtils.FileMode.MODE_755);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }


    private static Context getContext() {
        return PCore.get().getContext();
    }

    private static File ensureCreated(File folder) {
        if (!folder.exists()) {
            folder.mkdirs();
        }
        return folder;
    }

    public static void chmodPackageDictionary(File packageFile) {
        if (packageFile == null) {
            return;
        }
        try {
            if (!packageFile.exists()) { // 4.0.2
                return;
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                if (FileUtils.isSymlink(packageFile)) {
                    return;
                }
                FileUtils.chmod(packageFile.getParentFile().getAbsolutePath(), FileUtils.FileMode.MODE_755);
                FileUtils.chmod(packageFile.getAbsolutePath(), FileUtils.FileMode.MODE_755);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static File getProcDirectory() {
        return ensureCreated(new File(ROOT, "proc"));
    }

    public static File getProcDirectory32() {
        return ensureCreated(new File(ROOT32, "proc"));
    }

    public static File getDataUserPackageDirectory(int userId,
                                                   String packageName) {
        return ensureCreated(new File(getUserDataDirectory(userId), packageName));
    }

    public static File getDataUserPackageDirectory32(int userId,
                                                     String packageName) {
        return ensureCreated(new File(getUserDataDirectory32(userId), packageName));
    }

    public static File getDeDataUserPackageDirectory(int userId,
                                                     String packageName) {
        return ensureCreated(new File(getUserDeDataDirectory(userId), packageName));
    }

    public static File getDeDataUserPackageDirectory32(int userId,
                                                       String packageName) {
        return ensureCreated(new File(getUserDeDataDirectory32(userId), packageName));
    }

    public static File getPackageResourcePath(String packageName) {
        return new File(getDataAppPackageDirectory(packageName), /*base.apk*/EncodeUtils.decodeBase64("YmFzZS5hcGs="));
    }

    public static File getPackageResourcePath32(String packageName) {
        return new File(getDataAppPackageDirectory32(packageName), /*base.apk*/EncodeUtils.decodeBase64("YmFzZS5hcGs="));
    }

    public static File getDataAppDirectory() {
        return ensureCreated(new File(getDataDirectory(), "app"));
    }

    public static File getDataAppDirectory32() {
        return ensureCreated(new File(getDataDirectory32(), "app"));
    }

    public static File getUidListFile() {
        return new File(getSystemSecureDirectory(), "uid-list.ini");
    }

    public static File getBakUidListFile() {
        return new File(getSystemSecureDirectory(), "uid-list.ini.bak");
    }

    public static File getAccountConfigFile() {
        return new File(getSystemSecureDirectory(), "account-list.ini");
    }

    public static File getComponentStateFile() {
        return new File(getSystemSecureDirectory(), "component-state.ini");
    }

    public static File getSyncDirectory() {
        return ensureCreated(new File(getSystemSecureDirectory(), "sync"));
    }

    public static File getAccountVisibilityConfigFile() {
        return new File(getSystemSecureDirectory(), "account-visibility-list.ini");
    }

    public static File getVirtualLocationFile() {
        return new File(getSystemSecureDirectory(), "virtual-loc.ini");
    }

    public static File getDeviceInfoFile() {
        return new File(getSystemSecureDirectory(), "device-config.ini");
    }

    public static File getSettingRuleFile() {
        return new File(getSystemSecureDirectory(), "app-setting.ini");
    }

    public static File getBuildInfoFile() {
        return new File(getSystemSecureDirectory(), "device-build.ini");
    }

    public static File getPackageListFile() {
        return new File(getSystemSecureDirectory(), "packages.ini");
    }

    /**
     * @return Virtual storage config file
     */
    public static File getVSConfigFile() {
        return new File(getSystemSecureDirectory(), "vss.ini");
    }

    public static File getBakPackageListFile() {
        return new File(getSystemSecureDirectory(), "packages.ini.bak");
    }

    public static File getJobConfigFile() {
        return new File(getSystemSecureDirectory(), "job-list.ini");
    }

    public static File getDalvikCacheDirectory() {
        return DALVIK_CACHE_DIRECTORY;
    }

    public static File getDalvikCacheDirectory32() {
        return DALVIK_CACHE_DIRECTORY32;
    }

    public static File getOdexFile(String packageName) {
        return new File(DALVIK_CACHE_DIRECTORY, "data@app@" + packageName + "-1@base.apk@classes.dex");
    }

    public static File getOdexFile32(String packageName) {
        return new File(DALVIK_CACHE_DIRECTORY32, "data@app@" + packageName + "-1@base.apk@classes.dex");
    }

    public static File getDataAppPackageDirectory(String packageName) {
        return ensureCreated(new File(getDataAppDirectory(), packageName));
    }

    public static File getDataAppPackageDirectory32(String packageName) {
        return ensureCreated(new File(getDataAppDirectory32(), packageName));
    }

    public static File getAppLibDirectory(String packageName) {
        return ensureCreated(new File(getDataAppPackageDirectory(packageName), "lib"));
    }

    public static File getAppLibDirectory32(String packageName) {
        return ensureCreated(new File(getDataAppPackageDirectory32(packageName), "lib"));
    }

    public static File getUserAppLibDirectory(int userId, String packageName) {
        return new File(getDataUserPackageDirectory(userId, packageName), "lib");
    }

    public static File getUserAppLibDirectory32(int userId, String packageName) {
        return new File(getDataUserPackageDirectory32(userId, packageName), "lib");
    }

    public static File getPackageCacheFile(String packageName) {
        return new File(getDataAppPackageDirectory(packageName), "package.ini");
    }

    public static File getSignatureFile(String packageName) {
        return new File(getDataAppPackageDirectory(packageName), "signature.ini");
    }

    public static File getFrameworkDirectory() {
        return ensureCreated(new File(ROOT, "framework"));
    }

    public static File getFrameworkDirectory(String name) {
        return ensureCreated(new File(getFrameworkDirectory(), name));
    }

    public static File getOptimizedFrameworkFile(String name) {
        return new File(getFrameworkDirectory(name), /*TODO: base64 encode it*/"classes.dex");
    }


    public static File getFrameworkFile(String name) {
        return new File(getFrameworkDirectory(name), "extracted.jar");
    }

    public static File getUserSystemDirectory() {
        return USER_DIRECTORY;
    }

    public static File getUserDeSystemDirectory() {
        return USER_DE_DIRECTORY;
    }

    /**
     * @param userId
     * @return
     * @see #getUserDataDirectory
     * @deprecated
     */
    public static File getUserSystemDirectory(int userId) {
        return getUserDataDirectory(userId);
    }

    public static File getUserDataDirectory(int userId) {
        return ensureCreated(new File(USER_DIRECTORY, String.valueOf(userId)));
    }

    public static File getUserDeDataDirectory(int userId) {
        return ensureCreated(new File(USER_DE_DIRECTORY, String.valueOf(userId)));
    }

    public static File getUserDataDirectory32(int userId) {
        return ensureCreated(new File(USER_DIRECTORY32, String.valueOf(userId)));
    }

    public static File getUserDeDataDirectory32(int userId) {
        return ensureCreated(new File(USER_DE_DIRECTORY32, String.valueOf(userId)));
    }

    public static File getSystemDirectory(int userId) {
        return ensureCreated(new File(getUserDataDirectory(userId), "system"));
    }

    public static File getSystemDirectory32(int userId) {
        return ensureCreated(new File(getUserDataDirectory32(userId), "system"));
    }

    /**
     * @deprecated
     */
    public static File getSystemBuildFile(int userId) {
        return new File(getSystemDirectory(userId), "build.prop");
    }

    /**
     * @deprecated
     */
    public static File getAppBuildFile(String packageName, int userId) {
        return new File(getSystemDirectory(userId), packageName + "_build.prop");
    }

    public static File getWifiMacFile(int userId, boolean is32Bit) {
        if (is32Bit) {
            return new File(getSystemDirectory32(userId), "wifiMacAddress");
        }
        return new File(getSystemDirectory(userId), "wifiMacAddress");
    }

    public static File getDataDirectory() {
        return DATA_DIRECTORY;
    }

    public static File getDataDirectory32() {
        return DATA_DIRECTORY32;
    }

    public static File getSystemSecureDirectory() {
        return ensureCreated(new File(getDataAppDirectory(), "system"));
    }

    public static File getNativeCacheDir(boolean is32bit) {
        return ensureCreated(new File(is32bit ? ROOT32 : ROOT, ".native"));
    }

    public static File getSettingsFile(int userId) { // 4.0.2
        return new File(VEnvironment.getSystemDirectory(userId), "settings.ini");
    }

    public static File getPackageInstallerStageDir(int sessionId) { // 4.0.2
        return ensureCreated(new File(getSystemSecureDirectory(), Integer.toString(sessionId)));
    }

    public static void chmodSplitPackageDictionary(File packageDir) { // 4.0.2
        if (packageDir == null) {
            return;
        }

        try {
            if (packageDir.exists()
                    && packageDir.isDirectory()
                    && Build.VERSION.SDK_INT > 21
                    && !FileUtils.isSymlink(packageDir)) {
                FileUtils.chmod(packageDir.getAbsolutePath(), FileUtils.FileMode.MODE_755);
                File[] fileList = packageDir.listFiles();
                if (fileList == null || fileList.length == 0) {
                    return;
                }
                for (int i = 0; i < fileList.length; i++) {
                    VEnvironment.chmodPackageDictionary(fileList[i]);
                }
            }
        } catch (Throwable e) {
            e.printStackTrace();
        }
    }

    public static File getPackageResourceParentPath(String packageName) { // 4.0.2
        return VEnvironment.getPackageResourcePath(packageName).getParentFile();
    }

    public static File getInstallerConfigFile() { // 4.0.2
        return new File(VEnvironment.getSystemSecureDirectory(), "installer-list.ini");
    }

}