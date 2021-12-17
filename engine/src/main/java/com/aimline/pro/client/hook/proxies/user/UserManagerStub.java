package com.aimline.pro.client.hook.proxies.user;

import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.helper.utils.ArrayUtils;
import com.aimline.pro.helper.utils.VLog;
import com.aimline.pro.os.VUserHandle;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;

import mirror.android.content.pm.UserInfo;
import mirror.android.os.IUserManager;
import mirror.android.os.UserHandle;

/**
 *
 */
@TargetApi(Build.VERSION_CODES.JELLY_BEAN_MR1)
public class UserManagerStub extends BinderInvocationProxy {

    public UserManagerStub() {
        super(IUserManager.Stub.asInterface, Context.USER_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("setApplicationRestrictions"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getApplicationRestrictions"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getApplicationRestrictionsForUser"));
        addMethodProxy(new ResultStaticMethodProxy("getProfileParent", null));
        addMethodProxy(new ResultStaticMethodProxy("getUserIcon", null));
        addMethodProxy(new ResultStaticMethodProxy("isUserUnlocked", true));
        addMethodProxy(new ResultStaticMethodProxy("getUserInfo", UserInfo.ctor.newInstance(0, "Admin", UserInfo.FLAG_PRIMARY.get())));
        addMethodProxy(new ResultStaticMethodProxy("getDefaultGuestRestrictions", null));
        addMethodProxy(new ResultStaticMethodProxy("setDefaultGuestRestrictions", null));
        addMethodProxy(new ResultStaticMethodProxy("removeRestrictions", null));
        addMethodProxy(new ResultStaticMethodProxy("getUsers", Collections.singletonList(UserInfo.ctor.newInstance(0, "Admin", UserInfo.FLAG_PRIMARY.get()))));
        addMethodProxy(new ResultStaticMethodProxy("createUser", null));
        addMethodProxy(new ResultStaticMethodProxy("createProfileForUser", null));

        // 4.0.2
        addMethodProxy(new ResultStaticMethodProxy("isManagedProfile", false));
        addMethodProxy(new ResultStaticMethodProxy("setUserEnabled", null));
        addMethodProxy(new ResultStaticMethodProxy("removeUser", false));
        addMethodProxy(new ResultStaticMethodProxy("setUserName", null));
        addMethodProxy(new ResultStaticMethodProxy("setUserIcon", null));
        addMethodProxy(new ResultStaticMethodProxy("canAddMoreManagedProfiles", false));
        addMethodProxy(new ResultStaticMethodProxy("setUserRestrictions", null));
        addMethodProxy(new ResultStaticMethodProxy("setUserRestriction", null));
        addMethodProxy(new ResultStaticMethodProxy("markGuestForDeletion", true));
        addMethodProxy(new ResultStaticMethodProxy("createRestrictedProfile", null));
        addMethodProxy(new ResultStaticMethodProxy("getPrimaryUser", null));
        addMethodProxy(new ResultStaticMethodProxy("hasBaseUserRestriction", false));
        addMethodProxy(new GetProfiles()); // 4.1.2
        addMethodProxy(new StaticMethodProxy("getProfileIds") { // dk
            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                try {
                    if ((int)args[0] == VUserHandle.myUserId()) {
                        args[0] = (int)VUserHandle.realUserId();
                    }
                    return super.call(who, method, args);
                } catch (Throwable throwable) {
                    return new int[]{0};
                }
            }
        });
    }

    class GetProfiles extends MethodProxy {

        @Override
        public String getMethodName() {
            return "getProfiles";
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOfLast(args, Integer.class, 0);
            if(index >= 0) {
                int v2 = VUserHandle.getCallingUserId();
                int v3 = UserHandle.getCallingUserId();
                int v0_1 = (int)(((Integer)args[index]));
                VLog.d("VUM", "getProfiles " + v2 + ", " + v0_1 + ", " + v3, new Object[0]);

                return v3 == v0_1 ? super.call(who, method, args) : new ArrayList();
            }
            return super.call(who, method, args);
        }
    }
}
