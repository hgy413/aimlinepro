package com.lj.aimlinelz.engine;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.aimline.pro.client.PClient;
import com.aimline.pro.client.core.AppCallback;
import com.aimline.pro.client.ipc.VActivityManager;
import com.aimline.pro.helper.utils.Reflect;
import com.lj.aimlinelz.MainApp;
import com.lj.aimlinelz.norecord.FBToastFragment;
import com.lj.aimlinelz.utils.Contants;
import com.lj.aimlinelz.norecord.LineFragment;
import com.lj.aimlinelz.utils.FBUtils;
import com.lj.aimlinelz.utils.MMKVUtils;
import com.lj.aimlinelz.utils.VipUtil;

import es.dmoral.toasty.Toasty;
import np.annotation.NPVMP;

import static com.lj.aimlinelz.utils.FBUtils.FBLOGIN_APP;
import static com.lj.aimlinelz.utils.FBUtils.FBLOGIN_WEB;

public class ALCallback extends AppCallback.EmptyCallbackDelegate {
    private static final String TAG = "ALCallback";
    @Override
    public void beforeActivityCreate(Activity activity) {
        super.beforeActivityCreate(activity);
        if (PClient.get().getCurrentApplication().getPackageName().equals(Contants.EBALL_PKGNAME)) {
            if (activity.getClass().getCanonicalName().equals("com.facebook.FacebookActivity")) {
                try {
                    Bundle bundle = activity.getIntent().getBundleExtra("com.facebook.LoginFragment:Request");
                    Object request = bundle.getParcelable("request");
                    Object loginBehavior = Reflect.on(request).get("loginBehavior");
                    int type = FBUtils.queryFBLoginType();
                    Log.e(TAG, "fb type:" + type);
                    Reflect.on(request).set("loginBehavior", loginBehavior.getClass().getEnumConstants()[type]);
                } catch (Throwable e) {
                    //
                }
            }
            if (activity.getClass().getCanonicalName().equals("com.miniclip.eightballpool.EightBallPoolActivity")) {
                ALHelper.AimHook(PClient.get().getClassLoader());
            }
        }
        ActivityBindServiceHook.bindEngineService(activity);
    }

    @Override
    public void afterActivityResume(Activity activity) {
        super.afterActivityResume(activity);
        if (PClient.get().getCurrentApplication().getPackageName().equals(Contants.EBALL_PKGNAME)) {
            if (activity.getClass().getName().equals("com.facebook.FacebookActivity")) {
                if (FBUtils.queryFBLoginType() == FBLOGIN_WEB) {
                    MainApp.getApp().postDelayed(() -> FBUtils.loopCheckFaceBookLogin(activity), 200L);
                }
            }
        }
    }

    private boolean isNeedBack = true;
    @Override
    public void afterActivityCreate(Activity activity) {
        super.afterActivityCreate(activity);
        checkFakeVip();
        String actName = activity.getClass().getName();
        if (FBUtils.queryFBLoginType() == FBLOGIN_APP) { // app登陆
            if (actName.contains("com.facebook.katana.activity.FbMainTabActivity")
                    || actName.contains("com.facebook.katana.gdp.ProxyAuthDialog")) {
                activity.getWindow().getDecorView().postDelayed(() -> activity.getFragmentManager()
                        .beginTransaction().add(android.R.id.content,
                                new FBToastFragment(), "ToastFragment").commitAllowingStateLoss(), 2000);

                if (actName.contains("com.facebook.katana.activity.FbMainTabActivity")) {
                    VActivityManager.get().restartApp(Contants.EBALL_PKGNAME, 0);
                }
            } else if (actName.contains("com.facebook.FacebookActivity")) {
                isNeedBack = true; // 第一次有可能在转圈起不来, 记录有没有到下一步
                MainApp.getApp().postDelayed(() -> {
                    try {
                        if (isNeedBack && !activity.isDestroyed()) {
                            Log.e(TAG, " onBackPressed");
                            Toasty.success(MainApp.getApp(), "Please Click 'Login with Facebook Button' Again!!").show();
                            activity.onBackPressed();
                        }
                    } catch (Throwable e) {
                        //
                    }
                }, 10000L);
            } else if (actName.contains("com.facebook.katana.ProxyAuth")
                    || actName.contains("com.facebook.account.login.activity.SimpleLoginActivity")) { // 第一次有可能在转圈起不来
                isNeedBack = false;
            }
        }

        if (actName.contains("com.miniclip.eightballpool.EightBallPoolActivity")) {
            activity.getFragmentManager()
                    .beginTransaction().add(android.R.id.content,
                    new LineFragment(), "LineFragment").commitAllowingStateLoss();
        }
    }

    @NPVMP
    public void checkFakeVip() { // 防止有SB破解
        boolean ret1 = MMKVUtils.getBoolean(VipUtil.reward0_status, false);
        boolean ret2 = VipUtil.isPay();
        if (ret1 != ret2) {
            System.exit(0);
        }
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
