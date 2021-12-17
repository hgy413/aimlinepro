package com.aimline.pro.norecord;

import android.content.Context;

public class BallDataNative {
    public static native int setEBallData(Context context, String strJson);
    public static native String getEBallPos(float screenWidth, float screenHeight);
}
