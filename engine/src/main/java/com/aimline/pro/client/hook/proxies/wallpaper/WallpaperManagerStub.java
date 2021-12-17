package com.aimline.pro.client.hook.proxies.wallpaper;

import android.content.Context;

import com.aimline.pro.client.hook.base.BinderInvocationProxy;
import com.aimline.pro.client.hook.base.ReplaceCallingPkgMethodProxy;

import mirror.android.app.IWallpaperManager;

/**
 * @author Lody
 */
public class WallpaperManagerStub extends BinderInvocationProxy { // ova

    public WallpaperManagerStub() {
        super(IWallpaperManager.Stub.asInterface, Context.WALLPAPER_SERVICE);
    }

    @Override
    protected void onBindMethods() {
        super.onBindMethods();
        addMethodProxy(new ReplaceCallingPkgMethodProxy("getWallpaper"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("setWallpaper"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("setDimensionHints"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("setDisplayPadding"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("clearWallpaper"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("setWallpaperComponentChecked"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("isWallpaperSupported"));
        addMethodProxy(new ReplaceCallingPkgMethodProxy("isSetWallpaperAllowed"));
    }

    @Override
    public void inject() throws Throwable {
        super.inject();
    }
}
