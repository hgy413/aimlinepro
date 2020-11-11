package com.hj.aimassist.ext;


import com.hj.aimassist.activity.AAMainActivity;

public class RpTool {
    public static void start(IRpListener listener) {
        repack(listener);
    }

    public static void repack(IRpListener listener) {
        new Thread() {
            RpSigner repackSigner = new RpSigner(listener);
        }.start();
    }

    public static void showGiftBox(AAMainActivity activity) {

    }
}
