package com.aimline.pro.client.hook.proxies.phonesubinfo;

import android.annotation.SuppressLint;
import android.content.Context;

import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.hook.annotations.Inject;
import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;
import com.aimline.pro.client.hook.base.ReplaceLastPkgMethodProxy;
import com.aimline.pro.client.hook.base.StaticMethodProxy;
import com.aimline.pro.client.hook.utils.MethodParameterUtils;
import com.aimline.pro.helper.compat.BuildCompat;

import java.lang.reflect.Method;

import mirror.com.android.internal.telephony.IPhoneSubInfo;

/**
 *
 * @see android.telephony.TelephonyManager
 */
@Inject(MethodProxies.class)
public class PhoneSubInfoStub extends BinderInvocationProxy {
	public PhoneSubInfoStub() {
		super(IPhoneSubInfo.Stub.asInterface, "iphonesubinfo");
	}

	@Override
	protected void onBindMethods() {
		super.onBindMethods();
        addMethodProxy(new ReplaceLastPkgMethodProxy("getNaiForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getDeviceSvn"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getDeviceSvnUsingSubId"));
        addMethodProxy(new StaticMethodProxy("getSubscriberId") { // lds
            @Override
            public boolean beforeCall(Object who, Method method, Object... args) {
                MethodParameterUtils.replaceLastAppPkg(args);
                return super.beforeCall(who, method, args);
            }

            @Override
            public Object call(Object who, Method method, Object... args) throws Throwable {
                return BuildCompat.isQ() ? "unknown" : super.call(who, method, args);
            }
        });
        addMethodProxy(new GetSubscriberIdForSubscriber("getSubscriberIdForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getGroupIdLevel1"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getGroupIdLevel1ForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getLine1AlphaTag"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getLine1AlphaTagForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getMsisdn"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getMsisdnForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getVoiceMailNumber"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getVoiceMailNumberForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getVoiceMailAlphaTag"));
        addMethodProxy(new ReplaceLastPkgMethodProxy("getVoiceMailAlphaTagForSubscriber"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getLine1Number"));
        addMethodProxy(new GetLine1NumberForSubscriber()); // dk
    }

    public static class GetSubscriberIdForSubscriber extends ReplaceLastPkgMethodProxy { // dk
        public GetSubscriberIdForSubscriber(String str) {
            super(str);
        }

        @SuppressLint("WrongConstant")
        public Object call(Object obj, Method method, Object... objArr) throws Throwable {
            if (PCore.get().getContext()
                    .checkCallingOrSelfPermission("android.permission.READ_PHONE_STATE") != 0) {
                return "";
            }
            try {
                return super.call(obj, method, objArr);
            } catch (Throwable unused) {
                return "";
            }
        }
    }

    static class GetLine1NumberForSubscriber extends ReplaceCallingPkgMethodProxy { // 4.1.2
        public GetLine1NumberForSubscriber() {
            super("getLine1NumberForSubscriber");
        }

        @Override
        public Object call(Object who, Method method, Object... args) throws Throwable {
            try {
                Context context = PCore.get().getContext();
                if (context != null) {
                    int v2 = context.checkCallingPermission("android.permission.READ_PHONE_NUMBERS");
                    int v3 = context.checkCallingPermission("android.permission.READ_SMS");
                    int v1_1 = context.checkCallingPermission("android.permission.READ_PHONE_STATE");
                    return v2 != -1 || v3 != -1 || v1_1 != -1 ? super.call(who, method, args) : null;
                }

                return super.call(who, method, args);
            } catch (Throwable v6) {
                v6.printStackTrace();
                return null;
            }
        }
    }

}
