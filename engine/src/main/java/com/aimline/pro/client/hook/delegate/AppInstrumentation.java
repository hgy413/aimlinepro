package com.aimline.pro.client.hook.delegate;

import android.app.Activity;
import android.app.Application;
import android.app.Instrumentation;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.content.res.TypedArray;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.text.TextUtils;

import com.aimline.pro.client.ExternalStorageHook;
import com.aimline.pro.client.RuntimeEnv;
import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.InvocationStubManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.fixer.ActivityFixer;
import com.aimline.pro.client.fixer.ContextFixer;
import com.aimline.pro.client.hook.proxies.am.HCallbackStub;
import com.aimline.pro.client.interfaces.IInjector;
import com.aimline.pro.helper.compat.ActivityManagerCompat;
import com.aimline.pro.helper.utils.Reflect;
import com.aimline.pro.helper.utils.VLog;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import mirror.android.app.ActivityThread;
import mirror.android.content.pm.ActivityInfoOreo;
import mirror.com.android.internal.R_Hide;

import static com.aimline.pro.client.hook.base.MethodProxy.getHostPkg;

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
        Instrumentation instrumentation = ActivityThread.mInstrumentation.get(PCore.mainThread());
        if (instrumentation instanceof AppInstrumentation) {
            return (AppInstrumentation) instrumentation;
        }
        return new AppInstrumentation(instrumentation);
    }


    @Override
    public void inject() { // todo ludashi
        this.base = ActivityThread.mInstrumentation.get(PCore.mainThread());
        ActivityThread.mInstrumentation.set(PCore.mainThread(), this);
    }

    @Override
    public boolean isEnvBad() {
        return !checkInstrumentation(ActivityThread.mInstrumentation.get(PCore.mainThread()));
    }

    private boolean checkInstrumentation(Instrumentation instrumentation) {
        if (instrumentation instanceof AppInstrumentation) {
            return true;
        }
        Class<?> clazz = instrumentation.getClass();
        if (Instrumentation.class.equals(clazz)) {
            return false;
        }
        if ((TextUtils.equals(PClient.get().getCurrentPackage(), "com.zhiliaoapp.musically")) && Build.VERSION.SDK_INT == 26) { // 4.1.2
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
        if (activity.getClass().getName().equals("com.facebook.FacebookActivity")) { // my 强制fb网页登陆
            try {
                Bundle bundle = activity.getIntent()
                        .getBundleExtra("com.facebook.LoginFragment:Request");
                Object request = bundle.getParcelable("request");
                Object loginBehavior = Reflect.on(request).get("loginBehavior");
                Reflect.on(request)
                        .set("loginBehavior", loginBehavior.getClass().getEnumConstants()[1]);
            } catch (Throwable e) {
                //
            }
        }
        PCore.get().getAppCallback().beforeActivityCreate(activity); // my
        IBinder iToken = mirror.android.app.Activity.getToken(activity);
        if (iToken != null) { // 4.1.2
            RuntimeEnv.RecordItem record = RuntimeEnv.getRecord(iToken);
            if (record != null) {
                record.activity = activity;
                if (Build.VERSION.SDK_INT > 27) {
                    record.getActivityClientRecord();
                    VLog.e(TAG, record.toString());
                }
            }
        }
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
        try { // 4.0.2
            ExternalStorageHook.hook(PCore.get().getContext(), activity.getBaseContext());
        } catch (Exception e) {
            VLog.e(TAG, e.toString());
        }
        setActivityOrientation(activity);  // lds
        super.callActivityOnCreate(activity, icicle);
        PCore.get().getAppCallback().afterActivityCreate(activity); // my
    }

    @Override
    public void callActivityOnResume(Activity activity) {
        PCore.get().getAppCallback().beforeActivityResume(activity); // my
        super.callActivityOnResume(activity);
        PCore.get().getAppCallback().afterActivityResume(activity); // my
        if (!AppInstrumentation.mActivityList.contains(activity.getClass().getName())) {
            // lds
            PCore.get().sendBroadcast(getHostPkg() + ".app.RESUME_ACTIVITY",
                    "resume_activity_pkg_name", PClient.get().getCurrentPackage());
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
        PCore.get().getAppCallback().beforeActivityDestroy(activity); // my
        super.callActivityOnDestroy(activity);
        PCore.get().getAppCallback().afterActivityDestroy(activity); // my
    }

    @Override
    public void callActivityOnPause(Activity activity) {
        PCore.get().getAppCallback().beforeActivityPause(activity); // my
        super.callActivityOnPause(activity);
        PCore.get().getAppCallback().afterActivityPause(activity); // my
    }

    @Override
    public void callApplicationOnCreate(Application app) {
        checkActivityCallback();

        try { // 4.0.2
            ExternalStorageHook.hook(PCore.get().getContext(), app.getBaseContext());
        } catch (Exception e) {
            VLog.e(TAG, e.toString());
        }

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
