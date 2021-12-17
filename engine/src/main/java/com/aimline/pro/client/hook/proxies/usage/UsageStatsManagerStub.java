package com.aimline.pro.client.hook.proxies.usage;

import android.annotation.TargetApi;
import android.content.Context;
import android.os.Build;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.compat.ParceledListSliceCompat;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;
import java.util.Collections;

import mirror.android.app.IUsageStatsManager;

/**
 * Created by caokai on 2017/9/8.
 */
@TargetApi(Build.VERSION_CODES.LOLLIPOP_MR1)
public class UsageStatsManagerStub extends BinderInvocationProxy {

    public UsageStatsManagerStub() {
        super(IUsageStatsManager.Stub.asInterface, Context.USAGE_STATS_SERVICE);
    }


    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceLastPkgMethodProxy("queryUsageStats"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("queryConfigurations"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("queryEvents"));
        // 4.1.2
        addMethodProxy(new ResultStaticMethodProxy("setAppStandbyBucket", null));
        addMethodProxy(new ResultStaticMethodProxy("setAppStandbyBuckets", null));
        addMethodProxy(new ResultStaticMethodProxy("registerAppUsageObserver", null));
        addMethodProxy(new ResultStaticMethodProxy("unregisterAppUsageObserver", null));
        addMethodProxy(new ResultStaticMethodProxy("whitelistAppTemporarily", null));
        addMethodProxy(new GetAppStandbyBucket());
        addMethodProxy(new GetAppStandbyBuckets());

        addMethodProxy(new StaticMethodProxy("setAppInactive"){
            @Override
            public Object call(Object who, Method method, Object... args) {
                int userId = args.length > 2 ? (int) args[2] : 0;
                VActivityManager.get().setAppInactive((String) args[0], (Boolean)args[1], userId);
                return 0;
            }
        });
        addMethodProxy(new StaticMethodProxy("isAppInactive") {
            @Override
            public Object call(Object who, Method method, Object... args) {
                int userId = args.length > 1 ? (int) args[1] : 0;
                return VActivityManager.get().isAppInactive((String) args[0], userId);
            }
        });
        addMethodProxy(new ReplacePkgAndUserIdMethodProxy("whitelistAppTemporarily"));
    }

    private class ReplacePkgAndUserIdMethodProxy extends ReplaceLastPkgMethodProxy{
        public ReplacePkgAndUserIdMethodProxy(String name) {
            super(name);
        }
        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            if (args[args.length - 1] instanceof Integer) {
                args[args.length - 1] = 0;
            }
            return super.call(who, method, args);
        }
    }

    class GetAppStandbyBucket extends ReplaceLastPkgMethodProxy { // 4.1.2
        public GetAppStandbyBucket() {
            super("getAppStandbyBucket");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            int index = ArrayUtils.indexOfLast(args, String.class, 0);
            if (index >= 0) {
                if (PCore.get().isAppInstalled(((String) args[index]))) {
                    args[index] = PCore.get().getHostPkg();
                    return super.call(who, method, args);
                }

                return (int) 10;
            }

            return super.call(who, method, args);
        }
    }

    class GetAppStandbyBuckets extends ReplaceLastPkgMethodProxy { // 4.1.2

        public GetAppStandbyBuckets() {
            super("getAppStandbyBuckets");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            return ParceledListSliceCompat.create(Collections.emptyList());
        }
    }

}
