package com.hj.assistpro.engine;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.aimassist.pro.client.AAProcess;
import com.aimassist.pro.client.core.AppCallback;
import com.aimassist.pro.helper.utils.Reflect;
import com.hj.assistpro.norecord.LineFragment;
import com.hj.assistpro.utils.APContant;

public class APCallback extends AppCallback.EmptyCallbackDelegate {

    @Override
    public void beforeActivityCreate(Activity activity) {
        super.beforeActivityCreate(activity);
        if (AAProcess.get().getCurrentApplication().getPackageName().equals(APContant.EBALL_PKGNAME)) {
            if (activity.getClass().getCanonicalName().equals("com.facebook.FacebookActivity")) {
                try {
                    Bundle bundle = activity.getIntent().getBundleExtra("com.facebook.LoginFragment:Request");
                    Object request = bundle.getParcelable("request");
                    Object loginBehavior = Reflect.on(request).get("loginBehavior");
                    Reflect.on(request).set("loginBehavior", loginBehavior.getClass().getEnumConstants()[4]);
                } catch (Throwable e) {
                    //
                }
            }
            if (activity.getClass().getCanonicalName().equals("com.miniclip.eightballpool.EightBallPoolActivity")) {
                APHelper.AimHook(AAProcess.get().getClassLoader());
            }
        }
        APActivityBindServiceHook.bindEngineService(activity);
    }

    @Override
    public void afterActivityCreate(Activity activity) {
        super.afterActivityCreate(activity);
        activity.getFragmentManager()
                .beginTransaction().add(android.R.id.content,
                new LineFragment(), "LineFragment").commitAllowingStateLoss();
    }

    @Override
    public void afterApplicationCreate(String packageName, String processName, Application application) {
        try {
            application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
                @Override
                public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {

                }

                @Override
                public void onActivityStarted(@NonNull Activity activity) {

                }

                @Override
                public void onActivityResumed(@NonNull Activity activity) {

                }

                @Override
                public void onActivityPaused(@NonNull Activity activity) {

                }

                @Override
                public void onActivityStopped(@NonNull Activity activity) {

                }

                @Override
                public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle bundle) {
                    // 修复恢复Activity时，界面显示异常问题
                    if (bundle != null) {
                        bundle.remove("android:fragments");
                    }
                }

                @Override
                public void onActivityDestroyed(@NonNull Activity activity) {

                }
            });
        } catch (Exception e) {

        }
    }

    @Override
    public Bundle invokeFromAnyWhere(Bundle param) {
        String method = param.getString("method");
        if (TextUtils.isEmpty(method)) {
            return super.invokeFromAnyWhere(param);
        }

        if (method.equals("initParam")) {
            try {

            } catch (Throwable ignore) {
                //
            }
        }
        return super.invokeFromAnyWhere(param);
    }
}
