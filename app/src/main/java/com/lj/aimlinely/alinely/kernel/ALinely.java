package com.lj.aimlinely.alinely.kernel;


import androidx.annotation.Keep;

import com.lj.aimlinely.alinely.kernel.myinfo.ALineBallsInfo;
import com.lj.aimlinely.alinely.kernel.myinfo.ALineBlackFrame;

// com/ssystudio/aimmaster/aimcore/AimCore
@Keep
public class ALinely {
    static {
        try {
            System.loadLibrary("al");
        } catch (Exception e) {
        }
    }

    public static ALineBlackFrame getBlackFrame(String str) {
        return (ALineBlackFrame) getBlackFrameInfo(str);
    }

    public static int enqueueScene(ALineScene titanScene) {
        return putQueueScene(titanScene);
    }

    public static ALineBallsInfo lengthenLine(String str) {
        return (ALineBallsInfo) getLengthLine(str);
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

