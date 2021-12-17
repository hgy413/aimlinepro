package com.aimline.pro.client.hook.proxies.permission;

import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.os.IInterface;

import com.aimline.pro.GmsSupport;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.BinderInvocationStub;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastUidMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.ipc.VPackageManager;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.PermissionCompat;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;

import mirror.android.app.ActivityThread;
import mirror.android.app.ApplicationPackageManager;
import mirror.android.app.ApplicationPackageManagerSnow;
import mirror.android.permission.IPermissionManager;
import mirror.android.permission.PermissionManager;

public class PermissionManagerStub extends BinderInvocationProxy {

    public PermissionManagerStub() {
        super(IPermissionManager.Stub.asInterface, "permissionmgr");
    }

    @Override
    public boolean isEnvBad() {
        return getInvocationStub().getProxyInterface() != ActivityThread.sPermissionManager.get();
    }

    @Override
    public void inject() throws Throwable {
        IInterface in = getInvocationStub().getProxyInterface();
        if (ActivityThread.sPermissionManager != null) {
            ActivityThread.sPermissionManager.set(in);
        }
        if (BuildCompat.isS()) { // 4.1.2
            Object mPermissionM1 = ApplicationPackageManagerSnow.mPermissionManager(PCore.get().getContext().getPackageManager());
            if (mPermissionM1 != null) {
                PermissionManager.mPermissionManager(mPermissionM1, in);
                Object v0_1 = PermissionManager.mPermissionManager(mPermissionM1);
                VLog.e("PermissionManager", "mPermissionM1 isProxy " + Proxy.isProxyClass(v0_1.getClass()));
            }
        } else {
            PackageManager pm = PCore.get().getContext().getPackageManager();
            Object mPermissionManager = ApplicationPackageManager.mPermissionManager(pm);
            if (((IInterface) mPermissionManager) != in) {
                VLog.e("PermissionManager", "replace mPermissionManager " + mPermissionManager + ", with iInterface " + in);
                ApplicationPackageManager.mPermissionManager(pm, in);
            }
        }

        BinderInvocationStub hookBinder =
                new BinderInvocationStub(getInvocationStub().getBaseInterface());
        hookBinder.copyMethodProxies(getInvocationStub());
        hookBinder.replaceService("permissionmgr");
    }

    private static void replaceLastAppPackage(Object[] args) {
        int index;
        if (args == null || (index = ArrayUtils.indexOfFirst(args, String.class)) == -1) {
            return;
        }
        args[index] = PCore.get().getHostPkg();
    }

    private static void replaceLastAppUid(Object[] args) {
        int indexOfLast = ArrayUtils.indexOfLast(args, Integer.class);
        if (indexOfLast != -1) {
            int uid = (int) args[indexOfLast];
            if (uid == VUserHandle.myUserId()) {
                args[indexOfLast] = PCore.get().myUserId();
            }
        }
    }

    private static void replaceIndexUid(Object[] args, int i) {
        int uid = (int) args[i];
        if (uid == VUserHandle.myUserId()) {
            args[i] = PCore.get().myUserId();
        }
    }

    public static class GetWhitelistedRestrictedPermissions extends ReplaceCallingPkgMethodProxy {
        public GetWhitelistedRestrictedPermissions(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppUid(objArr);
                return super.call(who, method, objArr);
            } catch (Exception unused) {
                return new ArrayList(0);
            }
        }
    }

    public static class ShouldShowRequestPermissionRationale extends MethodProxy {
        public ShouldShowRequestPermissionRationale() {
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            if (objArr[1] instanceof String) {
                objArr[1] = PCore.get().getHostPkg();
            }
            replaceLastAppUid(objArr);
            return super.call(who, method, objArr);
        }

        public String getMethodName() {
            return "shouldShowRequestPermissionRationale";
        }
    }

    public static class IsPermissionRevokedByPolicy extends ReplaceLastPkgMethodProxy {
        public IsPermissionRevokedByPolicy(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppUid(objArr);
                return super.call(who, method, objArr);
            } catch (Throwable unused) {
                return false;
            }
        }
    }

    public static class StartOneTimePermissionSession extends ReplaceCallingPkgMethodProxy {
        public StartOneTimePermissionSession(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceIndexUid(objArr, 1);
                return super.call(who, method, objArr);
            } catch (Throwable unused) {
                return false;
            }
        }
    }

    public static class StopOneTimePermissionSession extends ReplaceCallingPkgMethodProxy {
        public StopOneTimePermissionSession(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppUid(objArr);
                return super.call(who, method, objArr);
            } catch (Throwable unused) {
                return false;
            }
        }
    }

    public static class SetAutoRevokeWhitelisted extends ReplaceLastUidMethodProxy {
        public SetAutoRevokeWhitelisted(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppPackage(objArr);
                return super.call(who, method, objArr);
            } catch (Exception unused) {
                return true;
            }
        }
    }

    public static class IsAutoRevokeWhitelisted extends ReplaceLastUidMethodProxy {
        public IsAutoRevokeWhitelisted(String str) {
            super(str);
        }

        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            try {
                replaceLastAppPackage(objArr);
                return super.call(who, method, objArr);
            } catch (Exception unused) {
                return true;
            }
        }
    }

    public static class CheckPermission extends MethodProxy {
        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            String str = (String) objArr[0];
            String str2 = (String) objArr[1];
            int c = VUserHandle.myUserId();
            if ("android.permission.ACCOUNT_MANAGER".equals(str) ||
                    !str.startsWith("android.permission")) {
                return 0;
            }
            if ((!PermissionCompat.DANGEROUS_PERMISSION.contains(str)
                    || PCore.get().getHostDangerousPermission().contains(str))
                    && !GmsSupport.isGoogleAppOrService(PClient.get().getCurrentPackage())) {
                return VPackageManager.get().checkPermission(str, str2, c);
            }
            return 0;
        }

        public String getMethodName() {
            return "checkPermission";
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    public static class GetPermissionFlags extends MethodProxy {
        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            replaceLastAppUid(objArr);
            return method.invoke(who, objArr);
        }

        public String getMethodName() {
            return "getPermissionFlags";
        }
    }

    public static class GetPermissionGroupInfo extends MethodProxy {
        @Override
        public Object call(Object who, Method method, Object... objArr) throws Throwable {
            String name = (String) objArr[0];
            PermissionGroupInfo a = VPackageManager.get().getPermissionGroupInfo(name, 0);
            if (a != null) {
                return a;
            }
            return super.call(who, method, objArr);
        }

        public String getMethodName() {
            return "getPermissionGroupInfo";
        }

        @Override
        public boolean isEnable() {
            return MethodProxy.isAppProcess();
        }
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("checkDeviceIdentifierAccess"));
        addMethodProxy(new ResultStaticMethodProxy("addOnPermissionsChangeListener", null));
        addMethodProxy(new ResultStaticMethodProxy("removeOnPermissionsChangeListener", null));
        addMethodProxy(new ResultStaticMethodProxy("addPermission", true)); // 4.1.2
        addMethodProxy(new ResultStaticMethodProxy("addPermissionAsync", true)); // dk
        addMethodProxy(new ResultStaticMethodProxy("removePermission", null));
        addMethodProxy(new ResultStaticMethodProxy("updatePermissionFlags", null));
        addMethodProxy(new GetPermissionGroupInfo());
        addMethodProxy(new GetPermissionFlags());
        addMethodProxy(new CheckPermission());
        addMethodProxy(
                new GetWhitelistedRestrictedPermissions("getWhitelistedRestrictedPermissions"));
        addMethodProxy(new ResultStaticMethodProxy("addWhitelistedRestrictedPermission", true));
        addMethodProxy(new ResultStaticMethodProxy("removeWhitelistedRestrictedPermission", true));
        addMethodProxy(new ShouldShowRequestPermissionRationale());
        addMethodProxy(new IsPermissionRevokedByPolicy("isPermissionRevokedByPolicy"));
        addMethodProxy(new StartOneTimePermissionSession("startOneTimePermissionSession"));
        addMethodProxy(new StopOneTimePermissionSession("stopOneTimePermissionSession"));
        addMethodProxy(new ReplaceLastUidMethodProxy("getAutoRevokeExemptionRequestedPackages"));
        addMethodProxy(new ReplaceLastUidMethodProxy("getAutoRevokeExemptionGrantedPackages"));
        addMethodProxy(new SetAutoRevokeWhitelisted("setAutoRevokeWhitelisted"));
        addMethodProxy(new IsAutoRevokeWhitelisted("isAutoRevokeWhitelisted"));
    }
}
