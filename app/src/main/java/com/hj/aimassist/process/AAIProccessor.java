package com.hj.aimassist.process;

import android.graphics.Bitmap;

public abstract class AAIProccessor {
    public AABBallInterface mBallInterface;

    public abstract void handleBitmap(Bitmap bitmap, int arg2);

    public void setBallInterface(AABBallInterface bInterface) {
        this.mBallInterface = bInterface;
    }
}
