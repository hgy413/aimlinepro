package com.eballtool.aimexpert.aexpert;


import androidx.annotation.Keep;

import com.eballtool.aimexpert.aexpert.mycore.ACoreBallsInfo;
import com.eballtool.aimexpert.aexpert.mycore.ACoreBlackFrame;

// com/ssystudio/aimmaster/aimcore/AimCore
@Keep
public class AExpert {
    static {
        try {
            System.loadLibrary("aexpert");
        } catch (Exception e) {
        }
    }

    public static ACoreBlackFrame getBlackFrame(String str) {
        return (ACoreBlackFrame) getBlackFrameInfo(str);
    }

    public static int enqueueScene(ACoreScene titanScene) {
        return putQueueScene(titanScene);
    }

    public static ACoreBallsInfo lengthenLine(String str) {
        return (ACoreBallsInfo) getLengthLine(str);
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

