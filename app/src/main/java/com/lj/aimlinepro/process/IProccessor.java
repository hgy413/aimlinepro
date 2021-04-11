package com.lj.aimlinepro.process;

import android.graphics.Bitmap;

public abstract class IProccessor {
    public BallInterface mBallInterface;

    public abstract void handleBitmap(Bitmap bitmap, int arg2);

    public void setBallInterface(BallInterface bInterface) {
        this.mBallInterface = bInterface;
    }
}
