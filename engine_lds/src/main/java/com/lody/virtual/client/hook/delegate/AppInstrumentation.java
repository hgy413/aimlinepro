package com.lody.virtual.client.hook.delegate;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.os.Build;
import android.os.Bundle;

import com.lody.virtual.client.VClient;
import com.lody.virtual.client.core.InvocationStubManager;
import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.fixer.ActivityFixer;
import com.lody.virtual.client.fixer.ContextFixer;
import com.lody.virtual.client.hook.proxies.am.HCallbackStub;
import com.lody.virtual.client.interfaces.IInjector;
import com.lody.virtual.helper.compat.ActivityManagerCompat;
import com.lody.virtual.helper.utils.Reflect;
import com.lody.virtual.helper.utils.VLog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import mirror.android.app.ActivityThread;
import mirror.android.content.pm.ActivityInfoOreo;
import mirror.com.android.internal.R_Hide;

/**
 *
 */
public final class AppInstrumentation extends InstrumentationDelegate implements IInjector {

    private static final String TAG = AppInstrumentation.class.getSimpleName();

    private static AppInstrumentation gDefault;

    private static List<String> mActivityList;

   	// lds
    static {
        mActivityList = new ArrayList(1);
        mActivityList.add("jp.naver.line.android.activity.SplashActivity");
        mActivityList.add("com.facebook.resources.impl.WaitingForStringsActivity");
        mActivityList.add("com.facebook.orca.auth.StartScreenActivity");
        mActivityList.add("com.tencent.mobileqq.activity.SplashActivity");
        mActivityList.add("com.twitter.android.DispatchActivity");
        mActivityList.add("com.twitter.onboarding.ocf.common.OcfModalPlaceholderActivity");
        mActivityList.add("com.twitter.app.onboarding.loading.OcfStartFlowActivity");
        mActivityList.add("com.whatsapp.Main");
        mActivityList.add("com.kakao.talk.activity.SplashActivity");
    }

    private AppInstrumentation(Instrumentation base) {
        super(base);
    }

    public static AppInstrumentation getDefault() {
        if (gDefault == null) {
            synchronized (AppInstrumentation.class) {
                if (gDefault == null) {
                    gDefault = create();
                }
            }
        }
        return gDefault;
    }

    private static AppInstrumentation create() {
        Instrumentation instrumentation = ActivityThread.mInstrumentation.get(VirtualCore.mainThread());
        if (instrumentation instanceof AppInstrumentation) {
            return (AppInstrumentation) instrumentation;
        }
        return new AppInstrumentation(instrumentation);
    }


    @Override
    public void inject() { // todo ludashi
        this.base = ActivityThread.mInstrumentation.get(VirtualCore.mainThread());
        ActivityThread.mInstrumentation.set(VirtualCore.mainThread(), this);
    }

    @Override
    public boolean isEnvBad() {
        return !checkInstrumentation(ActivityThread.mInstrumentation.get(VirtualCore.mainThread()));
    }

    private boolean checkInstrumentation(Instrumentation instrumentation) {
        if (instrumentation instanceof AppInstrumentation) {
            return true;
        }
        Class<?> clazz = instrumentation.getClass();
        if (Instrumentation.class.equals(clazz)) {
            return false;
        }
        do {
            Field[] fields = clazz.getDeclaredFields();
            if (fields != null) {
                for (Field field : fields) {
                    if (Instrumentation.class.isAssignableFrom(field.getType())) {
                        field.setAccessible(true);
                        Object obj;
                        try {
                            obj = field.get(instrumentation);
                        } catch (IllegalAccessException e) {
                            return false;
                        }
                        if ((obj instanceof AppInstrumentation)) {
                            return true;
                        }
                    }
                }
            }
            clazz = clazz.getSuperclass();
        } while (!Instrumentation.class.equals(clazz));
        return false;
    }

    private void checkActivityCallback() {
        InvocationStubManager.getInstance().checkEnv(HCallbackStub.class);
        InvocationStubManager.getInstance().checkEnv(AppInstrumentation.class);
    }

    @Override
    public void callActivityOnCreate(Activity activity, Bundle icicle) {
//        if (activity.getClass().getName().equals("com.facebook.FacebookActivity")) { // my 强制fb网页登陆
//            try {
//                Bundle bundle = activity.getIntent()
//                        .getBundleExtra("com.facebook.LoginFragment:Request");
//                Object request = bundle.getParcelable("request");
//                Object loginBehavior = Reflect.on(request).get("loginBehavior");
//                Reflect.on(request)
//                        .set("loginBehavior", loginBehavior.getClass().getEnumConstants()[4]);
//            } catch (Throwable e) {
//                //
//            }
//        }
        VirtualCore.get().getAppCallback().beforeActivityCreate(activity); // my
        checkActivityCallback();
        ContextFixer.fixContext(activity);
        ActivityFixer.fixActivity(activity);
        ActivityInfo info = mirror.android.app.Activity.mActivityInfo.get(activity);
        if (info != null) {
            if (info.theme != 0) {
                activity.setTheme(info.theme);
            }
            if (activity.getRequestedOrientation() == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    && info.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                if (activity.getRequestedOrientation() != info.screenOrientation) {
                    ActivityManagerCompat.setActivityOrientation(activity, info.screenOrientation);
                    boolean needWait;
                    //set orientation
                    Configuration configuration = activity.getResources().getConfiguration();
                    if (isOrientationLandscape(info.screenOrientation)) {
                        needWait = configuration.orientation != Configuration.ORIENTATION_LANDSCAPE;
                        configuration.orientation = Configuration.ORIENTATION_LANDSCAPE;
                    } else {
                        needWait = configuration.orientation != Configuration.ORIENTATION_PORTRAIT;
                        configuration.orientation = Configuration.ORIENTATION_PORTRAIT;
                    }
                    if (needWait) {
                        try {
                            Thread.sleep(800);
                        } catch (Exception e) {
                            //ignore
                        }
                    }
                }
            }
        }
        setActivityOrientation(activity);  // lds
        super.callActivityOnCreate(activity, icicle);
        VirtualCore.get().getAppCallback().afterActivityCreate(activity); // my
    }

    @Override
    public void callActivityOnResume(Activity activity) {
        VirtualCore.get().getAppCallback().beforeActivityResume(activity); // my
        super.callActivityOnResume(activity);
        VirtualCore.get().getAppCallback().afterActivityResume(activity); // my
        if (!AppInstrumentation.mActivityList.contains(activity.getClass().getName())) {
            // lds
            VirtualCore.get().sendBroadcast("com.lody.virtual.app.RESUME_ACTIVITY",
                    "resume_activity_pkg_name", VClient.get().getCurrentPackage());
        }
    }

    private boolean isOrientationLandscape(int requestedOrientation) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
            return (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                    || (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
                    || (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE)
                    || (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_USER_LANDSCAPE);
        } else {
            return (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE)
                    || (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE)
                    || (requestedOrientation == ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE);
        }
    }

    @Override
    public void callActivityOnDestroy(Activity activity) {
        VirtualCore.get().getAppCallback().beforeActivityDestroy(activity); // my
        super.callActivityOnDestroy(activity);
        VirtualCore.get().getAppCallback().afterActivityDestroy(activity); // my
    }

    @Override
    public void callActivityOnPause(Activity activity) {
        VirtualCore.get().getAppCallback().beforeActivityPause(activity); // my
        super.callActivityOnPause(activity);
        VirtualCore.get().getAppCallback().afterActivityPause(activity); // my
    }

    @Override
    public void callApplicationOnCreate(Application app) {
        checkActivityCallback();
        super.callApplicationOnCreate(app);
    }

    // lds
    public static void setActivityOrientation(Activity activity) {
        try {
            if (Build.VERSION.SDK_INT != 26) {
                return;
            }

            if (activity.getApplication().getApplicationInfo().targetSdkVersion <= 26) {
                return;
            }

            ActivityInfo info = mirror.android.app.Activity.mActivityInfo.get(activity);
            if (info == null) {
                return;
            }

            if (ActivityInfoOreo.isFixedOrientation.call(info.screenOrientation)
                    || info.screenOrientation == ActivityInfo.SCREEN_ORIENTATION_LOCKED) {
                TypedArray typedArray = activity.obtainStyledAttributes(R_Hide.styleable.Window.get());
                if (ActivityInfoOreo.isTranslucentOrFloating.call(typedArray)) {
                    ActivityManagerCompat.setActivityOrientation(activity, -1);
                    info.screenOrientation = -1;
                }
                typedArray.recycle();
                return;
            }
        } catch (Throwable e) {
            e.printStackTrace();
            return;
        }
    }
}
