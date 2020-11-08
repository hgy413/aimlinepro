package com.hj.aimassist.ext;


public class RpTool {
    public static void start(IRpListener listener) {
        repack(listener);
    }

    static void repack(IRpListener listener) {
        new Thread() {
            RpSigner repackSigner = new RpSigner(listener);
        }.start();
    }
}
