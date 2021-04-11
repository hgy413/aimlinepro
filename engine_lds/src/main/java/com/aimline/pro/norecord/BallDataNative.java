package com.aimline.pro.norecord;

public class BallDataNative {
    public static native int setEBallData(String strJson);
    public static native String getEBallPos(float screenWidth, float screenHeight);
}
