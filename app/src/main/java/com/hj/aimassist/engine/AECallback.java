package com.hj.aimassist.engine;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;

import com.aimassist.ae.client.AAProcess;
import com.aimassist.ae.client.core.AppCallback;
import com.aimassist.ae.helper.utils.Reflect;
import com.aimassist.ae.norecord.GuideFragment;
import com.hj.aimassist.utils.AAContant;

public class AECallback extends AppCallback.EmptyCallbackDelegate {

    @Override
    public void beforeActivityCreate(Activity activity) {
        super.beforeActivityCreate(activity);
        if (AAProcess.get().getCurrentApplication().getPackageName().equals(AAContant.EBALL_PKGNAME)) {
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
                AEHelper.AimHook(AAProcess.get().getClassLoader());
            }
        }
        AAActivityBindServiceHook.bindEngineService(activity);
    }

    @Override
    public void afterActivityCreate(Activity activity) {
        super.afterActivityCreate(activity);
        activity.getFragmentManager()
                .beginTransaction().add(android.R.id.content,
                new GuideFragment(), "GuideFragment").commitAllowingStateLoss();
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
