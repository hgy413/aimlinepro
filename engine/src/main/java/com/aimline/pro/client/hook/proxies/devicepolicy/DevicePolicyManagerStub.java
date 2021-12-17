package com.aimline.pro.client.hook.proxies.devicepolicy;

import android.content.ComponentName;
import android.content.Context;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.FallbackReplaceLastUserIdMethodProxy;
import com.aimline.pro.client.hook.base.FallbackResultMethodProxy;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastUidMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.helper.compat.BuildCompat;

import java.lang.reflect.Method;

import mirror.android.app.admin.IDevicePolicyManager;

/**
 * Created by wy on 2017/10/20.
 */

public class DevicePolicyManagerStub extends BinderInvocationProxy {
    public DevicePolicyManagerStub() {
        super(IDevicePolicyManager.Stub.asInterface, Context.DEVICE_POLICY_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new GetStorageEncryptionStatus());
        addMethodProxy(new ResultStaticMethodProxy("getDeviceOwnerComponent", null));
        addMethodProxy(new ReplaceLastUidMethodProxy("getAccountTypesWithManagementDisabledAsUser"));
        addMethodProxy(new FallbackReplaceLastUserIdMethodProxy("getProfileOwnerName", "unknown"));
        addMethodProxy(new FallbackReplaceLastUserIdMethodProxy("getProfileOwnerAsUser",null));
        addMethodProxy(new ResultStaticMethodProxy("notifyPendingSystemUpdate", null));
        addMethodProxy(new ResultStaticMethodProxy("getActiveAdmins", null));
        addMethodProxy(new ResultStaticMethodProxy("isAdminActive", false));
        addMethodProxy(new ResultStaticMethodProxy("isDeviceProvisioned", true));
        addMethodProxy(new ResultStaticMethodProxy("getDeviceOwnerName", "unknown"));
        addMethodProxy(new ResultStaticMethodProxy("clearDeviceOwner", null));
        addMethodProxy(new FallbackResultMethodProxy("hasDeviceOwner", false));
        addMethodProxy(new FallbackResultMethodProxy("removeActiveAdmin", null));
        addMethodProxy(new FallbackResultMethodProxy("getDeviceOwnerUserId",
                PCore.get().myUserId()));
        addMethodProxy(new FallbackResultMethodProxy("setProfileEnabled", null));
        addMethodProxy(new FallbackResultMethodProxy("setProfileName", null));
        addMethodProxy(new FallbackResultMethodProxy("clearProfileOwner", null));
        addMethodProxy(new FallbackResultMethodProxy("hasUserSetupCompleted",null));
        addMethodProxy(new FallbackResultMethodProxy("setUserRestriction",null));
        addMethodProxy(new FallbackResultMethodProxy("getUserRestrictions",null));
        addMethodProxy(new FallbackResultMethodProxy("addCrossProfileIntentFilter",null));
        addMethodProxy(new FallbackResultMethodProxy("clearCrossProfileIntentFilters",null));
        addMethodProxy(new FallbackResultMethodProxy("createAndManageUser",null));
        addMethodProxy(new FallbackResultMethodProxy("removeUser", false));
        addMethodProxy(new FallbackResultMethodProxy("switchUser", false));
        addMethodProxy(new FallbackResultMethodProxy("startUserInBackground", 0));
        addMethodProxy(new FallbackResultMethodProxy("stopUser", 0));
        addMethodProxy(new FallbackResultMethodProxy("logoutUser", 0));
        addMethodProxy(new ResultStaticMethodProxy("setGlobalSetting",null));
        addMethodProxy(new ResultStaticMethodProxy("setSystemSetting",null));
        addMethodProxy(new ResultStaticMethodProxy("setSecureSetting",null));
        addMethodProxy(new ResultStaticMethodProxy("setLocationEnabled",null));
        addMethodProxy(new ResultStaticMethodProxy("setBackupServiceEnabled",null));
        addMethodProxy(new ResultStaticMethodProxy("setLogoutEnabled",null));
        addMethodProxy(new FallbackResultMethodProxy("isBackupServiceEnabled", false));
        addMethodProxy(new FallbackResultMethodProxy("isLogoutEnabled", false));
        addMethodProxy(new ResultStaticMethodProxy("setActiveAdmin",null));
        addMethodProxy(new GetKeyguardDisabledFeatures());
        if (BuildCompat.isR()) {
            addMethodProxy(new ResultStaticMethodProxy("getFactoryResetProtectionPolicy", null));
        }


        // 4.0.2
        addMethodProxy(new GetDeviceOwnerComponent());
        addMethodProxy(new NotifyPendingSystemUpdate());
        addMethodProxy(new NotifyPendingSystemUpdate());
        addMethodProxy(new GetProfileOwnerName());
        addMethodProxy(new GetDeviceOwnerName());

         addMethodProxy(new ResultStaticMethodProxy("setPasswordQuality", null));
    }

    public class GetKeyguardDisabledFeatures extends MethodProxy {
        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            try {
                return super.call(obj, method, objArr);
            } catch (Throwable unused) {
                return 0;
            }
        }

        public String getMethodName() {
            return "getKeyguardDisabledFeatures";
        }
    }

    public static class GetStorageEncryptionStatus extends MethodProxy {
        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            objArr[0] = PCore.get().getHostPkg();
            return method.invoke(obj, objArr);
        }

        public String getMethodName() {
            return "getStorageEncryptionStatus";
        }
    }

    // 4.0.2
    private static class GetDeviceOwnerComponent extends MethodProxy {
        @Override
        public String getMethodName() {
            return "getDeviceOwnerComponent";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return new ComponentName(getAppPkg(), "");
        }
    }

    // 4.0.2
    static class NotifyPendingSystemUpdate extends MethodProxy {

        @Override
        public String getMethodName() {
            return "notifyPendingSystemUpdate";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return 0;
        }
    }

    // 4.0.2
    static class GetProfileOwnerName extends MethodProxy {

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return null;
        }

        @Override
        public String getMethodName() {
            return "getProfileOwnerName";
        }
    }

    // 4.0.2
    static class GetDeviceOwnerName extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getDeviceOwnerName";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return null;
        }
    }
}
