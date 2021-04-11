package com.lody.virtual.client.hook.proxies.notification;

import android.os.Build;
import android.os.IInterface;

import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.hook.annotations.Inject;
import com.lody.virtual.client.hook.base.MethodInvocationProxy;
import com.lody.virtual.client.hook.base.MethodInvocationStub;
import com.lody.virtual.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.lody.virtual.client.hook.base.StaticMethodProxy;
import com.lody.virtual.client.hook.utils.MethodParameterUtils;
import com.lody.virtual.helper.compat.BuildCompat;
import com.lody.virtual.helper.compat.NotificationChannelCompat;

import java.lang.reflect.Method;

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
        }

        if(BuildCompat.isOreo()) {
            addMethodProxy(new ReplaceCallingPkgMethodProxy("createNotificationChannelGroups"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannelGroups"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("deleteNotificationChannelGroup"));
            addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannelForPackage"));  // lds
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
                        args[0] = VirtualCore.get().getHostPkg();
                        args[1] = VirtualCore.get().getHostPkg();
                        return super.call(who, method, args);
                    }
                });
            } else {
                addMethodProxy(new ReplaceCallingPkgMethodProxy("getNotificationChannels"));
            }

            if (BuildCompat.isQ()) { // lds
                addMethodProxy(new StaticMethodProxy("getNotificationChannel") {
                    @Override
                    public Object call(Object who, Method method, Object... args) throws Throwable {
                        args[0] = VirtualCore.get().getHostPkg();
                        args[2] = VirtualCore.get().getHostPkg();
                        return super.call(who, method, args);
                    }
                });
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
            addMethodProxy(new ReplaceCallingPkgMethodProxy("canNotifyAsPackage"));
        }
        if (Build.VERSION.SDK_INT >= 30) {
            addMethodProxy(new StaticMethodProxy("getConversationNotificationChannel") {
                @Override
                public Object call(Object who, Method method, Object... args) throws Throwable {
                    args[0] = VirtualCore.get().getHostPkg();
                    args[2] = VirtualCore.get().getHostPkg();
                    return super.call(who, method, args);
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
