package com.gy.aimassist.asafely.kernel;


import androidx.annotation.Keep;

import com.gy.aimassist.asafely.kernel.myinfo.ASafeBallsInfo;
import com.gy.aimassist.asafely.kernel.myinfo.ASafeBlackFrame;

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
        return (ASafeBlackFrame) nDetectBlackFrame(str);
    }

    public static int enqueueScene(ASafeScene titanScene) {
        return nEnqueueScene(titanScene);
    }

    public static ASafeBallsInfo lengthenLine(String str) {
        return (ASafeBallsInfo) nLengthenLine(str);
    }

    // nDetectBlackFrame
    public static native Object nDetectBlackFrame(String str);


    // nEnqueueScene
    public static native int nEnqueueScene(Object obj);

    // nInit
    public static native int nInit(Object obj);

    // nLengthenLine
    public static native Object nLengthenLine(String str);

    // releaseModel
    public static native void releaseModel(String str);

    // releaseScene
    public static native void releaseScene(String str);

    public static native void removeBlackFrame(String str);
}

