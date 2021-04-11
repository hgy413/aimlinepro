package com.lj.aimlinepro.asafely.kernel;


import androidx.annotation.Keep;

import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBallsInfo;
import com.lj.aimlinepro.asafely.kernel.myinfo.ASafeBlackFrame;

// com/ssystudio/aimmaster/aimcore/AimCore
@Keep
public class ASafely {
    static {
        try {
            System.loadLibrary("asafely");
        } catch (Exception e) {
        }
    }

    public static ASafeBlackFrame getBlackFrame(String str) {
        return (ASafeBlackFrame) getBlackFrameInfo(str);
    }

    public static int enqueueScene(ASafeScene titanScene) {
        return putQueueScene(titanScene);
    }

    public static ASafeBallsInfo lengthenLine(String str) {
        return (ASafeBallsInfo) getLengthLine(str);
    }

    // nDetectBlackFrame
    public static native Object getBlackFrameInfo(String str);


    // nEnqueueScene
    public static native int putQueueScene(Object obj);

    // nInit
    public static native int start(Object obj);

    // nLengthenLine
    public static native Object getLengthLine(String str);

    // releaseModel
    public static native void freeExpModel(String str);

    // releaseScene
    public static native void freeExpScene(String str);

    public static native void removeBlackFrame(String str);
}

