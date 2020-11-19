package com.hj.aimassist.engine;

import android.app.Activity;
import android.os.Bundle;
import android.text.TextUtils;

import com.aimexpert.engine.client.AClient;
import com.aimexpert.engine.client.core.AppCallback;
import com.aimexpert.engine.helper.utils.Reflect;
import com.hj.aimassist.utils.AAContant;

public class VboxCallback extends AppCallback.EmptyCallbackDelegate {

    @Override
    public void beforeActivityCreate(Activity activity) {
        super.beforeActivityCreate(activity);
        if (AClient.get().getCurrentApplication().getPackageName().equals(AAContant.EBALL_PKGNAME)) {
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
                VBoxHelper.AimHook(AClient.get().getClassLoader());
            }
        }
        ActivityBindServiceHook.bindEngineService(activity);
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
