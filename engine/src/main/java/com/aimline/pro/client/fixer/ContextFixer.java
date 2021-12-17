package com.aimline.pro.client.fixer;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;

import com.aimline.pro.client.core.InvocationStubManager;
import com.aimline.pro.client.core.PCore;
import com.aimline.pro.client.delegate.AppUtil;
import com.aimline.pro.client.hook.proxies.graphics.GraphicsStatsStub;
import com.aimline.pro.helper.compat.BuildCompat;
import com.aimline.pro.helper.utils.VLog;

import mirror.android.app.ContextImpl;
import mirror.android.app.ContextImplKitkat;
import mirror.android.app.ContextImplSnow;
import mirror.android.content.AttributionSource;
import mirror.android.content.AttributionSourceState;
import mirror.android.content.ContentResolverJBMR2;

/**
 *
 */
public class ContextFixer {
    private static final String TAG = "ContextFixer";

    /**
     * Fuck AppOps
     *
     * @param context Context
     */
    public static void fixContext(Context context) {
        String pkgName = null;
        try {
            pkgName = context.getPackageName();
        } catch (Throwable e) {
            return;
        }
        InvocationStubManager.getInstance().checkEnv(GraphicsStatsStub.class);
        int deep = 0;
        while (context instanceof ContextWrapper) {
            context = ((ContextWrapper) context).getBaseContext();
            deep++;
            if (deep >= 10) {
                return;
            }
        }
        ContextImpl.mPackageManager.set(context, null);
        try {
            context.getPackageManager();
        } catch (Throwable e) {
            e.printStackTrace();
        }
        if (!PCore.get().isVAppProcess()) {
            return;
        }

        String hostPkg = PCore.get().getHostPkg();
        ContextImpl.mBasePackageName.set(context, hostPkg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ContextImplKitkat.mOpPackageName.set(context, hostPkg);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2 && !AppUtil.isTwitter(pkgName)) { // lds
            ContentResolverJBMR2.mPackageName.set(context.getContentResolver(), hostPkg);
        }

        if ((BuildCompat.isS()) && !AppUtil.isTwitter(pkgName)) { // 4.1.2
            Object attributionSource = ContextImplSnow.getAttributionSource(context);
            Object attributionSourceState = AttributionSource.mAttributionSourceState(attributionSource);
            if (attributionSourceState != null) {
                int uid = AttributionSourceState.uid(attributionSourceState);
                String name = AttributionSource.getPackageName(attributionSource);
                AttributionSourceState.packageName(attributionSourceState, PCore.get().getHostPkg());
                if (PCore.get().myUid() > 0) {
                    AttributionSourceState.uid(attributionSourceState, PCore.get().myUid());
                }
                VLog.e(TAG, "fixContext mAttributionSource " + name + "->" + AttributionSource.getPackageName(attributionSource) + ", " + uid + "->" + AttributionSourceState.uid(attributionSourceState));
            }
        }
    }
}
