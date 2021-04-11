package com.aimline.pro.client.fixer;

import android.content.Context;
import android.content.ContextWrapper;
import android.os.Build;

import com.aimline.pro.client.core.InvocationStubManager;
import com.aimline.pro.client.core.VirtualCore;
import com.aimline.pro.client.delegate.AppUtil;
import com.aimline.pro.client.hook.proxies.graphics.GraphicsStatsStub;

import mirror.android.app.ContextImpl;
import mirror.android.app.ContextImplKitkat;
import mirror.android.content.ContentResolverJBMR2;

/**
 *
 */
public class ContextFixer {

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
        if (!VirtualCore.get().isVAppProcess()) {
            return;
        }

        String hostPkg = VirtualCore.get().getHostPkg();
        ContextImpl.mBasePackageName.set(context, hostPkg);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            ContextImplKitkat.mOpPackageName.set(context, hostPkg);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2 && !AppUtil.isTwitter(pkgName)) { // lds
            ContentResolverJBMR2.mPackageName.set(context.getContentResolver(), hostPkg);
        }
    }
}
