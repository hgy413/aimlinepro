package com.aimline.pro.client.hook.proxies.pm;

import android.annotation.SuppressLint;
import android.annotation.TargetApi;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentSender;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.IPackageDataObserver;
import android.content.pm.IPackageDeleteObserver;
import android.content.pm.IPackageDeleteObserver2;
import android.content.pm.IPackageInstallerCallback;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.Signature;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.IInterface;
import android.os.RemoteException;
import android.text.TextUtils;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.env.SpecialComponentList;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.compat.ParceledListSliceCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.FileUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VBinder;
import com.aimline.pro.os.VUserHandle;
import com.aimline.pro.server.IPackageInstaller;
import com.aimline.pro.server.pm.installer.SessionInfo;
import com.aimline.pro.server.pm.installer.SessionParams;

import java.io.File;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import mirror.android.content.pm.PackageInfoPie;
import mirror.android.content.pm.ParceledListSlice;

/**
 *
 */
@SuppressWarnings("unused")
class MethodProxies {

    static class FreeStorage extends MethodProxy {

        @Override
        public String getMethodName() {
            return "freeStorage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            IntentSender sender = ArrayUtils.getFirst(args, IntentSender.class);
            if (sender != null) {
                sender.sendIntent(getHostContext(), 0, null, null, null);
            }
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class FreeStorageAndNotify extends MethodProxy {

        @Override
        public String getMethodName() {
            return "freeStorageAndNotify";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOfLast(args, IPackageDataObserver.class, 0);
            if (index >= 0) { // 4.0.2
                IPackageDataObserver observer = (IPackageDataObserver) args[index];
                observer.onRemoveCompleted(getAppPkg(), true);
                return (int) 0;
            }

            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class CheckPackageStartable extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkPackageStartable";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            if (isAppPkg(pkg)) {
                return 0;
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetUidForSharedUser extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getUidForSharedUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String sharedUserName = (String) args[0];
            return PCore.get().getUidForSharedUser(sharedUserName);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class CanForwardTo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "canForwardTo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int sourceUserId = (int) args[2];
            int targetUserId = (int) args[3];
            return sourceUserId == targetUserId;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class IsPackageAvailable extends MethodProxy {

        @Override
        public String getMethodName() {
            return "isPackageAvailable";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkgName = (String) args[0];
            if (isAppPkg(pkgName)) {
                return true;
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetInstallerPackageName extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getInstallerPackageName";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return "com.android.vending";
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetPreferredActivities extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPreferredActivities";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceLastAppPkg(args);
            return method.invoke(who, args);
        }
    }


    static class GetComponentEnabledSetting extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getComponentEnabledSetting";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName component = (ComponentName) args[0];
            return VPackageManager.get().getComponentEnabledSetting(component, getAppUserId());
        }
    }


    static class RemovePackageFromPreferred extends MethodProxy {

        @Override
        public String getMethodName() {
            return "removePackageFromPreferred";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }
    }

    /**
     *
     * <p>
     * public ActivityInfo getServiceInfo(ComponentName className, int
     * flags, int userId)
     */
    static class GetServiceInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getServiceInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            int flags = (int) args[1];
            int userId = VUserHandle.myUserId();
            ServiceInfo info = VPackageManager.get().getServiceInfo(componentName, flags, userId);
            if (info != null && isFaceBookFilter(info.packageName)) { // lds
                return info;
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            info = (ServiceInfo) method.invoke(who, args);
            if (info == null || !isVisiblePackage(info.applicationInfo)) {
                return null;
            }
            return info;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackageUid extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackageUid";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkgName = (String) args[0];
            // lds
            return pkgName.equals(getHostPkg()) ? method.invoke(who, args) : VUserHandle.getAppId(VPackageManager.get().getPackageUid(pkgName, 0));
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    /**
     *
     * <p>
     * <p>
     * public ActivityInfo getActivityInfo(ComponentName className, int
     * flags, int userId)
     */
    static class GetActivityInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getActivityInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            if (getHostPkg().equals(componentName.getPackageName())) {
                return method.invoke(who, args);
            }
            int userId = VUserHandle.myUserId();
            int flags = (int) args[1];
            ActivityInfo info = VPackageManager.get().getActivityInfo(componentName, flags, userId);
            if (info == null || !isFaceBookFilter(info.packageName)) { // lds
                args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
                info = (ActivityInfo) method.invoke(who, args);
                if (info == null || !isVisiblePackage(info.applicationInfo)) {
                    return null;
                }
            }
            return info;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetPackageUidEtc extends GetPackageUid {
        @Override
        public String getMethodName() {
            return super.getMethodName() + "Etc";
        }
    }

    static class GetPackageInstaller extends MethodProxy {

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

        @Override
        public String getMethodName() {
            return "getPackageInstaller";
        }


        @Override
        public Object call(final Object who, Method method, Object... args) throws Throwable {
            final IInterface installer = (IInterface) method.invoke(who, args);
            final IPackageInstaller vInstaller = VPackageManager.get().getPackageInstaller();
            return Proxy.newProxyInstance(installer.getClass().getClassLoader(), installer.getClass().getInterfaces(),
                    new InvocationHandler() {

                        @TargetApi(Build.VERSION_CODES.LOLLIPOP)
                        private Object createSession(Object proxy, Method method, Object[] args) throws RemoteException {
                            SessionParams params = SessionParams.create((PackageInstaller.SessionParams) args[0]);
                            String installerPackageName = (String) args[1];
                            return vInstaller.createSession(params, installerPackageName, VUserHandle.myUserId());
                        }

                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            switch (method.getName()) {
                                case "createSession": {
                                    return createSession(proxy, method, args);
                                }
                                case "updateSessionAppIcon": {
                                    int sessionId = (int) args[0];
                                    Bitmap appIcon = (Bitmap) args[1];
                                    vInstaller.updateSessionAppIcon(sessionId, appIcon);
                                    return 0;
                                }
                                case "updateSessionAppLabel": {
                                    int sessionId = (int) args[0];
                                    String appLabel = (String) args[1];
                                    vInstaller.updateSessionAppLabel(sessionId, appLabel);
                                    return 0;
                                }
                                case "abandonSession": {
                                    vInstaller.abandonSession((Integer) args[0]);
                                    return 0;
                                }
                                case "openSession": {
                                    return vInstaller.openSession((Integer) args[0]);
                                }
                                case "getSessionInfo": {
                                    SessionInfo info = vInstaller.getSessionInfo((Integer) args[0]);
                                    if (info != null) {
                                        return info.alloc();
                                    }
                                    return null;
                                }
                                case "getAllSessions": {
                                    int userId = (int) args[0];
                                    List<SessionInfo> infos = vInstaller.getAllSessions(userId).getList();
                                    List<PackageInstaller.SessionInfo> sysInfos = new ArrayList<>(infos.size());
                                    for (SessionInfo info : infos) {
                                        sysInfos.add(info.alloc());
                                    }
                                    return ParceledListSliceCompat.create(sysInfos);
                                }
                                case "getMySessions": {
                                    String installerPackageName = (String) args[0];
                                    int userId = (int) args[1];
                                    List<SessionInfo> infos = vInstaller.getMySessions(installerPackageName, userId).getList();
                                    List<PackageInstaller.SessionInfo> sysInfos = new ArrayList<>(infos.size());
                                    for (SessionInfo info : infos) {
                                        sysInfos.add(info.alloc());
                                    }
                                    return ParceledListSliceCompat.create(sysInfos);
                                }
                                case "registerCallback": {
                                    IPackageInstallerCallback callback = (IPackageInstallerCallback) args[0];
                                    vInstaller.registerCallback(callback, VUserHandle.myUserId());
                                    return 0;
                                }
                                case "unregisterCallback": {
                                    IPackageInstallerCallback callback = (IPackageInstallerCallback) args[0];
                                    vInstaller.unregisterCallback(callback);
                                    return 0;
                                }
                                case "setPermissionsResult": {
                                    int sessionId = (int) args[0];
                                    boolean accepted = (boolean) args[1];
                                    vInstaller.setPermissionsResult(sessionId, accepted);
                                    return 0;
                                }
                                case "toString": {
                                    return "VPackageInstaller";
                                }
                                default:
                                    break;
                            }
                            throw new RuntimeException("Not support PackageInstaller method : " + method.getName());
                        }
                    });
        }
    }

    static class GetPackageGids extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackageGids";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }


    static class RevokeRuntimePermission extends MethodProxy {

        @Override
        public String getMethodName() {
            return "revokeRuntimePermission";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class ClearPackagePreferredActivities extends MethodProxy {

        @Override
        public String getMethodName() {
            return "clearPackagePreferredActivities";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }
    }


    static class ResolveContentProvider extends MethodProxy {

        @Override
        public String getMethodName() {
            return "resolveContentProvider";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String name = (String) args[0];
            int flags = (int) args[1];
            int userId = VUserHandle.myUserId();
            ProviderInfo info = VPackageManager.get().resolveContentProvider(name, flags, userId);
            if (info == null || !isFaceBookFilter(info.packageName)) { // lds
                args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
                info = (ProviderInfo) method.invoke(who, args);
                if (info != null && isVisiblePackage(info.applicationInfo)) {
                    return info;
                }
            }
            return info;
        }
    }


    @SuppressWarnings("unchecked")
    static class QueryIntentServices extends MethodProxy {

        @Override
        public String getMethodName() {
            return "queryIntentServices";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            int userId = VUserHandle.myUserId();
            List<ResolveInfo> appResult = VPackageManager.get().queryIntentServices((Intent) args[0],
                    (String) args[1], (Integer) args[2], userId);
            if (appResult != null) { // lds
                Iterator<ResolveInfo> iterator = appResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info == null || (info.activityInfo == null || isFaceBookFilter(info.activityInfo.packageName))) { // lds
                        continue;
                    }
                    iterator.remove();
                }
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            Object _hostResult = method.invoke(who, args);
            if (_hostResult != null && appResult != null) { // AOV vivo 21x
                List<ResolveInfo> hostResult = slice ? ParceledListSlice.getList.call(_hostResult)
                        : (List) _hostResult;
                if (hostResult != null) {
                    Iterator<ResolveInfo> iterator = hostResult.iterator();
                    while (iterator.hasNext()) {
                        ResolveInfo info = iterator.next();
                        if (info == null || info.serviceInfo == null || !isVisiblePackage(info.serviceInfo.applicationInfo)) {
                            iterator.remove();
                        }
                    }
                    appResult.addAll(hostResult);
                }
            }
            if (slice) {
                return ParceledListSliceCompat.create(appResult);
            }
            return appResult;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetPermissions extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPermissions";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return method.invoke(who, args);
        }
    }

    static class IsPackageForzen extends MethodProxy {

        @Override
        public String getMethodName() {
            return "isPackageForzen";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return false;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackageGidsEtc extends GetPackageGids {

        @Override
        public String getMethodName() {
            return super.getMethodName() + "Etc";
        }

    }

    @SuppressWarnings("unchecked")
    static class QueryIntentActivities extends MethodProxy {

        @Override
        public String getMethodName() {
            return "queryIntentActivities";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            int userId = VUserHandle.myUserId();
            List<ResolveInfo> appResult = VPackageManager.get().queryIntentActivities((Intent) args[0],
                    (String) args[1], (Integer) args[2], userId);
            if (appResult != null) { // lds
                Iterator<ResolveInfo> iterator = appResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info == null || (info.activityInfo == null || isFaceBookFilter(info.activityInfo.packageName))) { // lds
                        continue;
                    }
                    iterator.remove();
                }
            }

            Object _hostResult = method.invoke(who, args);
            if (_hostResult != null && appResult != null) {
                if (slice) { // lds
                    _hostResult = ParceledListSlice.getList.call(_hostResult);
                }
                List<ResolveInfo> hostResult = slice ? ParceledListSlice.getList.call(_hostResult)
                        : (List) _hostResult;
                if (appResult.size() == 0 && hostResult != null) {
                    Iterator<ResolveInfo> iterator = hostResult.iterator();
                    while (iterator.hasNext()) {
                        ResolveInfo info = iterator.next();
                        if (info != null && info.activityInfo != null && !PCore.get().isAppInstalled(info.activityInfo.packageName)) { // lds
                            continue;
                        }
                        iterator.remove();
                    }
                    appResult.addAll(hostResult);
                }
            }
            if (slice) {
                return ParceledListSliceCompat.create(appResult);
            }
            return appResult;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class ResolveService extends MethodProxy {

        @Override
        public String getMethodName() {
            return "resolveService";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Intent intent = (Intent) args[0];
            String resolvedType = (String) args[1];
            int flags = (int) args[2];
            int userId = VUserHandle.myUserId();
            ResolveInfo resolveInfo = VPackageManager.get().resolveService(intent, resolvedType, flags, userId);
            if (resolveInfo != null) {
                return resolveInfo;
            }
            return method.invoke(who, args); // lds
        }
    }


    static class ClearPackagePersistentPreferredActivities extends MethodProxy {

        @Override
        public String getMethodName() {
            return "clearPackagePersistentPreferredActivities";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }
    }

    static class GetPermissionGroupInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPermissionGroupInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String name = (String) args[0];
            int flags = (int) args[1];
            PermissionGroupInfo info = VPackageManager.get().getPermissionGroupInfo(name, flags);
            if (info != null) {
                return info;
            }
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    static class GetPermissionInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPermissionInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String name = (String) args[0];
            int flags = (int) args[args.length - 1];
            PermissionInfo info = VPackageManager.get().getPermissionInfo(name, flags);
            if (info != null) {
                return info;
            }
            return super.call(who, method, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static final class GetPackageInfo extends MethodProxy {
        /**
         * @see android.content.pm.PackageManager #MATCH_FACTORY_ONLY
         */
        private static final int MATCH_FACTORY_ONLY = 0x00200000;

        @Override
        public String getMethodName() {
            return "getPackageInfo";
        }

        @Override
        public boolean beforeCall(Object who, Method method, Object... args) {
            return args != null && args[0] != null;
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];

            String currentPkg = PClient.get().getCurrentPackage();

            int flags = (int) args[1];
            int userId = VUserHandle.myUserId();
            boolean z = true;
            int intValue = flags & -4194305;

            // lds
            if (isAppProcess() && GmsSupport.isGmsApp(pkg) && !SpecialComponentList.isGmsAppOrSupportGmsAppListContains(PClient.get().getCurrentPackage())
                    && PCore.get().getGoogleToolsState() != GmsSupport.GmsState.ENABLE_GMS_ALLUSER) { // 4.0.2
                return null;
            }
            if ((0x400000 & flags) != 0) {
                flags &= 0xFFBFFFFF;
                args[1] = (int) flags;
            }
            if ((flags & MATCH_FACTORY_ONLY) != 0) {
                return method.invoke(who, args);
            }

            PackageInfo packageInfo = VPackageManager.get().getPackageInfo(pkg, flags, userId);
            if (packageInfo != null && isFaceBookFilter(packageInfo.packageName)) { // lds
                if (Build.VERSION.SDK_INT < 28 || (134217728 & intValue) == 0) {
                    z = false;
                }
                if (Build.VERSION.SDK_INT >= 28 && ((intValue & 64) != 0 || z)) { // 重要代码，调起gp的关键
                    MethodParameterUtils.replaceLastAppUid(args);
                    try {
                        PackageInfo outPackageInfo = (PackageInfo) method.invoke(who, args);
                        if (outPackageInfo != null) {
                            PackageInfoPie.signingInfo.set(packageInfo,
                                    PackageInfoPie.signingInfo.get(outPackageInfo));
                            int length = outPackageInfo.signatures != null ? outPackageInfo.signatures.length : 0;
                            if (length > 0) {
                                Signature[] signatureArr = new Signature[length];
                                packageInfo.signatures = signatureArr;
                                System.arraycopy(outPackageInfo.signatures, 0, signatureArr, 0, length);
                            }
                        }
                    } catch (Throwable unused) {
                        //
                    }
                }
                return packageInfo;
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            packageInfo = (PackageInfo) method.invoke(who, args);
            if (packageInfo != null) {
                if (isVisiblePackage(packageInfo.applicationInfo)) {
                    return packageInfo;
                }
            }
            return null;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }

    }

    static class DeleteApplicationCacheFiles extends MethodProxy {

        @Override
        public String getMethodName() {
            return "deleteApplicationCacheFiles";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            IPackageDataObserver observer = (IPackageDataObserver) args[1];
            if (pkg.equals(getAppPkg())) {
                ApplicationInfo info = VPackageManager.get().getApplicationInfo(pkg, 0, getAppUserId());
                if (info != null) {
                    File dir = new File(info.dataDir);
                    FileUtils.deleteDir(dir);
                    dir.mkdirs();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        dir = new File(info.deviceProtectedDataDir);
                        FileUtils.deleteDir(dir);
                        dir.mkdirs();
                    }
                    if (observer != null) {
                        observer.onRemoveCompleted(pkg, true);
                    }
                    return 0;
                }
            }
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class SetApplicationBlockedSettingAsUser extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setApplicationBlockedSettingAsUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetApplicationEnabledSetting extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getApplicationEnabledSetting";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int pkgIndex = MethodParameterUtils.getIndex(args, String.class);
            if (pkgIndex >= 0) {
                String pkg = (String) args[pkgIndex];
                if (isAppPkg(pkg)) {
                    return PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
                }
                if (isHostOrOutSideVisiblePackage(pkg)) { // lds
                    args[1] = 0;
                    return method.invoke(who, args);
                }
                return PackageManager.COMPONENT_ENABLED_STATE_DISABLED;
            }
            return false;//method.invoke(who, args);
        }
    }

    static class CanRequestPackageInstalls extends MethodProxy {
        @Override
        public String getMethodName() {
            return "canRequestPackageInstalls";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return super.call(who, method, args);
        }
    }

    static class AddPackageToPreferred extends MethodProxy {

        @Override
        public String getMethodName() {
            return "addPackageToPreferred";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return 0;
        }
    }

    static class CheckPermission extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkPermission";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String permName = (String) args[0];
            if ("android.permission.ACCOUNT_MANAGER".equals(permName) || !permName.startsWith("android.permission")) {
                return PackageManager.PERMISSION_GRANTED;
            }
            String pkgName = (String) args[1];
            int userId = VUserHandle.myUserId();
            return VPackageManager.get().checkPermission(permName, pkgName, userId);
        }

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            return super.afterCall(who, method, args, result);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetPackagesForUid extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPackagesForUid";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int uid = (int) args[0];
            if (uid == getRealUid()) {
                VLog.e("VPackageManager", "uid = real uid");
                uid = VBinder.getCallingUid();
            }
            String[] pkgs = VPackageManager.get().getPackagesForUid(uid);
            if (pkgs == null) {
                return PCore.get().getUnHookPackageManager().getPackagesForUid(uid);
            }
            return pkgs;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class QuerySliceContentProviders extends QueryContentProviders {
        @Override
        public String getMethodName() {
            return "querySliceContentProviders";
        }
    }

    static class GetPersistentApplications extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPersistentApplications";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (ParceledListSliceCompat.isReturnParceledListSlice(method)) {
                return ParceledListSliceCompat.create(new ArrayList<ApplicationInfo>(0));
            } else {
                return new ArrayList<ApplicationInfo>(0);
            }
        }
    }

    @SuppressWarnings("unchecked")
    static class QueryContentProviders extends MethodProxy {

        @Override
        public String getMethodName() {
            return "queryContentProviders";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            String processName = (String) args[0];
            int vuid = (int) args[1];
            int flags = (int) args[2];
            List<ProviderInfo> infos = VPackageManager.get().queryContentProviders(processName, vuid, 0);
            return ParceledListSliceCompat.isReturnParceledListSlice(method) ? ParceledListSliceCompat.create(infos) : infos; // lds
        }

    }

    static class SetApplicationEnabledSetting extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setApplicationEnabledSetting";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    @SuppressLint("PackageManagerGetSignatures")
    static class CheckSignatures extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkSignatures";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (args.length == 2 && args[0] instanceof String && args[1] instanceof String) {
                String pkgNameOne = (String) args[0], pkgNameTwo = (String) args[1];
                if (TextUtils.equals(pkgNameOne, pkgNameTwo)) {
                    return PackageManager.SIGNATURE_MATCH;
                }
                return VPackageManager.get().checkSignatures(pkgNameOne, pkgNameTwo);
            }
            return method.invoke(who, args);
        }
    }

    static class checkUidSignatures extends MethodProxy {

        @Override
        public String getMethodName() {
            return "checkUidSignatures";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int uid1 = (int) args[0];
            int uid2 = (int) args[1];
            if (uid1 == uid2) {
                return PackageManager.SIGNATURE_MATCH;
            }
            String[] pkgs1 = PCore.getPM().getPackagesForUid(uid1);
            String[] pkgs2 = PCore.getPM().getPackagesForUid(uid2);
            if (pkgs1 == null || pkgs1.length == 0) {
                return PackageManager.SIGNATURE_UNKNOWN_PACKAGE;
            }
            if (pkgs2 == null || pkgs2.length == 0) {
                return PackageManager.SIGNATURE_UNKNOWN_PACKAGE;
            }
            // lds
            return (!Arrays.asList(pkgs1).contains("com.facebook.katana") || !Arrays.asList(pkgs2).contains("com.instagram.android"))
                    ? (VPackageManager.get().checkSignatures(pkgs1[0], pkgs2[0])) : PackageManager.SIGNATURE_MATCH;
        }
    }

    static class getNameForUid extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getNameForUid";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int uid = (int) args[0];

            return VPackageManager.get().getNameForUid(uid);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class DeletePackage extends MethodProxy {

        @Override
        public String getMethodName() {
            return "deletePackage";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            try {
                String pkgName = (String) args[0];
                PCore.get().uninstallPackage(pkgName);
                int observerIndex = ArrayUtils.indexOfLast(args, IPackageDeleteObserver.class, 0);
                int v1 = ArrayUtils.indexOfLast(args, IPackageDeleteObserver2.class, 0);
                if (observerIndex >= 0) { // 4.0.2
                    IPackageDeleteObserver observer = (IPackageDeleteObserver) args[observerIndex];
                    if (observer != null) {
                        observer.packageDeleted(pkgName, 0);
                        return 0;
                    }
                } else if (v1 >= 0) {
                    IPackageDeleteObserver2 observer2 = (IPackageDeleteObserver2) args[v1];
                    if (observer2 != null) {
                        observer2.onPackageDeleted(pkgName, 0, "done.");
                    }
                }
            } catch (Throwable e) {
                // Ignore
            }
            return 0;
        }

    }


    static class ActivitySupportsIntent extends MethodProxy {
        @Override
        public String getMethodName() {
            return "activitySupportsIntent";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName component = (ComponentName) args[0];
            Intent intent = (Intent) args[1];
            String resolvedType = (String) args[2];
            return VPackageManager.get().activitySupportsIntent(component, intent, resolvedType);
        }
    }


    static class ResolveIntent extends MethodProxy {

        @Override
        public String getMethodName() {
            return "resolveIntent";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            Intent intent = (Intent) args[0];
            String resolvedType = (String) args[1];
            int flags = (int) args[2];
            int userId = VUserHandle.myUserId();
            ResolveInfo resolveInfo = VPackageManager.get().resolveIntent(intent, resolvedType, flags, userId);
            if (resolveInfo == null) { // lds
                return method.invoke(who, args);
            }
            return resolveInfo;
        }
    }


    static class GetApplicationInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getApplicationInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String pkg = (String) args[0];
            String currentPkg = PClient.get().getCurrentPackage();
            if (isAppProcess() && GmsSupport.isGmsApp(pkg) && !SpecialComponentList.isGmsAppOrSupportGmsAppListContains(PClient.get().getCurrentPackage())
                    && PCore.get().getGoogleToolsState() != GmsSupport.GmsState.ENABLE_GMS_ALLUSER) { // 4.0.2 gms安装时为1
                return null;
            }
            int flags = (int) args[1];
            if (getHostPkg().equals(pkg)) {
                return method.invoke(who, args);
            }
            int userId = VUserHandle.myUserId();
            ApplicationInfo info = VPackageManager.get().getApplicationInfo(pkg, flags, userId);
            if (info != null && isFaceBookFilter(info.packageName)) { // lds
                return info;
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            info = (ApplicationInfo) method.invoke(who, args);
            if (info == null || !isVisiblePackage(info)) {
                return null;
            }
            return info;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetProviderInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getProviderInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            int flags = (int) args[1];
            if (getHostPkg().equals(componentName.getPackageName())) {
                return method.invoke(who, args);
            }
            int userId = VUserHandle.myUserId();
            ProviderInfo info = VPackageManager.get().getProviderInfo(componentName, flags, userId);
            if (info == null || !MethodProxy.isFaceBookFilter(info.packageName)) { // lds
                args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
                info = (ProviderInfo) method.invoke(who, args);
                if (info == null || !isVisiblePackage(info.applicationInfo)) {
                    return null;
                }
            }
            return info;
        }

    }

    static class SetComponentEnabledSetting extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setComponentEnabledSetting";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            int newState = (int) args[1];
            int flags = (int) args[2];
            VPackageManager.get().setComponentEnabledSetting(componentName, newState, flags, getAppUserId());
            return 0;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    @SuppressWarnings({"unchecked", "WrongConstant"})
    static class GetInstalledApplications extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getInstalledApplications";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            int flags = (Integer) args[0];
            int userId = VUserHandle.myUserId();
            List<ApplicationInfo> appInfos = VPackageManager.get().getInstalledApplications(flags, userId);
            // lds
            if (slice) {
                return ParceledListSliceCompat.create(appInfos);
            }
            return appInfos;
        }
    }

    @SuppressWarnings({"unchecked", "WrongConstant"})
    static class GetInstalledPackages extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getInstalledPackages";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            // lds
            int userId = VUserHandle.myUserId();
            int flags = (int) args[0];
            List<PackageInfo> packageInfos = null;
            if (isAppProcess()) {
                packageInfos = new ArrayList(PCore.get().getInstalledAppCount());
            } else {
                packageInfos = PCore.get().getUnHookPackageManager().getInstalledPackages(flags);
            }
            packageInfos.addAll(VPackageManager.get().getInstalledPackages(flags, userId));

            List<PackageInfo> newPkgInfos = new ArrayList(); // 4.0.2
            for (PackageInfo pif : packageInfos) {
                if (pif != null && !MethodProxy.isFaceBookFilter(pif.packageName)) {
                    continue;
                }

                newPkgInfos.add(pif);
            }

            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            if (ParceledListSliceCompat.isReturnParceledListSlice(method)) {
                return ParceledListSliceCompat.create(newPkgInfos);
            } else {
                return newPkgInfos;
            }
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }

    @SuppressWarnings("unchecked")
    static class QueryIntentReceivers extends MethodProxy {

        @Override
        public String getMethodName() {
            return "queryIntentReceivers";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            int userId = VUserHandle.myUserId();
            List<ResolveInfo> appResult = VPackageManager.get().queryIntentReceivers((Intent) args[0], (String) args[1],
                    (Integer) args[2], userId);
            if (appResult != null) { // lds
                Iterator<ResolveInfo> iterator = appResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info == null || (info.activityInfo == null || isFaceBookFilter(info.activityInfo.packageName))) { // lds
                        continue;
                    }
                    iterator.remove();
                }
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            Object _hostResult = method.invoke(who, args);
            List<ResolveInfo> hostResult = slice ? ParceledListSlice.getList.call(_hostResult)
                    : (List) _hostResult;
            if (hostResult != null && appResult != null) {
                Iterator<ResolveInfo> iterator = hostResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info == null || info.activityInfo == null || !isVisiblePackage(info.activityInfo.applicationInfo)) { // lds
                        iterator.remove();
                    }
                }
                appResult.addAll(hostResult);
            }
            if (slice) {
                return ParceledListSliceCompat.create(appResult);
            }
            return appResult;
        }
    }


    static class GetReceiverInfo extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getReceiverInfo";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            ComponentName componentName = (ComponentName) args[0];
            if (getHostPkg().equals(componentName.getPackageName())) {
                return method.invoke(who, args);
            }
            int flags = (int) args[1];
            ActivityInfo info = VPackageManager.get().getReceiverInfo(componentName, flags, 0);
            if (info == null || !isFaceBookFilter(info.packageName)) { // lds
                args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
                info = (ActivityInfo) method.invoke(who, args);
                if (info == null || !isVisiblePackage(info.applicationInfo)) {
                    return null;
                }
            }
            return info;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    @TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
    static class GetPermissionFlags extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getPermissionFlags";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            String name = (String) args[0];
            String packageName = (String) args[1];
            int userId = (int) args[2];
            PermissionInfo info = VPackageManager.get().getPermissionInfo(name, 0);
            if (info != null) {
                return 0;
            }
            // force userId to 0
            args[2] = 0;
            return method.invoke(who, args);
        }

    }


    static class SetPackageStoppedState extends MethodProxy {

        @Override
        public String getMethodName() {
            return "setPackageStoppedState";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    @SuppressWarnings("unchecked")
    @TargetApi(Build.VERSION_CODES.KITKAT)
    static class QueryIntentContentProviders extends MethodProxy {

        @Override
        public String getMethodName() {
            return "queryIntentContentProviders";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            boolean slice = ParceledListSliceCompat.isReturnParceledListSlice(method);
            int userId = VUserHandle.myUserId();
            List<ResolveInfo> appResult = VPackageManager.get().queryIntentContentProviders((Intent) args[0], (String) args[1],
                    (Integer) args[2], userId);
            if (appResult != null) { // lds
                Iterator<ResolveInfo> iterator = appResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info == null || (info.activityInfo == null || isFaceBookFilter(info.activityInfo.packageName))) { // lds
                        continue;
                    }
                    iterator.remove();
                }
            }
            args[ArrayUtils.indexOfLast(args, Integer.class)] = (int)0; // 4.0.2
            Object _hostResult = method.invoke(who, args);
            List<ResolveInfo> hostResult = slice ? ParceledListSlice.getList.call(_hostResult)
                    : (List) _hostResult;
            if (hostResult != null && appResult != null) {
                Iterator<ResolveInfo> iterator = hostResult.iterator();
                while (iterator.hasNext()) {
                    ResolveInfo info = iterator.next();
                    if (info != null && (info.providerInfo != null && (isVisiblePackage(info.providerInfo.applicationInfo)))) { // lds
                        continue;
                    }
                    iterator.remove();
                }
                appResult.addAll(hostResult);
            }
            if (ParceledListSliceCompat.isReturnParceledListSlice(method)) {
                return ParceledListSliceCompat.create(appResult);
            }
            return appResult;
        }

        @Override
        public boolean isEnable() {
            return isAppProcess();
        }
    }


    static class GetApplicationBlockedSettingAsUser extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getApplicationBlockedSettingAsUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return method.invoke(who, args);
        }
    }

    // lds
    @TargetApi(26)
    static class GetSharedLibraries extends MethodProxy {
        private static final String TAG = "VPM";

        @Override
        public Object afterCall(Object who, Method method, Object[] args, Object result) throws Throwable {
            if (result != null && Build.VERSION.SDK_INT >= 26 && (ParceledListSliceCompat.isReturnParceledListSlice(method))) { // 4.1.2
                List v0 = (List) ParceledListSlice.getList.call(result, new Object[0]);
                List v1 = VPackageManager.get().getSharedLibraryInfos(PClient.get().getCurrentPackage(), 0, 0);
                if (v1 != null && !v1.isEmpty()) {
                    if (v0 != null && !v0.isEmpty()) {
                        v1.addAll(v0);
                    }

                    return ParceledListSliceCompat.create(v1);
                }
            }
            return super.afterCall(who, method, args, result);
        }

        @Override
        public Object call(Object who, Method method, Object[] args) throws Throwable {
            int v0 = ArrayUtils.indexOf(args, String.class, 0);
            if (v0 >= 0) {
                String v3 = (String) args[v0];
                args[v0] = PCore.get().getHostPkg();
                VLog.v(TAG, "getSharedLibraries callingPackage " + v3, new Object[0]);
            }

            int v0_1 = ArrayUtils.indexOf(args, Integer.class, 0);
            if (v0_1 >= 0) {
                VLog.v(TAG, " getSharedLibraries flags 0x%x", (Integer) args[v0_1]);
                args[v0_1] = (int) (0xFFBFFFFF & ((Integer) args[v0_1]));
            }

            return method.invoke(who, args);
        }

        @Override
        public String getMethodName() {
            return "getSharedLibraries";
        }

        @Override
        public boolean isEnable() { // 4.1.2
            return isAppProcess();
        }
    }

    // 4.0.2
    static class DeletePackageAsUser extends DeletePackage {
        @Override
        public String getMethodName() {
            return "deletePackageAsUser";
        }
    }

    // 4.0.2
    static class GetInstallSourceInfo extends MethodProxy {

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            MethodParameterUtils.replaceFirstAppPkg(args);
            return super.call(who, method, args);
        }

        @Override
        public String getMethodName() {
            return "getInstallSourceInfo";
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    // 4.0.2
    static class SetApplicationCategoryHint extends MethodProxy {

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return 0;
        }

        @Override
        public String getMethodName() {
            return "setApplicationCategoryHint";
        }
    }


    static class InstallExistingPackageAsUser extends MethodProxy { // 4.1.2
        @Override
        public String getMethodName() {
            return "installExistingPackageAsUser";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (ArrayUtils.indexOfLast(args, String.class, 0) >= 0) {
                String v3 = (String) args[0];
                VLog.d("VPM", "installExistingPackageAsUser " + v3, new Object[0]);

                return (int) 1;
            }

            return super.call(who, method, args);
        }
    }
}
