package com.lody.virtual.client.ad;

// lds 未完成
public class AdProxyManager extends IAdProxyManager.Stub {

    private static final AdProxyManager gManager = new AdProxyManager();
    private boolean inited = false;

    public static AdProxyManager get() {
        return gManager;
    }

    public boolean isInited() {
        return inited;
    }

    @Override
    public boolean init(IAdProxyListener iAdProxyListener, IFbProxyListener iFbProxyListener) {
        // todo
        return false;
    }

    @Override
    public boolean isInsertEnable(String str, String str2, String str3) {
        // todo
        return false;
    }

    @Override
    public boolean preLoad(String str, String str2, String str3) {
        // todo
        return false;
    }

    @Override
    public boolean show(String str, String str2, String str3, boolean z) {
        // todo
        return false;
    }
}
