package com.aimline.pro.helper.compat;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.stub.RequestPermissionsActivity;
import com.aimline.pro.helper.Keep;
import com.aimline.pro.server.IRequestPermissionsResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Keep
public class PermissionCompat {
    public static Set<String> DANGEROUS_PERMISSION = new HashSet<>();

    static {
        // CALENDAR group
        addDangerousPermission(Manifest.permission.READ_CALENDAR);
        addDangerousPermission(Manifest.permission.WRITE_CALENDAR);

        // CAMERA
        addDangerousPermission(Manifest.permission.CAMERA);

        // CONTACTS
        addDangerousPermission(Manifest.permission.READ_CONTACTS);
        addDangerousPermission(Manifest.permission.WRITE_CONTACTS);
        addDangerousPermission(Manifest.permission.GET_ACCOUNTS);

        // LOCATION
        addDangerousPermission(Manifest.permission.ACCESS_FINE_LOCATION);
        addDangerousPermission(Manifest.permission.ACCESS_COARSE_LOCATION);

        // PHONE
        addDangerousPermission(Manifest.permission.READ_PHONE_STATE);
        addDangerousPermission(Manifest.permission.CALL_PHONE);
        if (Build.VERSION.SDK_INT >= 16) {
            addDangerousPermission(Manifest.permission.READ_CALL_LOG);
            addDangerousPermission(Manifest.permission.WRITE_CALL_LOG);
        }
        addDangerousPermission(Manifest.permission.ADD_VOICEMAIL);
        addDangerousPermission(Manifest.permission.USE_SIP);
        addDangerousPermission(Manifest.permission.PROCESS_OUTGOING_CALLS);

        // SMS
        addDangerousPermission(Manifest.permission.SEND_SMS);
        addDangerousPermission(Manifest.permission.RECEIVE_SMS);
        addDangerousPermission(Manifest.permission.READ_SMS);
        addDangerousPermission(Manifest.permission.RECEIVE_WAP_PUSH);
        addDangerousPermission(Manifest.permission.RECEIVE_MMS);

        addDangerousPermission(Manifest.permission.RECORD_AUDIO);
        // STORAGE
        addDangerousPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE);
        if (Build.VERSION.SDK_INT >= 16) {
            addDangerousPermission(Manifest.permission.READ_EXTERNAL_STORAGE);
        }
        if (Build.VERSION.SDK_INT >= 20) {
            // SENSORS
            addDangerousPermission(Manifest.permission.BODY_SENSORS);
        }
    }

    private static HashSet<String> sHostPermission;

    private static HashSet<String> getHostPermission() {
        if (sHostPermission == null) {
            sHostPermission = new HashSet<>();
            String[] permissions = getHostRequestedPermission();
            if (permissions != null && permissions.length > 0) {
                sHostPermission.addAll(Arrays.asList(permissions));
            }
        }
        return sHostPermission;
    }

    private static String[] getHostRequestedPermission() {
        try {
            PackageInfo packageInfo =
                    PCore.get().getUnHookPackageManager().getPackageInfo(PCore.get().getHostPkg(),
                            PackageManager.GET_PERMISSIONS);
            return packageInfo.requestedPermissions;
        } catch (Throwable ignore) {
            return null;
        }
    }

    private static void addDangerousPermission(String permission) {
        if (getHostPermission().contains(permission)) {
            DANGEROUS_PERMISSION.add(permission);
        }
    }

    public static String[] findDangerousPermissions(List<String> permissions) {
        if (permissions == null) {
            return null;
        }
        List<String> list = new ArrayList<>();
        for (String per : permissions) {
            if (DANGEROUS_PERMISSION.contains(per)) {
                list.add(per);
            }
        }
        return list.toArray(new String[0]);
    }

    public static String[] findDangrousPermissions(String[] permissions) {
        if (permissions == null) {
            return null;
        }
        List<String> list = new ArrayList<>();
        for (String permission : permissions) {
            if (DANGEROUS_PERMISSION.contains(permission)) {
                list.add(permission);
            }
        }
        return list.toArray(new String[0]);
    }

    public static boolean isCheckPermissionRequired(int targetSdkVersion) {
        if (Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.M
                || PCore.get().getTargetSdkVersion() < android.os.Build.VERSION_CODES.M) {
            return false;
        }
        return targetSdkVersion < android.os.Build.VERSION_CODES.M;
    }

    public static boolean checkPermissions(String[] permissions, boolean is64Bit) {
        if (permissions == null) {
            return true;
        }
        for (String per : permissions) {
            if (!PCore.get().checkSelfPermission(per, is64Bit)) {
                return false;
            }
        }
        return true;
    }

    public static boolean isRequestGranted(int[] grantResults) {
        boolean allGranted = true;
        for (int grantResult : grantResults) {
            if (grantResult == PackageManager.PERMISSION_DENIED) {
                allGranted = false;
                break;
            }
        }
        return allGranted;
    }

    public interface CallBack {
        boolean onResult(int requestCode, String[] permissions, int[] grantResults);
    }

    public static void startRequestPermissions(Context context, boolean is32bit,
                                               String[] permissions, final CallBack callBack) {
        RequestPermissionsActivity.request(context, is32bit, permissions, new IRequestPermissionsResult.Stub() {
            @Override
            public boolean onResult(int requestCode, String[] permissions, int[] grantResults) {
                if (callBack != null) {
                    return callBack.onResult(requestCode, permissions, grantResults);
                }
                return false;
            }
        });

    }
}
