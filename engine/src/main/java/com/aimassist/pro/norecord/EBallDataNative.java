package com.aimassist.pro.norecord;

public class EBallDataNative {
    public static native int setEBallData(String strJson);
    public static native String getEBallPos(float screenWidth, float screenHeight);
}
