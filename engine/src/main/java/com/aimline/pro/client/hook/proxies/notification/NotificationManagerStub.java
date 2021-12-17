package com.aimline.pro.client.hook.proxies.notification;

import android.os.Build;
import android.os.IInterface;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.MethodInvocationProxy;
import com.aimline.pro.client.hook.base.MethodInvocationStub;
import com.aimline.pro.client.hook.base.MethodProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.ResultStaticMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.compat.NotificationChannelCompat;
import com.aimline.pro.helper.compat.ParceledListSliceCompat;
import com.aimline.pro.helper.utils.ArrayUtils;

import java.lang.reflect.Method;
import java.util.ArrayList;

import mirror.android.app.NotificationManager;
import mirror.android.widget.Toast;

/**
 *
 * @see android.app.NotificationManager
 * @see android.widget.Toast
 */
@Inject(MethodProxies.class)
public class NotificationManagerStub extends MethodInvocationProxy<MethodInvocationStub<IInterface>> {

    public NotificationManagerStub() {
        super(new MethodInvocationStub<IInterface>(NotificationManager.getService.call()));
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("enqueueToast"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("enqueueToastForLog"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("enqueueToastEx"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("cancelToast"));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("removeAutomaticZenRules"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getImportance"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("areNotificationsEnabled"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("setNotificationPolicy"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationPolicy"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("setNotificationPolicyAccessGranted"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("isNotificationPolicyAccessGranted"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("isNotificationPolicyAccessGrantedForPackage"));
        }
        if ("samsung".equalsIgnoreCase(Build.BRAND) || "samsung".equalsIgnoreCase(Build.MANUFACTURER)) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("removeEdgeNotification"));
            if (BuildCompat.isPie()) { // dk
                addMethodProxy(new ResultStaticMethodProxy("enqueueToastLog", null));
            }
        }

        if(BuildCompat.isOreo()) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("createNotificationChannelGroups"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannelGroups"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannelForPackage"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("createNotificationChannelsForPackage"));
            addMethodProxy(new StaticMethodProxy("createNotificationChannels") { // lds
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    MethodParameterUtils.replaceFirstAppPkg(args);
                    if (args.length > 0) {
                        try {
                            NotificationChannelCompat.updateChannelGroups(args[args.length - 1]);
                        } catch (Exception e) {
                            //
                        }
                    }
                    return super.call(who, method, args);
                }
            });

            if (BuildCompat.isQ()) { // lds
                addMethodProxy(new StaticMethodProxy("getNotificationChannels") { // lds
                    @Override
                    public Object call(Object who, Method method, Object... args) throws Throwable {
                        args[0] = PCore.get().getHostPkg();
                        args[1] = PCore.get().getHostPkg();
                        try {
                            return super.call(who, method, args);
                        } catch (Throwable ignore) {
                            return ParceledListSliceCompat.create(new ArrayList());
                        }
                    }
                });
            } else {
                addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannels"));
            }

            if (BuildCompat.isQ()) { // lds
                addMethodProxy(new StaticMethodProxy("getNotificationChannel") {
                    @Override
                    public Object call(Object who, Method method, Object... args) throws Throwable {
                        args[0] = PCore.get().getHostPkg();
                        args[2] = PCore.get().getHostPkg();
                        try {
                            return super.call(who, method, args);
                        } catch (Throwable ignore) {
                            return ParceledListSliceCompat.create(new ArrayList());
                        }
                    }
                });
				// 4.0.2
                addMethodProxy(new ResultStaticMethodProxy("setNotificationDelegate", null));
                addMethodProxy(new ResultStaticMethodProxy("getNotificationDelegate", null));
                addMethodProxy(new ResultStaticMethodProxy("canNotifyAsPackage", Boolean.valueOf(false)));
            } else {
                addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannel"));
            }
        }

        // lds
        if (Build.VERSION.SDK_INT >= 23) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getAppActiveNotifications"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getActiveNotifications"));
        }

        addMethodProxy(new ReplaceCallingPkgMethodProxy("setInterruptionFilter"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getPackageImportance"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("areBubblesAllowed"));
        if (Build.VERSION.SDK_INT >= 29) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("shouldHideSilentStatusIcons"));
            addMethodProxy(new ReplaceLastPkgMethodProxy("isPackagePaused")); // dk
            addMethodProxy(new ReplaceCallingPkgMethodProxy("canNotifyAsPackage"));
            addMethodProxy(new ResultStaticMethodProxy("shouldGroupPkg", Boolean.valueOf(false))); // dk
        }
     	// 4.0.2
        if (Build.VERSION.SDK_INT >= 28) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannelGroup"));
        }

        if (Build.VERSION.SDK_INT >= 30) {
            addMethodProxy(new ResultStaticMethodProxy("enqueueToastForDex", null)); // dk
            addMethodProxy(new StaticMethodProxy("getConversationNotificationChannel") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    args[0] = PCore.get().getHostPkg();
                    args[2] = PCore.get().getHostPkg();
                    args[1] = PCore.get().myUserId();
                    try {
                        return super.call(who, method, args);
                    } catch (Exception unused) {
                        return null;
                    }
                }
            });
        }

        if (Build.VERSION.SDK_INT >= 31) { // 4.1.2
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getBubblePreferenceForPackage") {
                @Override
                public boolean beforeCall(Object who, Method method, Object... args) {
                    int v0 = ArrayUtils.indexOf(args, Integer.class, 0);
                    if(v0 >= 0) {
                        args[v0] = (int) MethodProxy.getRealUid();
                    }
                    return super.beforeCall(who, method, args);
                }
            });
        }
    }

    @Override
    public void inject() throws Throwable {
        NotificationManager.sService.set(getInvocationStub().getProxyInterface());
        Toast.sService.set(getInvocationStub().getProxyInterface());
    }

    @Override
    public boolean isEnvBad() {
        return NotificationManager.getService.call() != getInvocationStub().getProxyInterface();
    }
}
